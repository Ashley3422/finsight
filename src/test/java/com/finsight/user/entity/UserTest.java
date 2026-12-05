package com.finsight.user.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void create_newUser_startsWithUnverifiedEmail() {
        // Act
        User user = User.create("Ayse", "Yilmaz", "ayse@example.com");

        // Assert
        assertThat(user.isEmailVerified()).isFalse();
    }

    @Test
    void create_withNullFirstName_throwsNullPointerException() {
        // Act + Assert
        assertThatNullPointerException()
                .isThrownBy(() -> User.create(null, "Yilmaz", "ayse@example.com"))
                .withMessage("isim boş olamaz");
    }

    @Test
    void verifyEmail_setsEmailVerifiedToTrue() {
        // Arrange
        User user = User.create("Ayse", "Yilmaz", "ayse@example.com");

        // Act
        user.verifyEmail();

        // Assert
        assertThat(user.isEmailVerified()).isTrue();
    }

    @Test
    void changeEmail_withSameEmail_keepsVerification() {
        // Arrange
        User user = User.create("Ayse", "Yilmaz", "ayse@example.com");
        user.verifyEmail();

        // Act
        user.changeEmail("ayse@example.com");

        // Assert
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getEmail()).isEqualTo("ayse@example.com");
    }

    @Test
    void changeEmail_withNewEmail_updatesEmailAndResetsVerification() {
        // Arrange
        User user = User.create("Ayse", "Yilmaz", "ayse@example.com");
        user.verifyEmail();

        // Act
        user.changeEmail("ayse.yeni@example.com");

        // Assert
        assertThat(user.getEmail()).isEqualTo("ayse.yeni@example.com");
        assertThat(user.isEmailVerified()).isFalse();
    }
}