package com.clinicqueue.appointmentqueuesystem.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;

import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.*;

class JwtServiceTest {

    private JwtService jwtService;

    private UserDetails userDetails;

    private String secret;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        byte[] keyBytes = new byte[32];

        new java.security.SecureRandom().nextBytes(keyBytes);

        secret = Base64.getEncoder().encodeToString(keyBytes);

        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                secret
        );

        ReflectionTestUtils.setField(
                jwtService,
                "jwtExpiration",
                86400000L
        );

        userDetails = mock(UserDetails.class);

        when(userDetails.getUsername())
                .thenReturn("test@example.com");

        when(userDetails.isEnabled())
                .thenReturn(true);
    }

    @Test
    void generateToken_shouldGenerateValidToken() {

        String token = jwtService.generateToken(userDetails);

        assertThat(token).isNotBlank();

        assertThat(jwtService.extractUsername(token))
                .isEqualTo("test@example.com");
    }

    @Test
    void extractUsername_shouldReturnCorrectEmail() {

        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertThat(username).isEqualTo("test@example.com");
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {

        String token = jwtService.generateToken(userDetails);

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertThat(result).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalseForDifferentUser() {

        String token = jwtService.generateToken(userDetails);

        UserDetails anotherUser = mock(UserDetails.class);

        when(anotherUser.getUsername())
                .thenReturn("another@example.com");

        when(anotherUser.isEnabled())
                .thenReturn(true);

        boolean result = jwtService.isTokenValid(token, anotherUser);

        assertThat(result).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {

        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        long currentTime = System.currentTimeMillis();

        String expiredToken = Jwts.builder()
                .subject("test@example.com")
                .issuedAt(new Date(currentTime - 10000))
                .expiration(new Date(currentTime - 5000))
                .signWith(key)
                .compact();

        boolean result = jwtService.isTokenValid(
                expiredToken,
                userDetails
        );

        assertThat(result).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForMalformedToken() {

        boolean result = jwtService.isTokenValid(
                "this-is-not-a-valid-jwt",
                userDetails
        );

        assertThat(result).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForDisabledUser() {

        String token = jwtService.generateToken(userDetails);

        when(userDetails.isEnabled()).thenReturn(false);

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertThat(result).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForIncorrectSignature() {

        String token = jwtService.generateToken(userDetails);

        byte[] anotherKeyBytes = new byte[32];
        new java.security.SecureRandom().nextBytes(anotherKeyBytes);

        SecretKey anotherKey = Keys.hmacShaKeyFor(anotherKeyBytes);

        String incorrectlySignedToken = Jwts.builder()
                .subject("test@example.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(anotherKey)
                .compact();

        boolean result = jwtService.isTokenValid(
                incorrectlySignedToken,
                userDetails
        );

        assertThat(result).isFalse();
    }
}
