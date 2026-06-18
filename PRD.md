# PRD: Simple Auth App

**Version:** 1.1 | **Date:** 2026-06-18 | **Stack:** Java 17 + Spring Boot + Plain HTML/CSS/JS

---

## Overview

Authentication app with a static frontend and REST backend. Users register and login via browser UI. Credentials stored in-memory — no database. Backend serves both the API and the static frontend.

---

## Goals

- Users can register with email + password via browser UI
- Users can login with email + password via browser UI
- Passwords hashed with BCrypt
- No persistent storage (in-memory only)
- Frontend served by Spring Boot (no separate server)

---

## Non-Goals

- Sessions, JWT, or token management
- Password reset / account recovery
- Roles, permissions, or authorization
- Frontend framework (React, Vue, etc.)

---

## API Contract

### `POST /api/auth/register`
```
Request:  { "email": "test@example.com", "password": "mypassword" }
Response: 200 "Register Successful"
          409 "Email already registered"
          400 "Validation error: <reason>"
```

### `POST /api/auth/login`
```
Request:  { "email": "test@example.com", "password": "mypassword" }
Response: 200 "Login Successful"
          401 "Invalid email or password"
          400 "Validation error: <reason>"
          429 "Too many attempts. Try again later."
```

---

## Validation Rules

| Field    | Rules |
|----------|-------|
| email    | Non-null, valid RFC 5322 format, max 254 chars, trimmed, lowercased |
| password | Non-null, 8–72 chars, no control characters, trimmed |

### Edge Cases

| Threat | Mitigation |
|--------|------------|
| SQL Injection | No DB used; input sanitized via regex/strip of special chars |
| XSS / script injection | Input stripped of HTML/script tags before processing |
| Duplicate email | `409 Conflict` on register |
| Invalid credentials | Generic `401` (no email enumeration) |
| Brute force | Per-IP attempt counter (max 5 attempts / 15 min, in-memory) |
| Null / blank input | `400 Bad Request` with reason |

---

## Code Structure (Vertical Slice)

```
src/main/java/com/auth/
  AuthController.java      # routes only — no logic
  AuthRequest.java         # DTO with Bean Validation annotations
  AuthService.java         # business logic: register, login
  UserStore.java           # in-memory ConcurrentHashMap of email → hashed pw
  InputSanitizer.java      # strip/validate raw strings
  RateLimiter.java         # per-IP attempt tracking

src/main/resources/static/
  index.html               # landing page → redirects to login
  login.html               # login form
  register.html            # register form
  css/style.css            # shared styles
  js/auth.js               # fetch calls to API, inline feedback (no reload)

src/test/java/com/auth/
  AuthControllerTest.java  # MockMvc endpoint tests
  AuthServiceTest.java     # pure logic unit tests
```

---

## Frontend Behavior

- No page reloads — JS `fetch()` calls the API
- Success/error messages rendered inline below the form
- Login page has link to register and vice versa
- `index.html` redirects to `login.html`

---

## Unit Tests Coverage

| Test | Scenario |
|------|----------|
| Register: success | Valid email + password → 200 |
| Register: duplicate | Same email twice → 409 |
| Register: invalid email | Malformed email → 400 |
| Register: weak password | < 8 chars → 400 |
| Register: blank fields | Null/empty → 400 |
| Login: success | Correct credentials → 200 |
| Login: wrong password | Correct email, wrong pw → 401 |
| Login: unknown email | → 401 (same message, no enumeration) |
| Login: brute force | 6th attempt within window → 429 |
| Sanitizer: SQL injection string | Stripped / rejected → 400 |
| Sanitizer: HTML/script tag | Stripped → 400 |
| Sanitizer: control characters | Stripped → 400 |

---

## Constraints

- Java 17, Spring Boot 3.x
- BCrypt via `spring-security-crypto` (no full Spring Security)
- In-memory store: `ConcurrentHashMap` (thread-safe, no persistence)
- Rate limiter: in-memory map, resets on restart
- No JWT, no sessions, no database
- No JS framework — vanilla fetch + DOM only
