package com.medishop.portal.service;

import com.medishop.portal.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secretKey}")
    private String secretKey;

    private SecretKey getKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
       return Jwts.builder().
                subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("name", user.getName())
                .claim("role", user.getRoles())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+60*1000*60))
                .signWith(getKey())
                .compact();
    }
    public String generateRefreshToken(User user) {
        return Jwts.builder().
                subject(user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+1000L*60*60*24*30*3))
                .signWith(getKey())
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        String userId= Jwts.parser().
                verifyWith(getKey())
                .build().parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return Long.valueOf(userId);
    }
}
