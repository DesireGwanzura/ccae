package org.enviro.ccae.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public Static Resources & Landing Page
                        .requestMatchers("/", "/index.html", "/js/**", "/css/**", "/favicon.ico").permitAll()
                        .requestMatchers("/actuator/**").permitAll()

                        // Public Webhooks (Secured via signature headers)
                        .requestMatchers("/api/v1/webhooks/**").permitAll()

                        // REST API Endpoint Role Restrictions
                        .requestMatchers(HttpMethod.GET, "/api/v1/assignments/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/submissions/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/reviews/**").hasRole("EVALUATOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/assessments/**").hasRole("EVALUATOR")

                        // Default fallback
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}
