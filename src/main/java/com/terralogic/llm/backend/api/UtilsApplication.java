package com.terralogic.llm.backend.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UtilsApplication {

    // Define the logger instance
    private static final Logger logger = LoggerFactory.getLogger(UtilsApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(UtilsApplication.class, args);
        
        // Log a simple info message on startup
        logger.info("UtilsApplication has started successfully.");
    }

}