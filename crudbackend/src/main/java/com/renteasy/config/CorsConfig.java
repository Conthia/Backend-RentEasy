package com.renteasy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

/**
 * Configuración de CORS para permitir comunicación entre Angular y Spring Boot
 * 
 * CORS (Cross-Origin Resource Sharing) permite que aplicaciones en diferentes
 * orígenes (puertos/dominios) se comuniquen de forma segura.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // Orígenes permitidos (URLs del frontend)
        corsConfiguration.setAllowedOrigins(Arrays.asList(
                "http://localhost:4200",  // Angular por defecto
                "http://localhost:4201",  // Por si cambias el puerto
                "http://localhost:3000",  // Por si usas otro puerto
                "http://127.0.0.1:4200"
        ));

        // Métodos HTTP permitidos
        corsConfiguration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        // Headers permitidos en las peticiones
        corsConfiguration.setAllowedHeaders(Arrays.asList(
                "Authorization",              // Para JWT token
                "Content-Type",               // Para JSON/Form data
                "Accept",                     // Para aceptar respuestas
                "X-Requested-With",           // Para peticiones AJAX
                "Access-Control-Request-Method",  // Para preflight
                "Access-Control-Request-Headers", // Para preflight
                "Origin"                      // Para identificar origen
        ));

        // Headers expuestos que el cliente puede leer
        corsConfiguration.setExposedHeaders(Arrays.asList(
                "Authorization",                  // Token JWT
                "Content-Type",                   // Tipo de contenido
                "Access-Control-Allow-Origin",    // Origen permitido
                "Access-Control-Allow-Credentials" // Credenciales permitidas
        ));

        // Permitir enviar cookies y headers de autenticación
        corsConfiguration.setAllowCredentials(true);

        // Tiempo de caché para preflight requests (1 hora)
        corsConfiguration.setMaxAge(3600L);

        // Aplicar configuración a todas las rutas
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);

        return new CorsFilter(source);
    }
}




