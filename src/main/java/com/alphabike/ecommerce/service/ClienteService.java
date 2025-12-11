package com.alphabike.ecommerce.service;

import com.alphabike.ecommerce.model.Cliente;
import com.alphabike.ecommerce.repository.ClienteRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; 
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final BCryptPasswordEncoder passwordEncoder; 

    public ClienteService(ClienteRepository clienteRepository, BCryptPasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder; 
    }

    // CREATE / UPDATE
    public Cliente save(Cliente cliente) {
        // Cifrar la contraseña ANTES de guardar si es un nuevo registro
        if (cliente.getId() == null || cliente.getId() == 0) {
             // Solo ciframos si la contraseña no es un hash (nuevo registro)
             if (cliente.getPassword() != null && !cliente.getPassword().startsWith("$2a$")) {
                 cliente.setPassword(passwordEncoder.encode(cliente.getPassword()));
             }
        }
        return clienteRepository.save(cliente);
    }
    
    // READ (Todos, Get, Delete se mantienen igual)
    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> get(Integer id) {
        // Este método usa findById, que DEBE devolver Optional, según JpaRepository.
        return clienteRepository.findById(id); 
    }
    
    /**
     * Busca un cliente por correo electrónico, devolviendo Cliente o null si no se encuentra.
     * Compatible con ClienteRepository: Cliente findByEmail(String email);
     */
    public Cliente findByEmail(String email) {
        // 🌟 ESTÁ CORRECTO: Devuelve Cliente para coincidir con el repositorio y el controlador.
        return clienteRepository.findByEmail(email);
    }

    public void delete(Integer id) {
        clienteRepository.deleteById(id);
    }
}