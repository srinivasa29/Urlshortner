package com.example.urlshortener.repository;

import com.example.urlshortener.entity.ShortUrl;
import com.example.urlshortener.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    Optional<ShortUrl> findByShortCode(String code);
    List<ShortUrl> findAllByUser(User user);
    boolean existsByShortCode(String code);
}
