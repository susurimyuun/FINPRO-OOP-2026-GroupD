package com.groupd.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the KLIWON Spring Boot Scoring Backend.
 * Starts the embedded web server (default port 8080) and scans controllers, services, and JPA repositories.
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
