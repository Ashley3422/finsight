package com.finsight.user.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Setter
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Setter
    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Setter
    @Column(name = "phone", length = 20)
    private String phone;

    @Setter
    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // ---------- Oluşturma ----------

    private User(String firstName, String lastName, String email) {
        this.firstName = Objects.requireNonNull(firstName, "isim boş olamaz");
        this.lastName = lastName;
        this.email = Objects.requireNonNull(email, "email boş olamaz");
    }

    public static User create(String firstName, String lastName, String email) {
        return new User(firstName, lastName, email);
    }

    // ---------- İş metodları ----------

    public void requestDeletion(Instant now) {
        if (this.deletedAt != null) {
            return; // zaten talep edilmiş, 30 günlük süre sıfırlanmasın
        }
        this.deletedAt = Objects.requireNonNull(now, "now zorunlu");
    }

    public void restore() {
        if (this.deletedAt == null) {
            return; // silinmemiş hesap, geri alınacak bir şey yok
        }
        this.deletedAt = null;
    }

    public void verifyEmail() {
        this.emailVerified = true;
    }

    public void changeEmail(String newEmail) {
        if (this.email.equals(newEmail)) {
            return; // aynı email: doğrulama boşuna sıfırlanmasın
        }
        this.email = newEmail;
        this.emailVerified = false;
    }

    // ---------- equals / hashCode ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return User.class.hashCode(); // sabit: hiç değişmez
    }
}