package com.finsight.auth.entity;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "email_verification_tokens")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private EmailVerificationToken(Long userId, String email, String tokenHash, Instant expiresAt) {
        this.userId = Objects.requireNonNull(userId, "userId zorunlu");
        this.email = Objects.requireNonNull(email, "email zorunlu");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash zorunlu");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt zorunlu");
    }

    // Yeni token üret: ham token değil, SHA-256 hash'i saklanır
    public static EmailVerificationToken issue(Long userId, String email,
                                               String tokenHash, Instant expiresAt) {
        return new EmailVerificationToken(userId, email, tokenHash, expiresAt);
    }

    public boolean isUsed() {
        return this.usedAt != null;
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(this.expiresAt); // now >= expiresAt
    }

    public boolean isUsable(Instant now) {
        return !isUsed() && !isExpired(now);
    }

    // Ders 13: token, gönderildiği email hâlâ güncel ise geçerli
    public boolean isIssuedFor(String currentEmail) {
        return this.email.equals(currentEmail);
    }

    public void markUsed(Instant now) {
        if (isUsed()) {
            throw new IllegalStateException("Token zaten kullanılmış");
        }
        this.usedAt = Objects.requireNonNull(now, "now zorunlu");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmailVerificationToken other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return EmailVerificationToken.class.hashCode();
    }
}