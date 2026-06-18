package com.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserStore userStore;
    private final InputSanitizer sanitizer;
    private final RateLimiter rateLimiter;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    public AuthService(UserStore userStore, InputSanitizer sanitizer, RateLimiter rateLimiter) {
        this.userStore = userStore;
        this.sanitizer = sanitizer;
        this.rateLimiter = rateLimiter;
    }

    public void register(String rawEmail, String rawPassword) {
        String email = sanitizer.sanitizeEmail(rawEmail);
        String password = sanitizer.sanitizePassword(rawPassword);

        if (userStore.exists(email)) {
            throw new DuplicateEmailException("Email already registered");
        }

        userStore.save(email, bcrypt.encode(password));
    }

    public void login(String rawEmail, String rawPassword, String ip) {
        rateLimiter.checkAndRecord(ip);

        String email = sanitizer.sanitizeEmail(rawEmail);
        String password = sanitizer.sanitizePassword(rawPassword);

        String hash = userStore.getHash(email);
        if (hash == null || !bcrypt.matches(password, hash)) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        rateLimiter.reset(ip);
    }
}
