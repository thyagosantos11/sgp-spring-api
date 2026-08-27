package com.projetofullstack.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura o Swagger/OpenAPI (springdoc), incluindo o esquema de segurança
 * Bearer JWT usado para autorizar chamadas diretamente pela interface.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "Bearer";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Projeto Fullstack API")
                        .version("1.0")
                        .description("API REST (Spring Boot + MySQL) para gestão de Usuários, "
                                + "Projetos e Tarefas, com autenticação via JWT. Baseada no diagrama de "
                                + "classes DiagramaClassesProjetoFullStack."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Informe: Bearer &lt;access_token&gt;")));
    }
}
