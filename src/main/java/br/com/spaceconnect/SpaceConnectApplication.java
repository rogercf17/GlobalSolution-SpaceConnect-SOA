package br.com.spaceconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SpaceConnect – Fire Monitor
 *
 * Solução SOA para monitoramento de queimadas via dados de satélite NASA.
 * Global Solution 2026.1 – Disciplina SOA / FIAP
 *
 * Endpoints principais:
 *   REST API:    http://localhost:8080/api/focos
 *   Swagger UI:  http://localhost:8080/swagger-ui.html
 *   SOAP WSDL:   http://localhost:8080/ws/focos.wsdl
 *   H2 Console:  http://localhost:8080/h2-console
 */
@SpringBootApplication
public class SpaceConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpaceConnectApplication.class, args);
    }
}
