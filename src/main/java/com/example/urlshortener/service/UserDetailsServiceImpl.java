package com.example.urlshortener.service;

import com.example.urlshortener.entity.User;
import com.example.urlshortener.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// ✅ Import Spring Security's User builder explicitly
import org.springframework.security.core.userdetails.User.UserBuilder;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repo;

    public UserDetailsServiceImpl(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // ✅ Use Spring Security's UserBuilder, not your entity
        UserBuilder builder = org.springframework.security.core.userdetails.User.withUsername(u.getUsername());
        builder.password(u.getPassword());
        builder.authorities("ROLE_USER");

        return builder.build();
    }
}
