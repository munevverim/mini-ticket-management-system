package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.TokenService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokenService;
    private final RedisTokenRevocationValidator revocationValidator;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                TokenService.TokenClaims claims = tokenService.verify(header.substring(7));
                if (!revocationValidator.isAllowed(claims.tokenId())) {
                    throw new IllegalArgumentException("Access token has been revoked");
                }
                // Permissions travel in the token itself (embedded at login), not re-derived from
                // a role lookup here — this filter runs on every request and stays DB-free. A role's
                // permissions changing takes effect on the holder's next login/token refresh.
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_" + claims.role()));
                claims.permissions().forEach(permission -> authorities.add(new SimpleGrantedAuthority("PERM_" + permission)));
                var auth = new UsernamePasswordAuthenticationToken(claims.email(), null, authorities);
                auth.setDetails(claims);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (IllegalArgumentException ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
