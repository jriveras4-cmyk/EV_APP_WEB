package com.mercado.inventario.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercado.inventario.dto.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@com.mercado.inventario.security.Configuration
@com.mercado.inventario.security.EnableWebSecurity
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final com.mercado.inventario.security.ObjectMapper objectMapper = new ObjectMapper();

    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public <PasswordEncoder> PasswordEncoder passwordEncoder() {
        return new com.mercado.inventario.security.BCryptPasswordEncoder();
    }

    @Bean
    public <SecurityFilterChain> SecurityFilterChain filterChain(com.mercado.inventario.security.HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(eh -> eh
                // 401 - sin token o token invalido
                .authenticationEntryPoint((request, response, authException) ->
                        escribirError(response, HttpStatus.UNAUTHORIZED, "No autenticado: token ausente o invalido"))
                // 403 - token valido pero rol insuficiente
                .accessDeniedHandler((request, response, accessDeniedException) ->
                        escribirError(response, HttpStatus.FORBIDDEN, "Acceso denegado: rol insuficiente"))
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/productos").hasRole("USER")
                .requestMatchers(HttpMethod.POST, "/api/v1/productos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(new JwtAuthFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void escribirError(jakarta.servlet.http.HttpServletResponse response, HttpStatus status, String mensaje)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(mensaje)));
    }

    private class ObjectMapper extends com.mercado.inventario.security.ObjectMapper {
    }
}
