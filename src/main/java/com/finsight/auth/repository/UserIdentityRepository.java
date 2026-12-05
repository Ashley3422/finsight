package com.finsight.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.finsight.auth.entity.AuthProvider;import com.finsight.auth.entity.UserIdentity;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, Long> {
    Optional<UserIdentity> findByUserIdAndProvider(Long userId, AuthProvider provider);

}