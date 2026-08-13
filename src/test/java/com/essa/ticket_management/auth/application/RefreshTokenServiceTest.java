package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.RefreshSession;
import com.essa.ticket_management.auth.infrastructure.persistence.RefreshSessionRepository;
import com.essa.ticket_management.auth.infrastructure.security.JwtConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {
    @Mock RefreshSessionRepository repository;
    @Mock JwtConfig config;
    @InjectMocks RefreshTokenService service;

    @Test
    void rotatedTokenReuseRevokesTheEntireTokenFamily() {
        UUID familyId = UUID.randomUUID();
        RefreshSession session = mock(RefreshSession.class);
        when(session.isRevoked()).thenReturn(true);
        when(session.getReplacedBy()).thenReturn("replacement-hash");
        when(session.getFamilyId()).thenReturn(familyId);
        when(repository.findByTokenHashWithUser(anyString())).thenReturn(Optional.of(session));

        assertThrows(RefreshTokenReuseException.class, () -> service.rotate("old-refresh-token"));

        verify(repository).revokeFamily(eq(familyId), any(Instant.class));
    }

    @Test
    void explicitlyRevokedTokenIsNotReportedAsReuse() {
        RefreshSession session = mock(RefreshSession.class);
        when(session.isRevoked()).thenReturn(true);
        when(session.getReplacedBy()).thenReturn(null);
        when(repository.findByTokenHashWithUser(anyString())).thenReturn(Optional.of(session));

        assertThrows(RefreshTokenRevokedException.class, () -> service.rotate("logged-out-refresh-token"));

        verify(repository, never()).revokeFamily(any(), any());
    }

    @Test
    void expiredTokenCannotBeRotated() {
        RefreshSession session = mock(RefreshSession.class);
        when(session.isRevoked()).thenReturn(false);
        when(session.isExpired(any(Instant.class))).thenReturn(true);
        when(repository.findByTokenHashWithUser(anyString())).thenReturn(Optional.of(session));

        assertThrows(RefreshTokenExpiredException.class, () -> service.rotate("expired-refresh-token"));

        verify(repository, never()).save(any());
    }
}
