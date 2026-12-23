package com.sewer.complaint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Rules are checked from top to bottom, and the first match wins
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/users/register").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/complaints").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/status").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/complaints").hasRole("CITIZEN")
                .requestMatchers("/api/**").authenticated()
                // HTML, CSS and JavaScript files contain no private data
                .anyRequest().permitAll())
            // Login: POST /api/login with "email" and "password". Success creates a session.
            .formLogin(form -> form
                .loginPage("/index.html")
                .loginProcessingUrl("/api/login")
                .usernameParameter("email")
                .successHandler((request, response, auth) -> response.setStatus(HttpStatus.NO_CONTENT.value()))
                .failureHandler((request, response, ex) -> response.setStatus(HttpStatus.UNAUTHORIZED.value()))
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/api/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
            // Not logged in: answer 401 instead of redirecting to a login page
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            // CSRF protection: the token is in a cookie, and api.js sends it back as a header
            .csrf(csrf -> csrf.spa());
        return http.build();
    }
}
