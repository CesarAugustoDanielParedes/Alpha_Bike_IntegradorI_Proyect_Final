package com.alphabike.ecommerce.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile; // Necesitas este import para @Transient

@Entity
@Table(name = "banners")
@Data
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String titulo;
    
    // 1. Usaremos este campo para guardar el NOMBRE DEL ARCHIVO (ej: "xyz-123.jpg")
    private String imagen; 
    
    private String enlaceDestino; // URL a donde redirige el banner
    private Integer orden;
    
    // 2. Campo para definir dónde se muestra el banner (HERO, CATEGORIA_PROMO, etc.)
    private String ubicacion; 
    
    private String descripcion;
    
    // 3. Campo 'activo' usado en home.html
    private Boolean activo = true; 

    // 4. Campo temporal que recibirá el archivo subido desde el formulario.
    // @Transient le dice a JPA que NO guarde este campo en la base de datos.
    @Transient 
    private MultipartFile file; 
}