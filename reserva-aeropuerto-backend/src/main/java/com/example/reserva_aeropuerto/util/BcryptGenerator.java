package com.example.reserva_aeropuerto.util;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BcryptGenerator {

    @Bean
    ApplicationRunner printHashes() {
        return args -> {
            var enc = new BCryptPasswordEncoder();
            System.out.println("admin123 -> " + enc.encode("admin123"));
            System.out.println("user123  -> " + enc.encode("user123"));
        };
    }
}
