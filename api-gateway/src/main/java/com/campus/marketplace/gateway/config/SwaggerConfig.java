package com.campus.marketplace.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.config.WebFluxConfigurer;

import java.util.List;

@Configuration
@EnableWebFlux
public class SwaggerConfig implements WebFluxConfigurer {

    @Bean
    public OpenAPI customOpenAPI(@Value("${spring.application.name}") String appName) {
        return new OpenAPI()
                .info(new Info()
                        .title("Campus Marketplace API Gateway")
                        .description("""
                                API Gateway for Campus Marketplace Microservices
                                
                                ## Available Services:
                                - **Auth Service**: Authentication & Authorization
                                - **Product Service**: Product & Category Management
                                - **Order Service**: Order Processing
                                - **Payment Service**: Payment Processing (M-PESA)
                                - **Tracking Service**: Order Tracking
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Campus Marketplace Team")
                                .email("support@campusmarketplace.com")
                                .url("https://campusmarketplace.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://walt-recycling-genre-present.trycloudflare.com")
                                .description("Production Server (Cloudflare)"),
                        new Server()
                                .url("https://swaddling-footing-antirust.ngrok-free.dev")
                                .description("Ngrok Tunnel Server")
                ));
    }

    // ============================================================
    // AUTH SERVICE APIs
    // ============================================================
    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("auth-service")
                .displayName("Auth Service")
                .pathsToMatch("/api/auth/**")
                .pathsToExclude("/api/auth/refresh", "/api/auth/forgot-password", "/api/auth/reset-password")
                .build();
    }

    @Bean
    public GroupedOpenApi authPublicApi() {
        return GroupedOpenApi.builder()
                .group("auth-service-public")
                .displayName("Auth Service - Public")
                .pathsToMatch("/api/auth/login", "/api/auth/register", "/api/auth/refresh", "/api/auth/forgot-password", "/api/auth/reset-password")
                .build();
    }

    // ============================================================
    // PRODUCT SERVICE APIs
    // ============================================================
    @Bean
    public GroupedOpenApi productApi() {
        return GroupedOpenApi.builder()
                .group("product-service")
                .displayName("Product Service")
                .pathsToMatch("/api/products/**", "/api/categories/**")
                .build();
    }

    @Bean
    public GroupedOpenApi productPublicApi() {
        return GroupedOpenApi.builder()
                .group("product-service-public")
                .displayName("Product Service - Public")
                .pathsToMatch("/api/products/**", "/api/categories/**")
                .build();
    }

    // ============================================================
    // ORDER SERVICE APIs
    // ============================================================
    @Bean
    public GroupedOpenApi orderApi() {
        return GroupedOpenApi.builder()
                .group("order-service")
                .displayName("Order Service")
                .pathsToMatch("/api/orders/**")
                .build();
    }

    // ============================================================
    // PAYMENT SERVICE APIs
    // ============================================================
    @Bean
    public GroupedOpenApi paymentApi() {
        return GroupedOpenApi.builder()
                .group("payment-service")
                .displayName("Payment Service")
                .pathsToMatch("/api/payments/**")
                .build();
    }

    // ============================================================
    // TRACKING SERVICE APIs
    // ============================================================
    @Bean
    public GroupedOpenApi trackingApi() {
        return GroupedOpenApi.builder()
                .group("tracking-service")
                .displayName("Tracking Service")
                .pathsToMatch("/api/tracking/**")
                .build();
    }

    // ============================================================
    // ALL APIS (Combined)
    // ============================================================
    @Bean
    public GroupedOpenApi allApis() {
        return GroupedOpenApi.builder()
                .group("all-apis")
                .displayName("All APIs")
                .pathsToMatch("/api/**")
                .packagesToScan("com.campus.marketplace")
                .build();
    }
}