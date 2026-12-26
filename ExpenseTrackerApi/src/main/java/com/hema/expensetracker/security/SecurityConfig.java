package com.hema.expensetracker.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hema.expensetracker.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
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
import java.time.LocalDateTime;

// Decides which URLs need a login, and which need the ADMIN role
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService, ObjectMapper objectMapper)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())   // not needed: we use tokens, not browser cookies
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))   // no server sessions
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**", "/error").permitAll()                       // open to everyone
                        .requestMatchers(HttpMethod.POST, "/api/expenses/restore", "/api/expenses/import").hasRole("ADMIN")   // admins only
                        .anyRequest().authenticated())                                           // everything else: logged in
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request, response, ex) -> writeError(response, objectMapper,
                                HttpStatus.UNAUTHORIZED,
                                "Login required: send a valid token as 'Authorization: Bearer <token>'",
                                request.getRequestURI()))
                        .accessDeniedHandler((request, response, ex) -> writeError(response, objectMapper,
                                HttpStatus.FORBIDDEN,
                                "You do not have permission for this action",
                                request.getRequestURI())))
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Passwords are stored as BCrypt hashes, never as plain text
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Same JSON shape as every other error in the app
    private static void writeError(HttpServletResponse response, ObjectMapper objectMapper,
                                   HttpStatus status, String message, String path) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, path, null);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
