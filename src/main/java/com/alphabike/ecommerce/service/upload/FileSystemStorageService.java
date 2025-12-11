// src/main/java/com/alphabike/ecommerce/service/upload/FileSystemStorageService.java
package com.alphabike.ecommerce.service.upload;

import org.springframework.beans.factory.annotation.Value; // 🟢 Necesitas este import
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileSystemStorageService implements IStorageService {

    // 1. ⚠️ CAMBIO CRÍTICO: Usar @Value para obtener la ruta de application.properties
    //    Esto permite configurar la ruta para BANNERS. 
    private final Path rootLocation; 

    // Constructor que inyecta la ruta de destino.
    // Usamos el constructor para definir la ubicación y llamamos a init()
    public FileSystemStorageService(@Value("${storage.location:uploads/banners}") String storageLocation) {
        this.rootLocation = Paths.get(storageLocation);
        init(); // Llamar a init para asegurar que la carpeta exista
    }

    // 2. 🟢 NUEVO MÉTODO init() (Es mejor tener un método init separado)
    public void init() {
        try {
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
                System.out.println("Directorio de almacenamiento creado en: " + rootLocation.toAbsolutePath());
            }
        } catch (IOException e) {
            // Manejar la excepción sin fallar la inicialización del bean
            System.err.println("Advertencia: No se pudo crear el directorio de almacenamiento. " + e.getMessage());
        }
    }
    
    @Override
    public String save(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return null;
        }
        // ... (El resto del método save es correcto) ...
        // 1. Generar nombre de archivo único para evitar colisiones
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        // 2. Guardar el archivo en el sistema de archivos
        Path destinationFile = this.rootLocation.resolve(Paths.get(uniqueFilename));
        
        // Usar StandardCopyOption.REPLACE_EXISTING para evitar errores si el archivo ya existe
        Files.copy(file.getInputStream(), destinationFile);

        // 3. Devolver el nombre único
        return uniqueFilename;
    }

    @Override
    public void delete(String filename) {
        // ... (El resto del método delete es correcto) ...
        if (filename != null && !filename.isEmpty()) {
            Path fileToDelete = rootLocation.resolve(filename);
            try {
                Files.deleteIfExists(fileToDelete);
            } catch (IOException e) {
                System.err.println("Error al eliminar el archivo: " + filename + ". Causa: " + e.getMessage());
            }
        }
    }
}