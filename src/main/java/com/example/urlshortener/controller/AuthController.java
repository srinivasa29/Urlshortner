package com.example.urlshortener.controller;

import com.example.urlshortener.dto.AuthRequest;
import com.example.urlshortener.dto.AuthResponse;
import com.example.urlshortener.entity.User;
import com.example.urlshortener.repository.UserRepository;
import com.example.urlshortener.security.JwtUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil,
                          UserRepository repo, PasswordEncoder encoder) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.repo = repo;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        logger.info("Login attempt for username: {}", request.getUsername());

        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            logger.warn("Login failed for username: {}", request.getUsername());
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        String token = jwtUtil.generateToken(request.getUsername());

        logger.info("Login successful for username: {}", request.getUsername());

        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        logger.info("Registration attempt: username={} email={}", req.getUsername(), req.getEmail());

        if (repo.existsByUsername(req.getUsername())) {
            logger.warn("Registration failed - Username exists: {}", req.getUsername());
            return ResponseEntity.badRequest().body("Username already exists");
        }

        if (repo.existsByEmail(req.getEmail())) {
            logger.warn("Registration failed - Email exists: {}", req.getEmail());
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User(
                req.getUsername(),
                req.getEmail(),
                encoder.encode(req.getPassword())
        );

        user.setUrls(new ArrayList<>());

        repo.save(user);

        logger.info("User registered successfully: {}", req.getUsername());

        return ResponseEntity.ok("Registration Successful");
    }
}
