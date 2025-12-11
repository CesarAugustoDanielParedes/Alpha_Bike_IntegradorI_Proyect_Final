package com.alphabike.ecommerce.controller.cliente;


import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.service.ClienteService; // Asume que tienes este servicio
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/cliente") // Mapeo base: /cliente
public class ClienteController {

    private final ClienteService clienteService; // Inyección del servicio

    @Autowired
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Mapea a: /cliente/perfil (GET)
    @GetMapping("/perfil")
    public String mostrarPerfil(Model model) {
        
        // 1. Obtener el email del cliente autenticado (Spring Security)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String emailCliente = auth.getName(); 

        // 2. Buscar el objeto Cliente completo por su email
        // 🌟 ADAPTACIÓN: Ahora se espera que devuelva un Cliente directamente.
        Cliente cliente = clienteService.findByEmail(emailCliente);

        // 🌟 MANEJO DE NULL: Chequeamos si el objeto es nulo (en lugar de isPresent()).
        if (cliente != null) {
            model.addAttribute("cliente", cliente); 
            model.addAttribute("email", emailCliente); 

            return "perfil"; // Carga la vista 'perfil.html'
        }
        
        // Si no encuentra el cliente (retorna null)
        return "redirect:/login"; 
    }
}