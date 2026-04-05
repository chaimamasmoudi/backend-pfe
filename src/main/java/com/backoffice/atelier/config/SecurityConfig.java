package com.backoffice.atelier.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final IntegrationApiKeyFilter integrationApiKeyFilter;
    private final JwtFilter jwtFilter;

    public SecurityConfig(IntegrationApiKeyFilter integrationApiKeyFilter, JwtFilter jwtFilter) {
        this.integrationApiKeyFilter = integrationApiKeyFilter;
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // Appels inter-modules (Ahmed) sans JWT — restreint aux chemins du contrat
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/interventions/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/interventions/*/pieces").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/interventions/*/pieces").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/interventions/*/cloture").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/interventions/*/cloturee").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/rapports/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/rapports/by-intervention/*").permitAll()
                .requestMatchers("/api/bc/**").authenticated()
                .anyRequest().authenticated()
        );

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> res.sendError(401, "Unauthorized"))
        );

        // D’abord enregistrer JwtFilter dans la chaîne, puis placer la clé API devant (Spring Security 6.3+)
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(integrationApiKeyFilter, JwtFilter.class);

        return http.build();
    }
}