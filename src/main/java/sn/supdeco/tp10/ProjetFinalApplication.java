package sn.supdeco.tp10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree du Systeme de Gestion Academique de Supdeco Dakar.
 * Application Spring Boot full-stack : MVC (Thymeleaf) + Spring Data JPA
 * + Spring Security (authentification, 2 roles : ADMIN et ENSEIGNANT).
 */
@SpringBootApplication
public class
ProjetFinalApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjetFinalApplication.class, args);
        // http://localhost:8080/connexion
    }
}
