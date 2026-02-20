package com.medishop.auth.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiting service using Token Bucket algorithm (Bucket4j)
 * Prevents brute force attacks on authentication endpoints
 */
@Service
@Slf4j
public class RateLimitingService {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    @Value("${rate-limit.login.capacity:5}")
    private long loginCapacity;

    @Value("${rate-limit.login.refillTokens:5}")
    private long loginRefillTokens;

    @Value("${rate-limit.login.refillDuration:900}")
    private long loginRefillDuration;

    @Value("${rate-limit.signup.capacity:3}")
    private long signupCapacity;

    @Value("${rate-limit.signup.refillTokens:3}")
    private long signupRefillTokens;

    @Value("${rate-limit.signup.refillDuration:3600}")
    private long signupRefillDuration;

    /**
     * Check if the request from the given IP is allowed for login endpoint
     */
    public boolean isAllowedForLogin(String ipAddress) {
        String key = "login:" + ipAddress;
        Bucket bucket = cache.computeIfAbsent(key, k -> createLoginBucket());
        boolean allowed = bucket.tryConsume(1);
        
        if (!allowed) {
            log.warn("Rate limit exceeded for login from IP: {}", ipAddress);
        }
        
        return allowed;
    }

    /**
     * Check if the request from the given IP is allowed for signup endpoint
     */
    public boolean isAllowedForSignup(String ipAddress) {
        String key = "signup:" + ipAddress;
        Bucket bucket = cache.computeIfAbsent(key, k -> createSignupBucket());
        boolean allowed = bucket.tryConsume(1);
        
        if (!allowed) {
            log.warn("Rate limit exceeded for signup from IP: {}", ipAddress);
        }
        
        return allowed;
    }

    /**
     * Create bucket for login rate limiting
     * Default: 5 requests per 15 minutes
     */
    private Bucket createLoginBucket() {
        Bandwidth limit = Bandwidth.classic(
            loginCapacity,
            Refill.intervally(loginRefillTokens, Duration.ofSeconds(loginRefillDuration))
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * Create bucket for signup rate limiting
     * Default: 3 requests per hour
     */
    private Bucket createSignupBucket() {
        Bandwidth limit = Bandwidth.classic(
            signupCapacity,
            Refill.intervally(signupRefillTokens, Duration.ofSeconds(signupRefillDuration))
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * Reset rate limit for a specific IP and endpoint
     * Useful for testing or administrative purposes
     */
    public void resetRateLimit(String ipAddress, String endpoint) {
        String key = endpoint + ":" + ipAddress;
        cache.remove(key);
        log.info("Rate limit reset for IP: {} on endpoint: {}", ipAddress, endpoint);
    }
}
