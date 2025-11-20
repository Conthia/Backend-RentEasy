package com.renteasy.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.renteasy.security.jwt.JwtAuthEntryPoint;
import com.renteasy.security.jwt.JwtAuthenticationFilter;
import com.renteasy.service.impl.CustomUserDetailsService;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthEntryPoint unauthorizedHandler;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ⚙️ Define explícitamente el AuthenticationProvider
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ⚙️ AuthenticationManager con la configuración correcta
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ⚙️ Seguridad principal
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Endpoints públicos
                        .requestMatchers("/api/auth/**", "/api/test/public").permitAll()
                        // Endpoints públicos de lectura (GET)
                        .requestMatchers(HttpMethod.GET, "/api/propiedades/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/resenas/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/reservas/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/contactos").permitAll()
                        // Endpoints protegidos
                        .requestMatchers("/api/usuarios/**").authenticated()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Orígenes permitidos (URLs del frontend)
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:4200",  // Angular por defecto
                "http://localhost:4201",  // Por si cambias el puerto
                "http://localhost:3000",  // Por si usas otro puerto
                "http://127.0.0.1:4200"
        ));

        // Métodos HTTP permitidos
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        // Headers permitidos en las peticiones
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",              // Para JWT token
                "Content-Type",               // Para JSON/Form data
                "Accept",                     // Para aceptar respuestas
                "X-Requested-With",           // Para peticiones AJAX
                "Access-Control-Request-Method",  // Para preflight
                "Access-Control-Request-Headers", // Para preflight
                "Origin"                      // Para identificar origen
        ));

        // Headers expuestos que el cliente puede leer
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",                  // Token JWT
                "Content-Type",                   // Tipo de contenido
                "Access-Control-Allow-Origin",    // Origen permitido
                "Access-Control-Allow-Credentials" // Credenciales permitidas
        ));

        // Permitir enviar cookies y headers de autenticación
        configuration.setAllowCredentials(true);

        // Tiempo de caché para preflight requests (1 hora)
        configuration.setMaxAge(3600L);

        // Aplicar configuración a todas las rutas
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
