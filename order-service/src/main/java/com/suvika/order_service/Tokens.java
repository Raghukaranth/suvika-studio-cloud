package com.suvika.order_service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
public class Tokens {
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    private final StringRedisTemplate redis;

    public Tokens(StringRedisTemplate redis, @Value("${jwt.secret}") String secret) {
        this.redis = redis;
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.decoder = NimbusJwtDecoder.withSecretKey(key).build();
    }

    /** Returns the customer's email, or throws JwtException. */
    public String customerEmail(String token) {
        Jwt jwt = decoder.decode(token);
        if (!"CUSTOMER".equals(jwt.getClaimAsString("role"))) {
            throw new BadJwtException("Not a customer token");
        }
        // A signed-out session is no longer in Redis, even if the token hasn't expired
        if (jwt.getId() == null || !Boolean.TRUE.equals(redis.hasKey("session:" + jwt.getId()))) {
            throw new BadJwtException("Session ended");
        }
        return jwt.getSubject();
    }

    /** Short-lived token proving to payment-service that the caller is order-service. */
    public String serviceHeader() {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject("order-service")
                .claim("role", "SERVICE")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return "Bearer " + encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
