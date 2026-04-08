package com.terralogic.llm.backend.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("LLM Utils Microservice Backend-API")
                        .description("Upload Excel -> Save to MongoDB -> Download Heapmap")
                        .version("1.0"));
    }
}