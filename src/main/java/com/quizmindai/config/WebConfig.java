package com.quizmindai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS géré uniquement par {@link SecurityConfig} (évite les conflits "Invalid CORS request").
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
}
