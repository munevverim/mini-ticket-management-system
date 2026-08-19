package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReopenTicketRequestTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsReasonUpToOneThousandCharacters() {
        assertTrue(validator.validate(new ReopenTicketRequest("a".repeat(1000))).isEmpty());
    }

    @Test
    void rejectsBlankReason() {
        var violations = validator.validate(new ReopenTicketRequest("   "));

        assertEquals(1, violations.size());
        assertEquals("reason", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void rejectsReasonLongerThanOneThousandCharacters() {
        var violations = validator.validate(new ReopenTicketRequest("a".repeat(1001)));

        assertEquals(1, violations.size());
    }
}
