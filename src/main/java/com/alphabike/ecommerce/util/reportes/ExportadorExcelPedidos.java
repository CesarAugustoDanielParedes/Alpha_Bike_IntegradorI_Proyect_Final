package com.alphabike.ecommerce.util.reportes;

import com.alphabike.ecommerce.model.Pedido;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFPictureData;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.util.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ExportadorExcelPedidos {

    private XSSFWorkbook libro;
    private Sheet hoja;
    private List<Pedido> listaPedidos;

    public ExportadorExcelPedidos(List<Pedido> listaPedidos) {
        this.listaPedidos = listaPedidos;
        this.libro = new XSSFWorkbook();
        this.hoja = libro.createSheet("Pedidos");
    }

    /** ---------------------------------------------------------
     *         INSERTAR LOGO EN LA PARTE SUPERIOR DEL REPORTE
     * --------------------------------------------------------- */
    private void insertarLogo() {
        try {
            // Ruta del logo (AJÚSTALA SI ES NECESARIO)
            InputStream logoStream =
                    getClass().getResourceAsStream("/reportes/logoalphabike2.png");

            if (logoStream == null) {
                System.out.println("⚠ No se encontró el logo en /static/img/logo.png");
                return;
            }

            // Leer bytes del logo
            byte[] bytes = IOUtils.toByteArray(logoStream);
            int imgIndex = libro.addPicture(bytes, XSSFWorkbook.PICTURE_TYPE_PNG);

            CreationHelper helper = libro.getCreationHelper();
            Drawing<?> drawing = hoja.createDrawingPatriarch();

            ClientAnchor anchor = helper.createClientAnchor();
            anchor.setCol1(0); // Columna donde inicia la imagen
            anchor.setRow1(0); // Fila donde inicia la imagen
            anchor.setCol2(3); // Ocupa hasta columna 3
            anchor.setRow2(4); // Ocupa 4 filas

            Picture pict = drawing.createPicture(anchor, imgIndex);
            pict.resize(); // Ajusta tamaño proporcional

                    // ⬇️ Escala del logo (AJUSTA A TU GUSTO)
        pict.resize(0.35, 0.35);  // 35% del tamaño original

        } catch (Exception e) {
            System.out.println("⚠ Error insertando logo: " + e.getMessage());
        }
    }

    private void escribirCabeceraTabla() {
        // La cabecera debe comenzar DESPUÉS del logo
        Row fila = hoja.createRow(5);

        CellStyle estilo = libro.createCellStyle();
        Font fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 12);
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);

        crearCelda(fila, 0, "ID", estilo);
        crearCelda(fila, 1, "Cliente", estilo);
        crearCelda(fila, 2, "Email Cliente", estilo);
        crearCelda(fila, 3, "Fecha Creación", estilo);
        crearCelda(fila, 4, "Total (€)", estilo);
        crearCelda(fila, 5, "Estado", estilo);
    }

    private void escribirDatosTabla() {

        int numeroFila = 6; // Comienza debajo del LOGO y debajo de la cabecera

        CellStyle estiloNormal = libro.createCellStyle();
        estiloNormal.setBorderBottom(BorderStyle.THIN);
        estiloNormal.setBorderTop(BorderStyle.THIN);
        estiloNormal.setBorderLeft(BorderStyle.THIN);
        estiloNormal.setBorderRight(BorderStyle.THIN);

        DataFormat df = libro.createDataFormat();

        CellStyle estiloMoneda = libro.createCellStyle();
        estiloMoneda.cloneStyleFrom(estiloNormal);
        estiloMoneda.setDataFormat(df.getFormat("€#,##0.00"));

        CellStyle estiloFecha = libro.createCellStyle();
        estiloFecha.cloneStyleFrom(estiloNormal);
        estiloFecha.setDataFormat(df.getFormat("dd/MM/yyyy"));

        CellStyle estadoRojo = libro.createCellStyle();
        estadoRojo.cloneStyleFrom(estiloNormal);
        estadoRojo.setFillForegroundColor(IndexedColors.RED.getIndex());
        estadoRojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle estadoVerde = libro.createCellStyle();
        estadoVerde.cloneStyleFrom(estiloNormal);
        estiloFecha.setDataFormat(df.getFormat("dd/MM/yyyy"));
        estadoVerde.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        estadoVerde.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle estadoAzul = libro.createCellStyle();
        estadoAzul.cloneStyleFrom(estiloNormal);
        estadoAzul.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        estadoAzul.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle estadoGris = libro.createCellStyle();
        estadoGris.cloneStyleFrom(estiloNormal);
        estadoGris.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
        estadoGris.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        for (Pedido pedido : listaPedidos) {
            Row fila = hoja.createRow(numeroFila++);

            crearCelda(fila, 0, pedido.getId(), estiloNormal);

            String nombre = (pedido.getCliente() != null)
                    ? (safeString(pedido.getCliente().getNombre()) + " " +
                       safeString(pedido.getCliente().getApellido()))
                    : "";
            crearCelda(fila, 1, nombre, estiloNormal);

            crearCelda(fila, 2,
                    (pedido.getCliente() != null ? safeString(pedido.getCliente().getEmail()) : ""),
                    estiloNormal);

            Object fechaObj = pedido.getFechaCreacion();
            if (fechaObj instanceof Date) {
                Cell cel = fila.createCell(3);
                cel.setCellValue((Date) fechaObj);
                cel.setCellStyle(estiloFecha);
            } else {
                crearCelda(fila, 3, fechaObj != null ? fechaObj.toString() : "", estiloNormal);
            }

            Object total = pedido.getTotal();
            if (total instanceof BigDecimal) {
                Cell cel = fila.createCell(4);
                cel.setCellValue(((BigDecimal) total).doubleValue());
                cel.setCellStyle(estiloMoneda);
            } else if (total instanceof Number) {
                Cell cel = fila.createCell(4);
                cel.setCellValue(((Number) total).doubleValue());
                cel.setCellStyle(estiloMoneda);
            } else {
                crearCelda(fila, 4, total != null ? total.toString() : "", estiloNormal);
            }

            // ESTADO con color
            String estado = safeString(pedido.getEstado()).toLowerCase();
            CellStyle estiloEstado = estiloNormal;

            if (estado.contains("pendiente")) estiloEstado = estadoRojo;
            else if (estado.contains("enviado")) estiloEstado = estadoAzul;
            else if (estado.contains("entregado")) estiloEstado = estadoVerde;
            else if (estado.contains("cancelado")) estiloEstado = estadoGris;

            crearCelda(fila, 5, safeString(pedido.getEstado()), estiloEstado);
        }

        for (int i = 0; i < 6; i++) {
            hoja.autoSizeColumn(i);
        }
    }

    private String safeString(Object o) {
        return o == null ? "" : o.toString();
    }

    private void crearCelda(Row fila, int columna, Object valor, CellStyle estilo) {
        Cell celda = fila.createCell(columna);

        if (valor == null) celda.setCellValue("");
        else if (valor instanceof Integer) celda.setCellValue((Integer) valor);
        else if (valor instanceof Long) celda.setCellValue((Long) valor);
        else if (valor instanceof Double) celda.setCellValue((Double) valor);
        else if (valor instanceof BigDecimal) celda.setCellValue(((BigDecimal) valor).doubleValue());
        else celda.setCellValue(valor.toString());

        celda.setCellStyle(estilo);
    }

    public void exportar(HttpServletResponse response) throws IOException {
        insertarLogo();        // ← LOGO
        escribirCabeceraTabla();
        escribirDatosTabla();

        try {
            libro.write(response.getOutputStream());
            response.getOutputStream().flush();
        } finally {
            libro.close();
        }
    }
}

