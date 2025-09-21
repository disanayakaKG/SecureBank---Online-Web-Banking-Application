package com.bank.online_web_bank.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;

/**
 * WebConfig - University Level Web Configuration
 * Simple CORS configuration without credentials for testing
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * Simple CORS configuration for testing
     * Removed allowCredentials to allow "*" origins
     */
    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {  // Add @NonNull here
        registry.addMapping("/api/**")
                .allowedOrigins("*")  // Now this works because no credentials
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
                // Removed .allowCredentials(true) for simple testing
    }
}