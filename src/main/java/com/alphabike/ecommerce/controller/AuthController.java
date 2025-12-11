package com.alphabike.ecommerce.controller;

import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.repository.ClienteRepository;
import com.alphabike.ecommerce.security.JwtService;
import com.alphabike.ecommerce.service.EmailService;

import jakarta.mail.MessagingException;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final ClienteRepository clienteRepository;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthController(ClienteRepository clienteRepository, JwtService jwtService, EmailService emailService) {
        this.clienteRepository = clienteRepository;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public String registrarCliente(@ModelAttribute Cliente cliente, Model model) throws MessagingException, IOException {
        cliente.setVerificado(false);
        clienteRepository.save(cliente);

        // Generar token JWT de verificación
        String token = jwtService.generarToken(cliente.getEmail());
        String link = "http://localhost:8080/auth/verify?token=" + token;

            // Enviar correo HTML con el enlace de verificación
            emailService.enviarCorreoHtml(
                cliente.getEmail(),
                "Verifica tu cuenta - AlphaBike",
                cliente.getNombre(),
                link
            );



        model.addAttribute("mensaje", "Registro exitoso. Revisa tu correo para verificar tu cuenta.");
        return "login";
    }

    @GetMapping("/verify")
    public String verificarCuenta(@RequestParam("token") String token, Model model) {
        try {
            String email = jwtService.validarToken(token);
            Cliente cliente = clienteRepository.findByEmail(email);
            if (cliente != null) {
                cliente.setVerificado(true);
                clienteRepository.save(cliente);
                model.addAttribute("mensaje", "Cuenta verificada exitosamente. Ahora puedes iniciar sesión.");
                return "login";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Token inválido o expirado.");
        }
        return "error";
    }
}
