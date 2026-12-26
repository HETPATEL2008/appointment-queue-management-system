package com.clinicqueue.appointmentqueuesystem.security.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.ResponseCookie;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class AuthCookieServiceTest {

    private AuthCookieService authCookieService;

    @BeforeEach
    void setUp() {

        authCookieService = new AuthCookieService();

        ReflectionTestUtils.setField(
                authCookieService,
                "cookieName",
                "accessToken"
        );

        ReflectionTestUtils.setField(
                authCookieService,
                "secure",
                false
        );

        ReflectionTestUtils.setField(
                authCookieService,
                "sameSite",
                "Lax"
        );

        ReflectionTestUtils.setField(
                authCookieService,
                "cookiePath",
                "/api"
        );

        ReflectionTestUtils.setField(
                authCookieService,
                "jwtExpiration",
                86400000L
        );
    }

    @Test
    void createAccessTokenCookie_shouldCreateCorrectCookie() {

        ResponseCookie cookie =
                authCookieService.createAccessTokenCookie("mock-jwt-token");

        assertThat(cookie.getName()).isEqualTo("accessToken");
        assertThat(cookie.getValue()).isEqualTo("mock-jwt-token");

        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecure()).isFalse();

        assertThat(cookie.getSameSite()).isEqualTo("Lax");
        assertThat(cookie.getPath()).isEqualTo("/api");

        assertThat(cookie.getMaxAge())
                .isEqualTo(Duration.ofMillis(86400000L));
    }

    @Test
    void clearAccessTokenCookie_shouldClearCookie() {

        ResponseCookie cookie =
                authCookieService.clearAccessTokenCookie();

        assertThat(cookie.getName()).isEqualTo("accessToken");
        assertThat(cookie.getValue()).isEmpty();

        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecure()).isFalse();

        assertThat(cookie.getSameSite()).isEqualTo("Lax");
        assertThat(cookie.getPath()).isEqualTo("/api");

        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ZERO);
    }
}
