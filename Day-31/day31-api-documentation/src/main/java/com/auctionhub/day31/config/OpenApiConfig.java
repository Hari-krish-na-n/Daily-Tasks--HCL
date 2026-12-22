package com.auctionhub.day31.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures OpenAPI 3.0 metadata, endpoint tags, and HTTP Bearer JWT security scheme.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI booksAndAuctionHubOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Books Management API")
                        .description("OpenAPI 3.0 specification for the Books Management API and AuctionHub endpoints, including Bean Validation and RFC 7807 ProblemDetail responses.")
                        .version("1.0")
                        .contact(new Contact().name("Hari Krishnan")))
                .tags(List.of(
                        new Tag().name("Books").description("CRUD, search, and partial update operations for books"),
                        new Tag().name("Authors").description("Nested author-to-books endpoints"),
                        new Tag().name("AuctionHub").description("Online Auction System authentication, product, auction, bidding, and payment APIs")
                ))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Provide a JWT token to authorize secured AuctionHub endpoints.")));
    }
}
