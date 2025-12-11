package com.alphabike.ecommerce.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "clientes")
@Data
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;
    private String apellido;
    private String email;
    private String password;
    private String direccion;
    private String telefono;

    // Verificado (0 = no verificado, 1 = verificado)
    private boolean verificado = false;

    // Código enviado al correo
    private String codigoVerificacion;

    // Intentos restantes (empieza en 5)
    private int intentosVerificacion = 5;

}