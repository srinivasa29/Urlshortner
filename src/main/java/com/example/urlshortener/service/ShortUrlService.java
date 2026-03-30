package com.example.urlshortener.service;

import com.example.urlshortener.entity.ShortUrl;
import com.example.urlshortener.entity.User;
import com.example.urlshortener.repository.ShortUrlRepository;
import com.example.urlshortener.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ShortUrlService {

    private static final Logger logger = LoggerFactory.getLogger(ShortUrlService.class);

    private final ShortUrlRepository repo;
    private final UserRepository userRepo;

    public ShortUrlService(ShortUrlRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public ShortUrl shorten(String originalUrl) {
        String code = UUID.randomUUID().toString().substring(0, 6);
        logger.info("Generating short code={} for URL={}", code, originalUrl);
        return createShortUrl(originalUrl, code);
    }

    public ShortUrl createShortUrl(String originalUrl, String code) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username).orElse(null);

        if (user == null) {
            logger.error("Short URL creation failed — User not found in context");
            throw new RuntimeException("User not found");
        }

        ShortUrl s = new ShortUrl();
        s.setOriginalUrl(originalUrl);
        s.setShortCode(code);
        s.setVisitCount(0L);
        s.setUser(user);

        ShortUrl saved = repo.save(s);

        logger.info("Short URL created: user={} originalUrl={} shortCode={}",
                user.getUsername(), originalUrl, code);

        return saved;
    }

    public String redirect(String code) {

        logger.info("Redirect request for shortCode={}", code);

        ShortUrl url = repo.findByShortCode(code)
                .orElseThrow(() -> {
                    logger.error("Redirect failed — shortCode={} not found", code);
                    return new RuntimeException("URL not found");
                });

        url.setVisitCount(url.getVisitCount() + 1);
        url.setLastAccessed(Instant.now());
        repo.save(url);

        logger.info("URL redirected: shortCode={} -> {}", code, url.getOriginalUrl());

        return url.getOriginalUrl();
    }

    public List<ShortUrl> getUrlsForUser(User user) {
        logger.info("Fetching URLs for user={}", user.getUsername());
        return repo.findAllByUser(user);
    }

    public List<ShortUrl> getAllUrls() {
        logger.info("Fetching all short URLs");
        return repo.findAll();
    }

    public boolean deleteUrl(Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username).orElse(null);

        if (user == null) {
            logger.warn("Delete failed — no authenticated user in context");
            return false;
        }

        return repo.findById(id).map(url -> {
            if (!url.getUser().getId().equals(user.getId())) {
                logger.warn("Delete failed — user {} not owner of url id={}", username, id);
                return false;
            }
            repo.delete(url);
            logger.info("Deleted url id={} by user={}", id, username);
            return true;
        }).orElse(false);
    }
}
