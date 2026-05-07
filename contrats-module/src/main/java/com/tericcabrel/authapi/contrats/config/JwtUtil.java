package com.tericcabrel.authapi.contrats.config;

import com.tericcabrel.authapi.employe.entity.Employe;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utilitaire JWT propre au contrats-module.
 * Utilise la même clé et le même format de token que le auth-module
 * afin que les tokens émis par auth-module soient valides ici.
 *
 * Propriété lue : security.jwt.secret-key (identique à auth-module)
 */
@Component("contratsJwtUtil")
public class JwtUtil {

    @Value("${security.jwt.secret-key}")
    private String secret;

    @Value("${security.jwt.expiration-time}")
    private long expiration;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(Employe employe) {
        return Jwts.builder()
                .setSubject(employe.getLogin())
                .claim("role", employe.getRole().name())
                .claim("id", employe.getId())
                .claim("nom", employe.getNom())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractLogin(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return (String) getClaims(token).get("role");
    }

    public Long extractId(String token) {
        return ((Number) getClaims(token).get("id")).longValue();
    }

    public boolean isTokenValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
