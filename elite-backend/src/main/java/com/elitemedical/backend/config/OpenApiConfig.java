package com.elitemedical.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadata shown on the Swagger UI page (/swagger-ui.html). The actual API
 * documentation is generated automatically by springdoc from the
 * controllers in controller.api (see springdoc.packages-to-scan in
 * application.properties) - this just labels it.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eliteMedicalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Elite Medical Public API")
                        .description("Public, read-only product catalogue and quote request submission "
                                + "for Elite Medical Ltd. No authentication required.")
                        .version("v1")
                        .contact(new Contact().email("info@elitemedicale.rw")));
    }
}
