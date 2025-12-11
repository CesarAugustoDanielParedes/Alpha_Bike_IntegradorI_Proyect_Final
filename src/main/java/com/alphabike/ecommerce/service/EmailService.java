package com.alphabike.ecommerce.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;

import java.io.IOException;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // Obtiene el correo del remitente (tu email de la app) configurado en application.properties
    @Value("${spring.mail.username}") 
    private String remitenteEmail;

    // --- 1. Método de Verificación de Registro (HTML con plantilla interna) ---
    /**
     * Envía un correo con formato HTML usando una plantilla interna. (Usado para Registro).
     */
    public void enviarCorreoHtml(String destinatario, String asunto, String nombre, String codigo)
            throws MessagingException, IOException {

        String cuerpoHtml = """
                <div style="font-family: Arial; padding: 20px;">
                    <h2>Hola, %s</h2>
                    <p>Tu código de verificación es:</p>
                    <h1 style="color:#1a73e8;">%s</h1>
                    <p>Ingresa este código en la página para activar tu cuenta.</p>
                </div>
                """.formatted(nombre, codigo);

        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");

        helper.setTo(destinatario);
        helper.setSubject(asunto);
        helper.setFrom(remitenteEmail);
        helper.setText(cuerpoHtml, true); // 'true' indica HTML

        mailSender.send(mensaje);
    }
    
    // --- 2. Método NUEVO: Envía correo con HTML (3 parámetros) ---
    /**
     * Envía un correo con contenido HTML cuyo cuerpo es proporcionado directamente.
     * Este método reemplaza el uso incorrecto de enviarCorreo en RecuperarController.
     */
    public void enviarCorreoHtmlSimple(String destinatario, String asunto, String cuerpoHtml) 
            throws MessagingException {
        
        MimeMessage mensaje = mailSender.createMimeMessage();
        // El 'true' en MimeMessageHelper es necesario para contenido multipart/HTML
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8"); 

        helper.setTo(destinatario);
        helper.setSubject(asunto);
        helper.setFrom(remitenteEmail);
        helper.setText(cuerpoHtml, true); // 'true' indica HTML

        mailSender.send(mensaje);
    }


    // --- 3. Método de Formulario de Contacto (Texto Simple, 4 parámetros) ---
    /**
     * Envía un correo de texto plano para la recepción de formularios de contacto.
     * (Usado por ContactoController)
     */
    public void enviarCorreo(String destinatario, String asunto, String cuerpo, String remitente) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(destinatario);
        message.setSubject(asunto);
        message.setFrom(remitenteEmail); 

        // Prepara el cuerpo del mensaje para saber quién escribió
        String cuerpoConRemitente = 
            "*** Mensaje de Contacto Web ***\n" +
            "Email del Cliente: " + remitente + "\n" +
            "-----------------------------------\n" +
            cuerpo;

        message.setText(cuerpoConRemitente);

        mailSender.send(message);
    }
}