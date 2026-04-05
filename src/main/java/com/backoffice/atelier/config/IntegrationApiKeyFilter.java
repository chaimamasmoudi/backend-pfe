package com.backoffice.atelier.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Si {@code app.integration.api-key} est défini, les appels inter-modules doivent envoyer
 * l'en-tête {@code X-API-Key}. Si vide, le filtre laisse passer (dev local).
 */
@Component
public class IntegrationApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-API-Key";

    @Value("${app.integration.api-key:}")
    private String expectedKey;

    private final RequestMatcher integrationPaths = new OrRequestMatcher(List.of(
            new AntPathRequestMatcher("/api/interventions/*", HttpMethod.GET.name()),
            new AntPathRequestMatcher("/api/interventions/*/pieces", HttpMethod.GET.name()),
            new AntPathRequestMatcher("/api/interventions/*/pieces", HttpMethod.POST.name()),
            new AntPathRequestMatcher("/api/interventions/*/cloture", HttpMethod.POST.name()),
            new AntPathRequestMatcher("/api/interventions/*/cloturee", HttpMethod.POST.name()),
            new AntPathRequestMatcher("/api/rapports/*", HttpMethod.GET.name()),
            new AntPathRequestMatcher("/api/rapports/by-intervention/*", HttpMethod.GET.name())
    ));

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (expectedKey == null || expectedKey.isBlank() || !integrationPaths.matches(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String provided = request.getHeader(HEADER_NAME);
        if (provided != null && provided.equals(expectedKey)) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/plain; charset=UTF-8");
        response.getOutputStream().write("Forbidden: invalid or missing X-API-Key".getBytes(StandardCharsets.UTF_8));
    }
}
