package com.hospital.smart_hospital.services;

import com.hospital.smart_hospital.models.User;
import com.hospital.smart_hospital.repositories.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getUsername())
            .password(user.getPassword())
            .authorities(getAuthorities(user))
            .disabled(!user.isActive())
            .build();
    }

    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        String type = user.getUserType();
        String role = (type == null || type.isBlank()) ? "PATIENT" : type.toUpperCase();
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }
}