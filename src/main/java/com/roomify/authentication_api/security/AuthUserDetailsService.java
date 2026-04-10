package com.roomify.authentication_api.security;

import com.roomify.authentication_api.exception.ResourceNotFoundException;
import com.roomify.authentication_api.repository.AuthUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthUserDetailsService implements UserDetailsService {

    private final AuthUserRepository authUserRepository;

    public AuthUserDetailsService(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return authUserRepository.findByEmailIgnoreCase(username)
                .map(SecurityUserPrincipal::fromUser)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
