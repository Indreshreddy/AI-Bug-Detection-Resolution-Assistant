
package com.placement.bugassistant.security;

import com.placement.bugassistant.repository.UserRepository;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserRepository users;

    public JwtFilter(JwtService jwt, UserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7).trim();

            try {
                if (token.isEmpty()) {
                    throw new IllegalArgumentException("Empty token");
                }

                String email = jwt.subject(token);

                if (email == null || email.isBlank()) {
                    throw new IllegalArgumentException("Invalid token subject");
                }

                users.findByEmailIgnoreCase(email).ifPresent(user -> {

                    var authentication =
                        new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            List.of(
                                new SimpleGrantedAuthority(
                                    "ROLE_" + user.getRole().name()
                                )
                            )
                        );

                    SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
                });

            } catch (JwtException | IllegalArgumentException e) {

                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }
}
