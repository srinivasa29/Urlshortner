package com.example.urlshortener.config;

import com.example.urlshortener.security.JwtAuthenticationFilter;
import com.example.urlshortener.security.JwtUtil;
import com.example.urlshortener.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetails;
    private final JwtUtil jwtUtil;

    public SecurityConfig(UserDetailsServiceImpl userDetails, JwtUtil jwtUtil) {
        this.userDetails = userDetails;
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtUtil, userDetails);

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth

                // PUBLIC HTML pages
                .requestMatchers(
                        "/",
                        "/index",
                        "/index.html",
                        "/landing.html",
                        "/login.html",
                        "/register.html",
                        "/dashboard.html",
                        "/result.html"
                ).permitAll()

                // STATIC FILES
                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/favicon.ico"
                ).permitAll()

                // AUTH APIs
                .requestMatchers("/api/auth/**").permitAll()

                // PUBLIC REDIRECT API
                .requestMatchers("/api/r/**").permitAll()

                // PUBLIC SHORTEN API (If you want to allow shortening without login)
                .requestMatchers(HttpMethod.POST, "/api/shorten").permitAll()

                // USER DASHBOARD APIs
                .requestMatchers("/api/user/**").authenticated()

                // ANYTHING ELSE → JWT REQUIRED
                .anyRequest().authenticated()
        );

        http.headers(h -> h.frameOptions().disable());

        http.authenticationProvider(authProvider());
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetails);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
