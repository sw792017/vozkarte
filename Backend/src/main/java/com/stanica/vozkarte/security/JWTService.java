package com.stanica.vozkarte.security;

import com.stanica.vozkarte.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JWTService {
    @Value("${jwt.expiration}")
    private int jwtexpiration;

    @Value("${jwt.secret}")
    private String key;

    @Value("${crypto.secret}")
    public void setCryptoSecret(String cryptoSecret) {
        CryptoUtil.setSecret(cryptoSecret);
    }

    public String generateToken(String username, Role role) {
        Map<String, Object> claims = new HashMap<String, Object>();
        claims.put("role", role);

        try {
            String encryptedEmail = CryptoUtil.encrypt(username);

            return Jwts.builder()
                    .claims()
                    .add(claims)
                    .subject(encryptedEmail)
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() + jwtexpiration))
                    .and()
                    .signWith(getKey())
                    .compact();
        }catch (Exception e) {
            throw new RuntimeException("Email encryption failed", e);
        }
    }

    private SecretKey getKey() {
        byte[] encodedKey = Decoders.BASE64.decode(key);
        return Keys.hmacShaKeyFor(encodedKey);
    }

    public String extractUsername(String token) {
        String encryptedEmail = extractClaim(token, Claims::getSubject);
        try {
            return CryptoUtil.decrypt(encryptedEmail);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt email", e);
        }
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
