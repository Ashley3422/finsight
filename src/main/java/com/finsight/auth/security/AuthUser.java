package com.finsight.auth.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record AuthUser(Long userId, String email, String passwordHash) implements UserDetails {

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(); // MVP'de rol yok
    }

    // Hash log'a sızmasın (Ders 34)
    @Override
    public String toString() {
        return "AuthUser[userId=" + userId + ", email=" + email + ", passwordHash=***]";
    }
}