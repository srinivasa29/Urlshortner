package com.example.urlshortener.service;

import com.example.urlshortener.entity.User;
import com.example.urlshortener.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public User register(String username, String email, String rawPassword) {
        String hashed = encoder.encode(rawPassword);
        User u = new User(username, email, hashed);
        return repo.save(u);
    }
}
