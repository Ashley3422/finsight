package com.finsight.user.service;

import java.util.Locale;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finsight.user.dto.CreatedUser;
import com.finsight.user.entity.User;
import com.finsight.user.exception.EmailAlreadyExistsException;
import com.finsight.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String EMAIL_UNIQUE_CONSTRAINT = "uk_users_email";

    private final UserRepository userRepository;

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    @Transactional
    public CreatedUser createUser(String firstName, String lastName, String email) {
        String normalizedEmail = normalize(email);
        User user = User.create(firstName, lastName, normalizedEmail);
        try {
            User saved = userRepository.save(user);
            return new CreatedUser(saved.getId(), saved.getEmail());
        } catch (DataIntegrityViolationException e) {
            if (isEmailUniqueViolation(e)) {
                throw new EmailAlreadyExistsException(normalizedEmail);
            }
            throw e;
        }
    }

    private boolean isEmailUniqueViolation(DataIntegrityViolationException e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException cve) {
                return EMAIL_UNIQUE_CONSTRAINT.equalsIgnoreCase(cve.getConstraintName());
            }
            cause = cause.getCause();
        }
        return false;
    }
public Optional<Long>findIdByEmail(String email){
    return userRepository.findByEmail(normalize(email))
    .map(User::getId);
}
    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}