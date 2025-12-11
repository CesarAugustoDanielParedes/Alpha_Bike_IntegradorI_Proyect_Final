package com.alphabike.ecommerce.model;

import jakarta.persistence.*;
import lombok.Data; 
// ... otros imports ...

@Entity
@Table(name = "marcas")
@Data // Asumo que usas Lombok
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String nombre;

    // 🟢 CAMPO AÑADIDO: Necesario para que index.html pueda leer la imagen del logo.
    private String logo; 
    
    // ... otros campos si los tienes ...
}