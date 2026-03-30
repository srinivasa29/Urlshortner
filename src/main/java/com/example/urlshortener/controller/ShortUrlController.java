package com.example.urlshortener.controller;

import com.example.urlshortener.dto.ShortenRequest;
import com.example.urlshortener.dto.ShortenResponse;
import com.example.urlshortener.entity.ShortUrl;
import com.example.urlshortener.repository.UserRepository;
import com.example.urlshortener.service.ShortUrlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ShortUrlController {

    private final ShortUrlService service;
    private final UserRepository userRepo;

    public ShortUrlController(ShortUrlService service, UserRepository userRepo) {
        this.service = service;
        this.userRepo = userRepo;
    }

    // SHORTEN
    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shorten(@RequestBody ShortenRequest req) {
        ShortUrl saved = service.shorten(req.getUrl());
        String finalShort = "/api/r/" + saved.getShortCode();

        return ResponseEntity.ok(
                new ShortenResponse(saved.getOriginalUrl(), finalShort)
        );
    }

    // REDIRECT
    @GetMapping("/r/{code}")
    public ResponseEntity<?> redirect(@PathVariable String code) {
        String target = service.redirect(code);

        HttpHeaders h = new HttpHeaders();
        h.add("Location", target);
        return ResponseEntity.status(302).headers(h).build();
    }

    // USER URL LIST
    @GetMapping("/user/urls")
    public ResponseEntity<?> myUrls() {

        String username = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        var user = userRepo.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.status(401).build();

        List<ShortUrl> urls = service.getUrlsForUser(user);

        return ResponseEntity.ok(
                urls.stream().map(u -> Map.of(
                                "originalUrl", u.getOriginalUrl(),
                                "shortUrl", "/api/r/" + u.getShortCode(),
                                "visitCount", u.getVisitCount()
                        ))
                        .toList()
        );
    }
}
