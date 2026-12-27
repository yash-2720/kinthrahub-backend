
package com.kinthrahub.backend.security.jwt;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.kinthrahub.backend.entity.UserSession;
import com.kinthrahub.backend.repository.UserSessionRepository;
import com.kinthrahub.backend.security.CustomUserDetailsService;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtService jwtService;
    private final UserSessionRepository userSessionRepository;

    private static final String BEARER_PREFIX = "Bearer ";

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public JwtAuthenticationFilter(
            CustomUserDetailsService customUserDetailsService,
            JwtService jwtService,
            UserSessionRepository userSessionRepository) {

        this.customUserDetailsService = customUserDetailsService;
        this.jwtService = jwtService;
        this.userSessionRepository = userSessionRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(BEARER_PREFIX.length());

        try {

            String username = jwtService.extractUsername(jwt);
            String sessionId = jwtService.extractSessionId(jwt);

            if (username != null
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails =
                        customUserDetailsService.loadUserByUsername(username);

                Optional<UserSession> userSessionOptional =
                        userSessionRepository.findById(sessionId);

                boolean validSession = userSessionOptional.isPresent();

                if (validSession) {

                    UserSession userSession = userSessionOptional.get();

                    validSession = userSession.isActive()
                            && userSession.getExpiresOn().isAfter(LocalDateTime.now())
                            && userSession.getApplicationUser().isActive()
                            && userSession.getApplicationUser()
                                    .getUsername().equals(username);
                }

                if (validSession && jwtService.isTokenValid(jwt, userDetails)) {

                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authenticationToken);
                }
            }

        } catch (JwtException | IllegalArgumentException exception) {

            logger.warn("JWT authentication failed", exception);
        }

        filterChain.doFilter(request, response);
    }
}
