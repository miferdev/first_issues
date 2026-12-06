package com.miferdev.firstissues.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Reglas de seguridad de la API.
 *
 * <p>Por ahora abre todo. Esto es deliberado: el objetivo de T-01 es probar que
 * la tuberia (app, base de datos, migraciones, filtros) funciona, no proteger
 * endpoints que todavia no existen.
 *
 * <p>Spring Security, en cuanto agregas el starter, protege <b>todas</b> las rutas
 * por defecto. Este bean reemplaza ese comportamiento por una lista de reglas
 * explicita. En T-04 se cambia {@code anyRequest().permitAll()} por las reglas
 * reales.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API stateless: el token viaja en el header Authorization, no en
                // cookies de sesion. Sin cookies, CSRF no aplica.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // TODO T-04: dejar publico /api/auth/** y /api/issues/**,
                        // y cerrar /api/tracking/** con .authenticated().
                        .anyRequest().permitAll());
        return http.build();
    }
}
