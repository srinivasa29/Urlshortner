package com.example.urlshortener.controller;

import com.example.urlshortener.entity.User;
import com.example.urlshortener.entity.ShortUrl;
import com.example.urlshortener.repository.UserRepository;
import com.example.urlshortener.service.ShortUrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final UserRepository userRepo;
    private final ShortUrlService shortUrlService;

    public DashboardController(UserRepository userRepo, ShortUrlService shortUrlService) {
        this.userRepo = userRepo;
        this.shortUrlService = shortUrlService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> myUrls() {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username).orElse(null);

        if (user == null)
            return ResponseEntity.status(401).body("User not found");

        List<ShortUrl> urls = shortUrlService.getUrlsForUser(user);
        return ResponseEntity.ok(urls);
    }

    @GetMapping("/urls/all")
    public ResponseEntity<?> allUrls() {
        List<ShortUrl> urls = shortUrlService.getAllUrls();
        return ResponseEntity.ok(urls);
    }

    @DeleteMapping("/dashboard/{id}")
    public ResponseEntity<?> deleteUrl(@PathVariable("id") Long id) {
        boolean deleted = shortUrlService.deleteUrl(id);
        if (deleted) {
            return ResponseEntity.ok().body("Deleted");
        } else {
            return ResponseEntity.status(403).body("Forbidden or not found");
        }
    }
}
