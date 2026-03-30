package com.example.urlshortener.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "short_urls")
public class ShortUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalUrl;

    @Column(unique = true)
    private String shortCode;

    private long visitCount;  // 🔥 REQUIRED

    private Instant lastAccessed;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public ShortUrl() {}

    // ----------------------
    // GETTERS / SETTERS
    // ----------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }

    public String getShortCode() { return shortCode; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }

    public long getVisitCount() { return visitCount; }      // 🔥 REQUIRED
    public void setVisitCount(long visitCount) { this.visitCount = visitCount; }

    public Instant getLastAccessed() { return lastAccessed; }
    public void setLastAccessed(Instant lastAccessed) { this.lastAccessed = lastAccessed; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
