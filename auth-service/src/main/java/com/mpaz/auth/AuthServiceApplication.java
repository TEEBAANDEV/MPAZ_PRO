package com.mpaz.auth;

import com.mpaz.auth.model.Usuario;
import com.mpaz.auth.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initUsuarios(UsuarioRepository repo) {
        return args -> {
            if (repo.findByUsername("utp").isEmpty()) {
                repo.save(new Usuario(null, "utp", "1234", "Jefatura UTP - Marcela Paz", "UTP", "2° Básico", null));
            }
            if (repo.findByUsername("docente").isEmpty()) {
                repo.save(new Usuario(null, "docente", "1234", "Prof. Mario Silva", "DOCENTE", "2° Básico A", null));
            }
            if (repo.findByUsername("lucas").isEmpty()) {
                repo.save(new Usuario(null, "lucas", "1234", "Lucas González", "ESTUDIANTE", "2° Básico A", null));
            }
            if (repo.findByUsername("sofia").isEmpty()) {
                repo.save(new Usuario(null, "sofia", "1234", "Sofía Muñoz", "ESTUDIANTE", "2° Básico A", null));
            }
        };
    }
}
