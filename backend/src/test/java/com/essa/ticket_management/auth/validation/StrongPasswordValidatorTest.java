package com.essa.ticket_management.auth.validation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StrongPasswordValidatorTest {
    private final StrongPasswordValidator validator = new StrongPasswordValidator();
    @Test void acceptsPasswordThatMeetsEveryRule() { assertTrue(validator.isValid("Güvenli123!", null)); }
    @Test void letsNotBlankHandleNull() { assertTrue(validator.isValid(null, null)); }
    @Test void rejectsShortPassword() { assertFalse(validator.isValid("Aa1!", null)); }
    @Test void rejectsPasswordWithoutUppercase() { assertFalse(validator.isValid("guvenli123!", null)); }
    @Test void rejectsPasswordWithoutLowercase() { assertFalse(validator.isValid("GUVENLI123!", null)); }
    @Test void rejectsPasswordWithoutNumber() { assertFalse(validator.isValid("GuvenliParola!", null)); }
    @Test void rejectsPasswordWithoutSpecialCharacter() { assertFalse(validator.isValid("Guvenli123", null)); }
    @Test void rejectsPasswordContainingWhitespace() { assertFalse(validator.isValid("Guvenli 123!", null)); }
}
