package com.alphabike.ecommerce.controller;

import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.repository.ClienteRepository;
import com.alphabike.ecommerce.service.EmailService;
import jakarta.mail.MessagingException; // ⬅️ IMPORTANTE: Necesitas este import para el try-catch
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Random;

@Controller
@RequestMapping("/recuperar")
public class RecuperarController {

    private final ClienteRepository clienteRepository;
    private final EmailService emailService;

    // Guarda los códigos temporales en memoria
    private final java.util.Map<String, String> codigos = new java.util.HashMap<>();

    public RecuperarController(ClienteRepository clienteRepository, EmailService emailService) {
        this.clienteRepository = clienteRepository;
        this.emailService = emailService;
    }

    // 1️⃣ Mostrar formulario para ingresar el correo
    @GetMapping("")
    public String mostrarFormularioCorreo() {
        return "recuperar";
    }

    // 2️⃣ Enviar código de verificación al correo
    @PostMapping("/enviar")
    public String enviarCodigo(@RequestParam("email") String email, RedirectAttributes attributes) {
        Cliente cliente = clienteRepository.findByEmail(email);
        if (cliente == null) {
            attributes.addFlashAttribute("error", "No se encontró una cuenta con ese correo.");
            return "redirect:/recuperar";
        }

        // Generar código de 6 dígitos
        String codigo = String.format("%06d", new Random().nextInt(999999));
        codigos.put(email, codigo);

        // 🌟 CORRECCIÓN APLICADA AQUÍ 🌟
        try {
            // Se usa enviarCorreoHtmlSimple (el método que acepta 3 args y envía HTML)
            emailService.enviarCorreoHtmlSimple( // ⬅️ Método corregido
                email,
                "Código de recuperación - AlphaBike",
                """
                <h2>Recuperación de cuenta - AlphaBike</h2>
                <p>Hola,</p>
                <p>Tu código de recuperación es:</p>
                <h3 style="color:#1a73e8;">%s</h3>
                <p>Este código expirará pronto. Si no solicitaste recuperar tu cuenta, ignora este mensaje.</p>
                """.formatted(codigo)
            );
            attributes.addFlashAttribute("success", "Se envió un código a tu correo electrónico.");

        } catch (MessagingException e) {
            System.err.println("Error al enviar el correo de recuperación: " + e.getMessage());
            e.printStackTrace();
            attributes.addFlashAttribute("error", "Error interno al intentar enviar el correo. Intenta de nuevo.");
            return "redirect:/recuperar";
        }
        // ---------------------------------

        attributes.addFlashAttribute("email", email);
        return "redirect:/recuperar/verificar";
    }

    // 3️⃣ Mostrar pantalla para verificar el código
    @GetMapping("/verificar")
    public String mostrarVerificar(Model model, @ModelAttribute("email") String email) {
        model.addAttribute("email", email);
        return "verificar-codigo";
    }

    // 4️⃣ Validar el código
    @PostMapping("/verificar")
    public String validarCodigo(@RequestParam("email") String email,
                                @RequestParam("codigo") String codigo,
                                RedirectAttributes attributes) {
        String codigoGuardado = codigos.get(email);

        if (codigoGuardado != null && codigoGuardado.equals(codigo)) {
            attributes.addFlashAttribute("email", email);
            return "redirect:/recuperar/nueva";
        } else {
            attributes.addFlashAttribute("error", "Código incorrecto o expirado.");
            attributes.addFlashAttribute("email", email);
            return "redirect:/recuperar/verificar";
        }
    }

    // 5️⃣ Mostrar formulario para nueva contraseña
    @GetMapping("/nueva")
    public String nuevaContrasena(@ModelAttribute("email") String email, Model model) {
        model.addAttribute("email", email);
        return "nueva-contrasena";
    }

    // 6️⃣ Guardar nueva contraseña
    @PostMapping("/nueva")
    public String guardarNuevaContrasena(@RequestParam("email") String email,
                                         @RequestParam("password") String password,
                                         RedirectAttributes attributes) {
        Cliente cliente = clienteRepository.findByEmail(email);
        if (cliente != null) {
            cliente.setPassword(password); 
            clienteRepository.save(cliente);
            codigos.remove(email);
            attributes.addFlashAttribute("success", "Contraseña actualizada correctamente.");
            return "redirect:/login";
        }

        attributes.addFlashAttribute("error", "Error al actualizar la contraseña.");
        return "redirect:/recuperar";
    }
}