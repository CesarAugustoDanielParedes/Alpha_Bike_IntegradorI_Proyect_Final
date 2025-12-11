package com.alphabike.ecommerce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    
    // Mapea la URL base "/uploads/**" a la ruta física del disco
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                // Asegúrate de usar "file:" y la misma ruta base que storage.location
                .addResourceLocations("file:uploads/");
    }
}