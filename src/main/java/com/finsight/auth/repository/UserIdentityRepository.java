package com.finsight.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finsight.auth.entity.UserIdentity;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, Long> {
}