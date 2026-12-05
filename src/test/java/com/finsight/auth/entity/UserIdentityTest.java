package com.finsight.auth.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class UserIdentityTest {

    // ---------- local() ----------

    @Test
    void local_withValidHash_createsLocalIdentity() {
        // Act
        UserIdentity identity = UserIdentity.local(1L, "hash2345");

        // Assert
        assertThat(identity.getProvider()).isEqualTo(AuthProvider.LOCAL);
        assertThat(identity.getPasswordHash()).isEqualTo("hash2345");
        assertThat(identity.getProviderUserId()).isNull();
    }

    @Test
    void local_withNullHash_throwsNullPointerException() {
        // Act + Assert
        assertThatNullPointerException()
                .isThrownBy(() -> UserIdentity.local(1L, null))
                .withMessage("LOCAL kimlik için passwordHash zorunlu");
    }

    // ---------- external() ----------

    @Test
    void external_withGoogle_createsExternalIdentity() {
        // Act
        UserIdentity identity = UserIdentity.external(1L, AuthProvider.GOOGLE, "google-sub-123");

        // Assert
        assertThat(identity.getProvider()).isEqualTo(AuthProvider.GOOGLE);
        assertThat(identity.getProviderUserId()).isEqualTo("google-sub-123");
        assertThat(identity.getPasswordHash()).isNull();
    }

    @Test
    void external_withLocalProvider_throwsIllegalArgumentException() {
        // Act + Assert
        assertThatIllegalArgumentException()
                .isThrownBy(() -> UserIdentity.external(1L, AuthProvider.LOCAL, "abc"))
                .withMessage("LOCAL kimlik için local() kullanılmalı");
    }

    @Test
    void external_withNullProviderUserId_throwsNullPointerException() {
        // Act + Assert
        assertThatNullPointerException()
                .isThrownBy(() -> UserIdentity.external(1L, AuthProvider.GOOGLE, null))
                .withMessage("Harici kimlik için providerUserId zorunlu");
    }

    // ---------- changePassword() ----------

    @Test
    void changePassword_onLocalIdentity_updatesHash() {
        // Arrange
        UserIdentity identity = UserIdentity.local(1L, "eski-hash");

        // Act
        identity.changePassword("yeni-hash");

        // Assert
        assertThat(identity.getPasswordHash()).isEqualTo("yeni-hash");
    }

    @Test
    void changePassword_onExternalIdentity_throwsIllegalStateException() {
        // Arrange
        UserIdentity identity = UserIdentity.external(1L, AuthProvider.GOOGLE, "google-sub-123");

        // Act + Assert
        assertThatIllegalStateException()
                .isThrownBy(() -> identity.changePassword("yeni-hash"))
                .withMessage("Sadece LOCAL kimliğin şifresi olur");
    }

    // ---------- recordLogin() ----------

    @Test
    void recordLogin_setsLastLoginAt() {
        // Arrange
        UserIdentity identity = UserIdentity.local(1L, "hash2345");
        Instant now = Instant.parse("2026-12-05T12:00:00Z");

        // Act
        identity.recordLogin(now);

        // Assert
        assertThat(identity.getLastLoginAt()).isEqualTo(now);
    }
}