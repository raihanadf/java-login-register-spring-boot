package com.auth;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class InputSanitizer {

    // matches html tags
    private static final Pattern HTML_PATTERN = Pattern.compile("<[^>]*>");
    // matches control characters (except tab/newline which trimming handles)
    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]");
    // common sql injection patterns
    private static final Pattern SQL_PATTERN = Pattern.compile(
        "(?i)(--|;|'|\"|\\bOR\\b|\\bAND\\b|\\bDROP\\b|\\bSELECT\\b|\\bINSERT\\b|\\bDELETE\\b|\\bUPDATE\\b|\\bUNION\\b|\\bEXEC\\b|\\bSCRIPT\\b)"
    );

    public String sanitizeEmail(String input) {
        if (input == null) return null;
        String cleaned = input.trim().toLowerCase();
        assertNoThreat(cleaned);
        return cleaned;
    }

    public String sanitizePassword(String input) {
        if (input == null) return null;
        String cleaned = input.trim();
        if (HTML_PATTERN.matcher(cleaned).find()) {
            throw new ValidationException("Password contains invalid characters");
        }
        if (CONTROL_CHARS.matcher(cleaned).find()) {
            throw new ValidationException("Password contains invalid characters");
        }
        return cleaned;
    }

    private void assertNoThreat(String value) {
        if (HTML_PATTERN.matcher(value).find()) {
            throw new ValidationException("Input contains invalid characters");
        }
        if (CONTROL_CHARS.matcher(value).find()) {
            throw new ValidationException("Input contains invalid characters");
        }
        if (SQL_PATTERN.matcher(value).find()) {
            throw new ValidationException("Input contains invalid characters");
        }
    }
}
