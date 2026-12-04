package com.finsight.user.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finsight.user.entity.User;
import com.finsight.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    @Transactional
    public Long createUser(String firstName, String lastName, String email) {
        User user = User.create(firstName, lastName, normalize(email));
        return userRepository.save(user).getId();
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}