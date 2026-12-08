package com.example.back.config.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth-> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/hotels/**").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/categories/**").permitAll()
                        .requestMatchers(HttpMethod.GET,"/uploads/**").permitAll()

                        .requestMatchers(HttpMethod.POST,"/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/hotels/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/hotels/**").hasRole("ADMIN")


                        .requestMatchers(HttpMethod.POST,"/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/categories/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST,"/features/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/features/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/features/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/features/**").hasRole("ADMIN")


                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Permitir explícitamente el origen del Frontend
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));

        // Permitir todos los verbos HTTP utilizados
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT","PATCH", "DELETE", "OPTIONS"));

        // Permitir todas las cabeceras (esencial para que pase el header 'Authorization')
        configuration.setAllowedHeaders(List.of("*"));

        // Permitir credenciales de axios
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Aplica a todos los endpoints del proyecto
        return source;
    }
}
