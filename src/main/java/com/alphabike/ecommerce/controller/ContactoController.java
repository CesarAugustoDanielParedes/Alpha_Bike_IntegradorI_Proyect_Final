package com.alphabike.ecommerce.controller;

import com.alphabike.ecommerce.ContactoForm; // Importamos la clase modelo del formulario
import com.alphabike.ecommerce.service.EmailService; // Importamos el servicio de correo
import jakarta.mail.MessagingException; // Import necesario si el servicio lanza esta excepción (aunque enviarCorreo no la lanza directamente, es buena práctica)

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contacto")
public class ContactoController {

    @Autowired
    private EmailService emailService;

    // Define el email DONDE RECIBIRÁS los mensajes del formulario
    // ¡Asegúrate de que este sea tu correo!
    private static final String MI_EMAIL_DESTINO = "etaluismarcaquispe2910@gmail.com"; 

    // --- 1. Maneja la petición GET para mostrar el formulario ---
    @GetMapping
    public String mostrarContacto(Model model) {
        // Inicializa el objeto ContactoForm para que Thymeleaf lo pueda enlazar (th:object)
        model.addAttribute("contactoForm", new ContactoForm());
        return "contacto"; // Retorna el nombre del archivo HTML (contacto.html)
    }

    // --- 2. Maneja la petición POST para procesar el envío del formulario ---
    @PostMapping("/enviar")
    public String enviarContacto(@ModelAttribute ContactoForm contactoForm, RedirectAttributes attributes) {
        
        // Verifica si los campos obligatorios están presentes (aunque el HTML ya tiene 'required')
        if (contactoForm.getEmail() == null || contactoForm.getEmail().isEmpty() || 
            contactoForm.getMensaje() == null || contactoForm.getMensaje().isEmpty()) {
            
            attributes.addFlashAttribute("errorMessage", "❌ Por favor, completa todos los campos obligatorios.");
            return "redirect:/contacto";
        }
        
        try {
            // Cuerpo del mensaje que se enviará a MI_EMAIL_DESTINO
            String cuerpoMensaje = 
                "Nombre: " + contactoForm.getNombre() + 
                "\nAsunto: " + contactoForm.getAsunto() + 
                "\n\nMensaje:\n" + contactoForm.getMensaje();

            // Llama al método enviarCorreo del EmailService (4 parámetros)
            emailService.enviarCorreo(
                MI_EMAIL_DESTINO,
                "Contacto Web AlphaBike: " + contactoForm.getAsunto(), // Asunto del correo recibido
                cuerpoMensaje, 
                contactoForm.getEmail() // Email del cliente (cuarto parámetro, el remitente)
            );

            // Mensaje de éxito para mostrar en la vista después de la redirección
            attributes.addFlashAttribute("successMessage", "✅ ¡Mensaje enviado con éxito! Pronto nos pondremos en contacto contigo.");
            
        } catch (Exception e) {
            // Captura cualquier error de envío (SMTP, configuración, etc.)
            System.err.println("Error al enviar el correo de contacto: " + e.getMessage());
            e.printStackTrace(); 
            
            attributes.addFlashAttribute("errorMessage", "❌ Hubo un error al enviar tu mensaje. Revisa la configuración del servidor de correo.");
        }

        // Redirige al GET de /contacto para evitar el reenvío del formulario
        return "redirect:/contacto"; 
    }
}