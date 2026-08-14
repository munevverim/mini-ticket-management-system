package com.essa.ticket_management.auth.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {
    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) return true;
        if (password.length() < 8 || password.length() > 128) return false;
        boolean uppercase = false, lowercase = false, digit = false, special = false;
        for (int index = 0; index < password.length();) {
            int character = password.codePointAt(index);
            if (Character.isWhitespace(character)) return false;
            uppercase |= Character.isUpperCase(character);
            lowercase |= Character.isLowerCase(character);
            digit |= Character.isDigit(character);
            special |= !Character.isLetterOrDigit(character);
            index += Character.charCount(character);
        }
        return uppercase && lowercase && digit && special;
    }
}
