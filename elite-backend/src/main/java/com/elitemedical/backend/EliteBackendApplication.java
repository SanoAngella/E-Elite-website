package com.elitemedical.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Spring Boot application.
 * Running this class boots an embedded web server (Tomcat) and wires up
 * every Spring-managed component (controllers, services, repositories, etc.).
 */
@SpringBootApplication
public class EliteBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EliteBackendApplication.class, args);
    }
}
