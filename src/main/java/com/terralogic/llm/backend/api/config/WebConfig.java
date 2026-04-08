package com.terralogic.llm.backend.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);

    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("Configuring CORS with allowed origins: {}", Arrays.toString(allowedOrigins));

        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders(
                    "Origin", 
                    "Content-Type", 
                    "Accept", 
                    "Authorization", 
                    "X-Requested-With", 
                    "Access-Control-Request-Method", 
                    "Access-Control-Request-Headers"
                )
                .exposedHeaders(
                    "Content-Disposition", 
                    "Access-Control-Allow-Origin", 
                    "Access-Control-Allow-Credentials"
                )
                .allowCredentials(true)
                .maxAge(3600); // 1 hour cache for the "Pre-flight" request
    }
}