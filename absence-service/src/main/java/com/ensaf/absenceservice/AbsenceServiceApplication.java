package com.ensaf.absenceservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Avec Eureka Client dans le classpath, le service s'enregistre automatiquement (pas d'annotation nécessaire)
@SpringBootApplication
public class AbsenceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AbsenceServiceApplication.class, args);
    }
}
