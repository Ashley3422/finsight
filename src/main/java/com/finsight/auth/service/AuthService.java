package com.finsight.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finsight.auth.dto.RegisterRequest;
import com.finsight.auth.dto.RegisterResponse;
import com.finsight.auth.entity.UserIdentity;
import com.finsight.auth.repository.UserIdentityRepository;
import com.finsight.user.exception.EmailAlreadyExistsException;
import com.finsight.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final UserIdentityRepository userIdentityRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userService.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        Long userId = userService.createUser(request.firstName(), request.lastName(), request.email());

        String passwordHash = passwordEncoder.encode(request.password());
        userIdentityRepository.save(UserIdentity.local(userId, passwordHash));

        return new RegisterResponse(userId, request.email());
    }
}