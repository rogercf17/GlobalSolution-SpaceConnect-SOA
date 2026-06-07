package br.com.spaceconnect.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI spaceConnectOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SpaceConnect – Fire Monitor API")
                        .description("""
                                API REST para monitoramento de focos de incêndio via satélite NASA.
                                Integra dados reais da NASA FIRMS API e expõe Web Service SOAP.
                                
                                WSDL disponível em: http://localhost:8080/ws/focos.wsdl
                                H2 Console: http://localhost:8080/h2-console
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("SpaceConnect Team")
                                .email("spaceconnect@fiap.com.br"))
                        .license(new License()
                                .name("MIT")));
    }
}
