package com.finsight.auth.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.finsight.auth.entity.AuthProvider;
import com.finsight.auth.entity.UserIdentity;
import com.finsight.auth.repository.UserIdentityRepository;
import com.finsight.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AuthUserDetailsService implements UserDetailsService{
    private final UserService userService;
    private final UserIdentityRepository userIdentityRepository;    
    @Override 
    public UserDetails loadUserByUsername(String email)
    {
        //TODO1
        Long userId=userService.findIdByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        UserIdentity userIdentity=userIdentityRepository.findByUserIdAndProvider(userId, AuthProvider.LOCAL).orElseThrow(() -> new UsernameNotFoundException("User identity not found for userId: "+ userId));
        return new AuthUser(userId, email, userIdentity.getPasswordHash());
    }
    }