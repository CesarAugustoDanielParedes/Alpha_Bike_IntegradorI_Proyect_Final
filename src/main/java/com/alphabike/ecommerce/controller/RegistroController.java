package com.alphabike.ecommerce.controller;

import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.security.JwtService;
import com.alphabike.ecommerce.service.ClienteService;
import com.alphabike.ecommerce.service.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Random;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final ClienteService clienteService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EmailService emailService;

    public RegistroController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // 1️⃣ MOSTRAR FORM
    @GetMapping("")
    public String showRegistrationForm(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "registro"; 
    }

    // 2️⃣ PROCESAR REGISTRO
@PostMapping("/procesar")
public String processRegistration(@ModelAttribute Cliente cliente, RedirectAttributes attributes) {

    if (clienteService.findByEmail(cliente.getEmail()) != null) {
        attributes.addFlashAttribute("error", "El correo electrónico ya está registrado.");
        return "redirect:/registro";
    }

    // Guardar cliente sin verificar
    clienteService.save(cliente);

    // -- Generar código de 6 dígitos
    String codigo = String.format("%06d", new Random().nextInt(999999));
    cliente.setCodigoVerificacion(codigo);
    clienteService.save(cliente);

    // Enviar correo
    try {
        emailService.enviarCorreoHtml(
                cliente.getEmail(),
                "Verifica tu cuenta - AlphaBike",
                cliente.getNombre(),
                codigo
        );

    } catch (Exception e) {
        attributes.addFlashAttribute("error", "Error al enviar el correo.");
        return "redirect:/registro";
    }

    // 🔥 REDIRIGE AL FORMULARIO PARA INGRESAR EL CÓDIGO
    return "redirect:/registro/verificar-codigo?email=" + cliente.getEmail();
}


    // 3️⃣ VERIFICAR TOKEN
    @GetMapping("/verificar")
    public String verificarCuenta(@RequestParam("token") String token, RedirectAttributes attributes) {

        try {
            // Extrae email del token
            String email = jwtService.validarToken(token);

            Cliente cliente = clienteService.findByEmail(email);

            if (cliente != null) {

                if (cliente.isVerificado()) {
                    attributes.addFlashAttribute("info", "Tu cuenta ya estaba verificada.");
                    return "redirect:/login";
                }

                // Verificar
                cliente.setVerificado(true);
                clienteService.save(cliente);

                attributes.addFlashAttribute("success", "¡Cuenta verificada con éxito! Ahora puedes iniciar sesión.");
            } else {
                attributes.addFlashAttribute("error", "Token inválido o usuario no encontrado.");
            }

        } catch (Exception e) {
            attributes.addFlashAttribute("error", "El enlace de verificación no es válido o ha expirado.");
        }

        return "redirect:/login";
    }
    @GetMapping("/verificar-codigo")
public String mostrarVerificacion(@RequestParam String email, Model model) {
    model.addAttribute("email", email);
    return "verificar-codigo";  
}
@PostMapping("/verificar-codigo")
public String procesarCodigo(
        @RequestParam String email,
        @RequestParam String codigo,
        RedirectAttributes attributes) {

    Cliente cliente = clienteService.findByEmail(email);

    if (cliente == null) {
        attributes.addFlashAttribute("error", "Usuario no encontrado.");
        return "redirect:/login";
    }

    if (cliente.getIntentosVerificacion() <= 0) {
        attributes.addFlashAttribute("error", "Superaste el límite de intentos. Solicita un nuevo código.");
        return "redirect:/registro";
    }

    if (!cliente.getCodigoVerificacion().equals(codigo)) {
        cliente.setIntentosVerificacion(cliente.getIntentosVerificacion() - 1);
        clienteService.save(cliente);

        attributes.addFlashAttribute("error",
                "Código incorrecto. Intentos restantes: " + cliente.getIntentosVerificacion());

        return "redirect:/registro/verificar-codigo?email=" + email;
    }

    // Código correcto
    cliente.setVerificado(true);
    cliente.setCodigoVerificacion(null);  // limpiar
    cliente.setIntentosVerificacion(0);
    clienteService.save(cliente);

    attributes.addFlashAttribute("success", "Cuenta verificada con éxito.");
    return "redirect:/login";
}


}
