package com.essa.ticket_management.shared.idempotency;

import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotentCommandExecutor {
    private final IdempotencyRecordRepository records;
    private final CurrentUserProvider currentUser;
    private final EntityManager entityManager;
    private final ObjectMapper objectMapper;

    @Transactional
    public <T> T execute(String operation, String key, Object request, Class<T> responseType, Supplier<T> command) {
        var userId = currentUser.get().getId();
        String requestHash = hash(objectMapper.writeValueAsString(request));
        String lockKey = userId + ":" + operation + ":" + key;

        entityManager.createNativeQuery("select pg_advisory_xact_lock(hashtextextended(:lockKey, 0))")
                .setParameter("lockKey", lockKey)
                .getSingleResult();

        var existing = records.findByUserIdAndOperationAndIdempotencyKey(userId, operation, key);
        if (existing.isPresent()) {
            if (!existing.get().getRequestHash().equals(requestHash)) throw new IdempotencyConflictException();
            return objectMapper.readValue(existing.get().getResponseBody(), responseType);
        }

        T response = command.get();
        records.save(new IdempotencyRecord(userId, operation, key, requestHash,
                objectMapper.writeValueAsString(response)));
        return response;
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
