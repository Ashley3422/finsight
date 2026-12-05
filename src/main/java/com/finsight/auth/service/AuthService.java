package com.finsight.auth.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finsight.auth.dto.LoginRequest;
import com.finsight.auth.dto.LoginResponse;
import com.finsight.auth.dto.RegisterRequest;
import com.finsight.auth.dto.RegisterResponse;
import com.finsight.auth.entity.AuthProvider;
import com.finsight.auth.entity.UserIdentity;
import com.finsight.auth.repository.UserIdentityRepository;
import com.finsight.auth.security.AuthUser;
import com.finsight.user.dto.CreatedUser;
import com.finsight.user.exception.EmailAlreadyExistsException;
import com.finsight.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final UserIdentityRepository userIdentityRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final Clock clock;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userService.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        CreatedUser created = userService.createUser(request.firstName(), request.lastName(), request.email());

        String passwordHash = passwordEncoder.encode(request.password());
        userIdentityRepository.save(UserIdentity.local(created.id(), passwordHash));

        return new RegisterResponse(created.id(), created.email());
    }

    // Dirty checking için @Transactional şart: save() yok, UPDATE commit'te otomatik (Ders 36)
    @Transactional
    public LoginResponse login(LoginRequest request) {
        UsernamePasswordAuthenticationToken unauthenticatedToken =
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password());

        // Yanlış şifre / olmayan email → BadCredentialsException buradan çıkar, yakalanmaz (Ders 33, 25)
        Authentication authentication = authenticationManager.authenticate(unauthenticatedToken);

        AuthUser authUser = (AuthUser) authentication.getPrincipal();

        UserIdentity identity = userIdentityRepository.findByUserIdAndProvider(authUser.userId(), AuthProvider.LOCAL)
                .orElseThrow(() -> new IllegalStateException("LOCAL identity missing for userId: " + authUser.userId()));

        identity.recordLogin(Instant.now(clock));

        return new LoginResponse(authUser.userId());
    }
}