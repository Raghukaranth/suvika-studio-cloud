package com.suvika.auth_service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.suvika.auth_service.AuthDtos.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private static final Duration SESSION_TIME = Duration.ofHours(2);

    private final UserRepository users;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final JwtEncoder jwt;
    private final JwtDecoder decoder;
    private final StringRedisTemplate redis;

    public AuthService(UserRepository users, StringRedisTemplate redis,
                       @Value("${jwt.secret}") String secret) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        if (key.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 characters");
        }
        SecretKeySpec keySpec = new SecretKeySpec(key, "HmacSHA256");
        this.users = users;
        this.redis = redis;
        this.jwt = new NimbusJwtEncoder(new ImmutableSecret<>(keySpec));
        this.decoder = NimbusJwtDecoder.withSecretKey(keySpec).build();
    }

    public AuthResponse register(RegisterRequest r) {
        String email = normalize(r.email());
        String name = r.fullName() == null ? "" : r.fullName().trim();
        String password = r.password() == null ? "" : r.password();
        if (name.isEmpty() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw error(HttpStatus.BAD_REQUEST, "Enter your name and a valid email address.");
        }
        // BCrypt only reads the first 72 bytes
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw error(HttpStatus.BAD_REQUEST, "Password must be 8 to 72 characters.");
        }
        if (users.findByEmail(email).isPresent()) {
            throw error(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        return respond(users.save(new User(email, name, passwords.encode(password))), "Account created");
    }

    public AuthResponse login(LoginRequest r) {
        User user = users.findByEmail(normalize(r.email()))
                .filter(u -> r.password() != null && passwords.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        return respond(user, "Signed in");
    }

    public void logout(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return;
        }
        try {
            redis.delete("session:" + decoder.decode(authorization.substring(7)).getId());
        } catch (JwtException e) {
            // already invalid or expired
        }
    }

    private AuthResponse respond(User user, String message) {
        Instant now = Instant.now();
        String sessionId = UUID.randomUUID().toString();
        redis.opsForValue().set("session:" + sessionId, user.getEmail(), SESSION_TIME);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(sessionId)
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plus(SESSION_TIME))
                .claim("role", "CUSTOMER")
                .build();
        String token = jwt.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthResponse(true, message, token, user.getEmail(), user.getFullName(), "CUSTOMER");
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}