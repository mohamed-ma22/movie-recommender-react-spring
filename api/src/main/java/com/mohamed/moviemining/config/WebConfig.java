package com.mohamed.moviemining.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lets the Vite dev server (port 5173) call the API on port 8080 during development.
 * In production the React build is served by this same application, so no CORS is needed.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CorsProperties corsProperties;

    public WebConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(corsProperties.originList().toArray(String[]::new))
                .allowedMethods("GET", "OPTIONS")
                .maxAge(3600);
    }
}
