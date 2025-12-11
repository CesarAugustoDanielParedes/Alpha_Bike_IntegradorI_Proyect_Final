// src/main/java/com/alphabike/ecommerce/model/Categoria.java
package com.alphabike.ecommerce.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "categorias")
@Data
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String nombre;

    // 🟢 CAMPO AÑADIDO: Necesario para que index.html pueda leer la imagen del logo.
    private String imagenLogo; 
    
    // NOTA: Si planeas subir estas imágenes, deberás seguir los pasos que hicimos
    // para Banner: añadir un campo @Transient MultipartFile file
}