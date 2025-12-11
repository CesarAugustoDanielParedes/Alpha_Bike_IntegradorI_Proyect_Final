package com.alphabike.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner; // Necesario para @Bean CommandLineRunner
import org.springframework.context.annotation.Bean;
import com.alphabike.ecommerce.service.upload.IStorageService; // Ajusta la ruta del paquete si es diferente
import com.alphabike.ecommerce.service.upload.FileSystemStorageService; // Necesario para el cast (si aplica)
// Ya no necesitamos org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

@SpringBootApplication
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }

    // 🟢 INICIALIZACIÓN DEL SERVICIO DE ALMACENAMIENTO
    // Este método se ejecuta justo después de que la aplicación arranca.
    @Bean
    public CommandLineRunner init(IStorageService storageService) {
        return (args) -> {
            // Se realiza un cast para acceder al método init() que está en la implementación
            // FileSystemStorageService y que crea la carpeta de subidas.
            // Si el método init() estuviera en la interfaz IStorageService, el cast no sería necesario.
            ((FileSystemStorageService) storageService).init();
            System.out.println("✅ Directorio de almacenamiento inicializado.");
        };
    }
}