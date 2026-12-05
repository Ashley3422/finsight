package com.finsight.auth.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class EmailVerificationTokenTest {

    private static final String EMAIL = "asligonca@gmail.com";
    private static final Instant EXPIRES_AT = Instant.parse("2026-12-05T12:00:00Z");

    private EmailVerificationToken newToken() {
        return EmailVerificationToken.issue(1L, EMAIL, "token-hash", EXPIRES_AT);
    }

    // ---------- isExpired() : sınır değerleri ----------

    @Test
    void isExpired_oneSecondBeforeExpiry_returnsFalse() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isExpired(EXPIRES_AT.minusSeconds(1))).isFalse();
    }

    @Test
    void isExpired_atExactExpiry_returnsTrue() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isExpired(EXPIRES_AT)).isTrue();
    }

    @Test
    void isExpired_oneSecondAfterExpiry_returnsTrue() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isExpired(EXPIRES_AT.plusSeconds(1))).isTrue();
    }

    // ---------- markUsed() ----------

    @Test
    void markUsed_firstTime_setsUsedAt() {
        // Arrange
        EmailVerificationToken token = newToken();
        Instant now = EXPIRES_AT.minusSeconds(60);

        // Act
        token.markUsed(now);

        // Assert
        assertThat(token.getUsedAt()).isEqualTo(now);
        assertThat(token.isUsed()).isTrue();
    }

    @Test
    void markUsed_twice_throwsIllegalStateException() {
        // Arrange
        EmailVerificationToken token = newToken();
        token.markUsed(EXPIRES_AT.minusSeconds(60));

        // Act + Assert
        assertThatIllegalStateException()
                .isThrownBy(() -> token.markUsed(EXPIRES_AT.minusSeconds(30)))
                .withMessage("Token zaten kullanılmış");
    }

    // ---------- isUsable() ----------

    @Test
    void isUsable_notUsedAndNotExpired_returnsTrue() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isUsable(EXPIRES_AT.minusSeconds(60))).isTrue();
    }

    @Test
    void isUsable_afterMarkUsed_returnsFalse() {
        // Arrange
        EmailVerificationToken token = newToken();
        token.markUsed(EXPIRES_AT.minusSeconds(60));

        // Act + Assert
        assertThat(token.isUsable(EXPIRES_AT.minusSeconds(30))).isFalse();
    }

    // ---------- isIssuedFor() ----------

    @Test
    void isIssuedFor_sameEmail_returnsTrue() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isIssuedFor(EMAIL)).isTrue();
    }

    @Test
    void isIssuedFor_differentEmail_returnsFalse() {
        // Arrange
        EmailVerificationToken token = newToken();

        // Act + Assert
        assertThat(token.isIssuedFor("aysefff@gmail.com")).isFalse();
    }
}