package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.shared.exception.*;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {
    private final UserRepository userRepository;
    public User get() {
        var authentication=SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null || !(authentication.getDetails() instanceof TokenService.TokenClaims claims))
            throw new UnauthorizedException();
        return userRepository.findById(claims.userId()).orElseThrow(() -> new UnauthorizedException());
    }
}
