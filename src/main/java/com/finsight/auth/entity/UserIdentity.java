package com.finsight.auth.entity;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "user_identities")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserIdentity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    private AuthProvider provider;

    @Column(name = "provider_user_id", length = 255)
    private String providerUserId;

    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private UserIdentity(Long userId, AuthProvider provider,
                         String providerUserId, String passwordHash) {
        this.userId = Objects.requireNonNull(userId, "userId zorunlu");
        this.provider = Objects.requireNonNull(provider, "provider zorunlu");
        this.providerUserId = providerUserId;
        this.passwordHash = passwordHash;
    }

    // Email + şifre ile kayıt
    public static UserIdentity local(Long userId, String passwordHash) {
        Objects.requireNonNull(passwordHash, "LOCAL kimlik için passwordHash zorunlu");
        return new UserIdentity(userId, AuthProvider.LOCAL, null, passwordHash);
    }

    // Google, Apple vb. ile giriş
    public static UserIdentity external(Long userId, AuthProvider provider, String providerUserId) {
        if (provider == AuthProvider.LOCAL) {
            throw new IllegalArgumentException("LOCAL kimlik için local() kullanılmalı");
        }
        Objects.requireNonNull(providerUserId, "Harici kimlik için providerUserId zorunlu");
        return new UserIdentity(userId, provider, providerUserId, null);
    }

    public void recordLogin(Instant now) {
        this.lastLoginAt = Objects.requireNonNull(now, "now zorunlu");
    }

    public void changePassword(String newPasswordHash) {
        if (this.provider != AuthProvider.LOCAL) {
            throw new IllegalStateException("Sadece LOCAL kimliğin şifresi olur");
        }
        this.passwordHash = Objects.requireNonNull(newPasswordHash, "newPasswordHash zorunlu");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserIdentity other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return UserIdentity.class.hashCode();
    }
}