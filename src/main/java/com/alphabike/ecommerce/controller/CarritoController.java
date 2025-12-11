package com.alphabike.ecommerce.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication; 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.model.ItemCarrito; // Usamos tu modelo
import com.alphabike.ecommerce.model.Pedido;
import com.alphabike.ecommerce.model.Producto;
import com.alphabike.ecommerce.service.CarritoService;
import com.alphabike.ecommerce.service.ProductoService;
import com.alphabike.ecommerce.service.ClienteService;
import com.alphabike.ecommerce.service.PedidoService;

import jakarta.servlet.http.HttpSession; // Necesario para la sesión

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final ProductoService productoService; // Necesario para buscar productos
    private final PedidoService pedidoService;
    private final ClienteService clienteService;

    // Constante para el nombre del atributo de sesión (Aunque CarritoService lo maneje)
    private static final String SESSION_CART = "carritoDeCompras"; 

    public CarritoController(CarritoService carritoService, ProductoService productoService, PedidoService pedidoService, ClienteService clienteService) {
        this.carritoService = carritoService;
        this.productoService = productoService; // Quitamos @SuppressWarnings("unused") si lo usamos
        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
    }

    // Método de utilidad para obtener el carrito de la sesión
    private List<ItemCarrito> getCarritoFromSession(HttpSession session) {
        // Asumo que tu CarritoService tiene un método para obtener la lista
        // Si no, usaríamos la lógica del CarritoController anterior para obtenerlo directamente de HttpSession
        
        // **Usando la lógica de Session directa (más seguro si CarritoService es abstracto):**
        @SuppressWarnings("unchecked")
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute(SESSION_CART);
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(SESSION_CART, carrito);
        }
        return carrito;
    }
    
    // Método de utilidad para calcular el total
    private Double calcularTotal(List<ItemCarrito> carrito) {
        return carrito.stream()
                      .mapToDouble(ItemCarrito::getSubtotal)
                      .sum();
    }
    
    // ----------------------------------------------------
    // 1. AÑADIR AL CARRITO (POST /carrito/add)
    // ----------------------------------------------------
    @PostMapping("/add")
    public String add(@RequestParam Integer id, 
                      @RequestParam(defaultValue = "1") Integer cantidad, 
                      HttpSession session, 
                      RedirectAttributes attributes) {
        
        Optional<Producto> productoOpt = productoService.get(id);

        if (productoOpt.isEmpty()) {
            attributes.addFlashAttribute("error", "Producto no encontrado.");
            return "redirect:/productos";
        }

        Producto producto = productoOpt.get();
        List<ItemCarrito> carrito = getCarritoFromSession(session); // Obtener carrito de sesión
        
        Optional<ItemCarrito> itemExistenteOpt = carrito.stream()
            .filter(item -> item.getProducto().getId().equals(id))
            .findFirst();

        if (itemExistenteOpt.isPresent()) {
            // Actualizar cantidad
            ItemCarrito item = itemExistenteOpt.get();
            item.setCantidad(item.getCantidad() + cantidad);
            
        } else {
            // Añadir nuevo ítem (usando el constructor de ItemCarrito)
            ItemCarrito newItem = new ItemCarrito(producto, cantidad);
            carrito.add(newItem);
        }
        
        // Guardar la lista actualizada en la sesión
        session.setAttribute(SESSION_CART, carrito); 
        attributes.addFlashAttribute("success", "Producto añadido al carrito.");

        return "redirect:/carrito"; 
    }

    // ----------------------------------------------------
    // 2. VER EL CARRITO (GET /carrito)
    // ----------------------------------------------------
    @GetMapping({"", "/"}) // 🟢 ESTE MÉTODO RESUELVE EL ERROR 404 DEL ENCABEZADO
    public String verCarrito(Model model, HttpSession session) {
        List<ItemCarrito> carrito = getCarritoFromSession(session);

        model.addAttribute("items", carrito);
        model.addAttribute("total", calcularTotal(carrito));
        
        return "carrito"; // Retorna la vista carrito.html
    }

    // ----------------------------------------------------
    // 3. ELIMINAR DEL CARRITO (GET /carrito/delete/{id})
    // ----------------------------------------------------
    @GetMapping("/delete/{id}")
    public String eliminarItem(@PathVariable Integer id, HttpSession session, RedirectAttributes attributes) {
        List<ItemCarrito> carrito = getCarritoFromSession(session);
        
        if (carrito != null) {
            boolean removed = carrito.removeIf(item -> item.getProducto().getId().equals(id));
            
            if (removed) {
                session.setAttribute(SESSION_CART, carrito);
                attributes.addFlashAttribute("success", "Producto eliminado del carrito.");
            }
        }
        
        return "redirect:/carrito";
    }
    
    // ----------------------------------------------------
    // 4. PASAR A PAGO (Checkout) - Lógica ya enviada
    // ----------------------------------------------------
    @GetMapping("/checkout")
    public String checkout(Authentication authentication, Model model, RedirectAttributes attributes, HttpSession session) {
        // 1. Verificar si hay productos en el carrito (usando la lista de sesión)
        List<ItemCarrito> carrito = getCarritoFromSession(session);
        if (carrito.isEmpty()) {
            attributes.addFlashAttribute("error", "El carrito está vacío.");
            return "redirect:/carrito";
        }
        
        // 2. Verificar si el cliente está logueado (Lógica de seguridad)
        if (authentication == null || !authentication.isAuthenticated() || authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            attributes.addFlashAttribute("info", "Debes iniciar sesión para proceder al pago.");
            return "redirect:/login";
        }
        
        // Obtener la información del cliente logueado
        String email = authentication.getName();
        Cliente cliente = clienteService.findByEmail(email); // Asume que este método existe en ClienteService

        model.addAttribute("cliente", cliente);
        model.addAttribute("items", carrito); // Usar la lista de sesión
        model.addAttribute("total", calcularTotal(carrito));
        
        return "checkout"; 
    }

    // ----------------------------------------------------
    // 5. CONFIRMAR PAGO Y GENERAR BOLETA - Lógica ya enviada
    // ----------------------------------------------------
    @PostMapping("/confirmar-pago")
    public String confirmarPago(@RequestParam String metodoPago, 
                                 Authentication authentication, 
                                 RedirectAttributes attributes,
                                 HttpSession session) {
                                        
        // 1. Obtener cliente y verificar login
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        String email = authentication.getName();
        Cliente cliente = clienteService.findByEmail(email);
        
        List<ItemCarrito> carrito = getCarritoFromSession(session);
        
        if (cliente == null || carrito.isEmpty()) {
            attributes.addFlashAttribute("error", "Error en la sesión o carrito vacío.");
            return "redirect:/carrito";
        }

        // 2. SIMULACIÓN DE PAGO (Asumimos éxito)
        boolean pagoExitoso = true; 

        if (pagoExitoso) {
            // 3. Crear el Pedido (Boleta) en la BD
            // NOTA: Debes adaptar la llamada a tu PedidoService para que acepte la lista de ítems de sesión.
            // Esto es una adaptación de tu código:
            Pedido pedidoGenerado = pedidoService.crearPedidoDesdeCarrito(
                 cliente, 
                 carrito, // Le pasamos el carrito de la sesión
                 calcularTotal(carrito) // Le pasamos el total calculado
            );

            // 4. Vaciar el Carrito de la Sesión
            session.removeAttribute(SESSION_CART); // Borramos el atributo de la sesión

            attributes.addFlashAttribute("success", "¡Pago exitoso! Se generó la boleta.");
            return "redirect:/pedidos/boleta/" + pedidoGenerado.getId();
            
        } else {
            attributes.addFlashAttribute("error", "El pago fue rechazado. Intente con otro método.");
            return "redirect:/carrito/checkout";
        }
    }
}