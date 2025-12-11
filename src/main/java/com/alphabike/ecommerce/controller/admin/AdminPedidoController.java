package com.alphabike.ecommerce.controller.admin;

import com.alphabike.ecommerce.model.Pedido;
import com.alphabike.ecommerce.service.PedidoService;
import com.alphabike.ecommerce.util.reportes.ExportadorExcelPedidos; // 🟢 Importar la utilidad de Excel

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Para usar en los redirects
import jakarta.servlet.http.HttpServletResponse; // Para manejar la descarga de archivos
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    private final PedidoService pedidoService;

    public AdminPedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // 1. LISTAR PEDIDOS (READ)
    @GetMapping("")
    public String home(Model model) {
        List<Pedido> pedidos = pedidoService.findAll();
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("pageTitle", "Gestión de Pedidos");
        model.addAttribute("activeMenu", "pedidos"); 
        return "admin/pedidos/home";
    }
    
    // 2. VER DETALLES DE UN PEDIDO
    // NOTA: Esta ruta en el home.html original era /detalle/{id}, si usaste la corrección final en home.html
    //       entonces esta debería ser @GetMapping("/detalle/{id}"). Usaremos la que tienes definida ahora.
    @GetMapping("/view/{id}") 
    public String view(@PathVariable Integer id, Model model, RedirectAttributes attributes) {
        Optional<Pedido> pedidoOpt = pedidoService.get(id);
        
        if (pedidoOpt.isPresent()) {
             Pedido pedido = pedidoOpt.get();

             model.addAttribute("pedido", pedido);
             model.addAttribute("pageTitle", "Detalle de Pedido #" + pedido.getNumero());
             model.addAttribute("activeMenu", "pedidos");

             // Asumo que tu vista de detalle se llama view.html
             return "admin/pedidos/view"; 
        }
        
        attributes.addFlashAttribute("error", "Pedido no encontrado.");
        return "redirect:/admin/pedidos";
    }

    // 3. ELIMINAR PEDIDO
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        // Lógica de eliminación (PedidoService debe manejar la eliminación de detalles)
        pedidoService.delete(id);
        return "redirect:/admin/pedidos";
    }
    
    // 🟢 4. EXPORTAR LISTADO A EXCEL (XLSX)
    @GetMapping("/exportar/excel")
    public void exportarListadoDePedidosAExcel(HttpServletResponse response) throws IOException {
        
        // 1. Configurar la respuesta HTTP para el archivo
        response.setContentType("application/octet-stream");
        
        // Formato de nombre de archivo
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=Pedidos_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);
        
        // 2. Obtener los datos
        List<Pedido> pedidos = pedidoService.findAll();
        
        // 3. Generar el archivo y escribir en la respuesta
        ExportadorExcelPedidos exportador = new ExportadorExcelPedidos(pedidos);
        exportador.exportar(response);
    }
}