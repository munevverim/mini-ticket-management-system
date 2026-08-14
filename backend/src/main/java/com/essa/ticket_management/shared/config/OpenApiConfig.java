package com.essa.ticket_management.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI ticketManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TicketFlow API")
                        .version("1.0.0")
                        .description("Ticket yönetimi, kullanıcı, kimlik doğrulama, yorum ve bildirim servisleri.")
                        .contact(new Contact().name("TicketFlow API Team")))
                .servers(List.of(new Server().url("/").description("Çalışan API sunucusu")))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Login endpointinden alınan accessToken değerini girin.")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
