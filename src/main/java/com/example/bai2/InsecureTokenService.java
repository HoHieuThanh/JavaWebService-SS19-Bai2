package com.example.bai2;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class InsecureTokenService {
    private static final String SECRET_KEY =
            System.getenv().getOrDefault("JWT_SECRET_KEY",
                    "MySuperSecretKeyForJWTAtLeast32CharactersLong");
    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateAccessToken(String username) {
        Instant now = Instant.now();
        Instant expiry = now.plus(ACCESS_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            System.out.println("Token validation failed: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        InsecureTokenService service = new InsecureTokenService();
        System.out.println("TAO TOKEN HOP LE");
        String validToken = service.generateAccessToken("testUser");
        System.out.println("Token da tao:");
        System.out.println(validToken);
        System.out.println("Ket qua xac thuc token hop le: " + service.validateToken(validToken));

        System.out.println("\nKIEM TRA THOI GIAN SONG CUA TOKEN");
        Claims claims =
                Jwts.parserBuilder()
                        .setSigningKey(service.getSigningKey())
                        .build()
                        .parseClaimsJws(validToken)
                        .getBody();

        System.out.println("Thoi diem tao token: " + claims.getIssuedAt());
        System.out.println("Thoi diem het han: " + claims.getExpiration());
        long diff = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        System.out.println("So phut ton tai cua token: " + diff / 1000 / 60);

        System.out.println("\nMO PHONG TAN CONG");
        String fakeSecretKey = "WrongSecretKey12345678901234567890";
        Key attackerKey = Keys.hmacShaKeyFor(fakeSecretKey.getBytes());
        String forgedToken =
                Jwts.builder()
                        .setSubject("admin")
                        .setIssuedAt(new Date())
                        .setExpiration(Date.from(Instant.now().plus(15, ChronoUnit.MINUTES)))
                        .signWith(attackerKey, SignatureAlgorithm.HS256)
                        .compact();
        System.out.println("Ket qua xac thuc token gia mao: " + service.validateToken(forgedToken));
    }
}