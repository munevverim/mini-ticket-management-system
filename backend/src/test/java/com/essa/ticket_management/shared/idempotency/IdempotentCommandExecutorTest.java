package com.essa.ticket_management.shared.idempotency;

import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotentCommandExecutorTest {
    @Mock IdempotencyRecordRepository records;
    @Mock CurrentUserProvider currentUser;
    @Mock EntityManager entityManager;
    @Mock ObjectMapper objectMapper;
    @Mock Query query;
    @Mock User user;
    @InjectMocks IdempotentCommandExecutor executor;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUser.get()).thenReturn(user);
        when(user.getId()).thenReturn(userId);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(eq("lockKey"), anyString())).thenReturn(query);
    }

    @Test
    void executesAndStoresFirstRequest() {
        TestRequest request = new TestRequest("ticket");
        TestResponse response = new TestResponse(42L);
        when(objectMapper.writeValueAsString(request)).thenReturn("request-json");
        when(objectMapper.writeValueAsString(response)).thenReturn("response-json");
        when(records.findByUserIdAndOperationAndIdempotencyKey(userId, "CREATE", "key-1"))
                .thenReturn(Optional.empty());

        assertSame(response, executor.execute("CREATE", "key-1", request, TestResponse.class, () -> response));

        ArgumentCaptor<IdempotencyRecord> saved = ArgumentCaptor.forClass(IdempotencyRecord.class);
        verify(records).save(saved.capture());
        assertEquals("response-json", saved.getValue().getResponseBody());
        assertEquals(64, saved.getValue().getRequestHash().length());
    }

    @Test
    void returnsStoredResponseWithoutExecutingCommand() {
        TestRequest request = new TestRequest("ticket");
        when(objectMapper.writeValueAsString(request)).thenReturn("request-json");
        String hash = sha256("request-json");
        var existing = new IdempotencyRecord(userId, "CREATE", "key-1", hash, "response-json");
        when(records.findByUserIdAndOperationAndIdempotencyKey(userId, "CREATE", "key-1"))
                .thenReturn(Optional.of(existing));
        TestResponse stored = new TestResponse(42L);
        when(objectMapper.readValue("response-json", TestResponse.class)).thenReturn(stored);
        @SuppressWarnings("unchecked") Supplier<TestResponse> command = mock(Supplier.class);

        assertSame(stored, executor.execute("CREATE", "key-1", request, TestResponse.class, command));
        verifyNoInteractions(command);
        verify(records, never()).save(any());
    }

    private String sha256(String value) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new AssertionError(exception);
        }
    }

    private record TestRequest(String value) {}
    private record TestResponse(Long id) {}
}
