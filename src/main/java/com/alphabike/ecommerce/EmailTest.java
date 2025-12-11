package com.alphabike.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailTest implements CommandLineRunner {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void run(String... args) throws Exception {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo("etaluismarcaquispe2910@gmail.com"); 
        message.setSubject("Prueba de correo ");
        message.setText("¡Hola! Este es un correo de prueba enviado desde tu app ecommerce.");
        
        mailSender.send(message);
        System.out.println("✅ Correo de prueba enviado correctamente.");
    }
}
