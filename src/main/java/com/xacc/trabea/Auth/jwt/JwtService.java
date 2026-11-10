package com.xacc.trabea.Auth.jwt;

import com.xacc.trabea.User.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    public String generateToken(User user, String activeRole) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", activeRole);
        return generateToken(user, extraClaims);
    }

    private String generateToken(User user, Map<String, Object> extraClaims) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(user.getWorkEmail())
                .issuer("trabea-app")
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtExpiration))
                .claims(extraClaims)
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64URL.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Boolean isValid(String token, String username) {
        return isUsernameValid(username, token) && !isTokenExpired(token);
    }

    private Boolean isUsernameValid(String username, String token) {
        return getClaims(token).getSubject().equals(username);
    }

    private Boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    public Date extractExpiration(String token) {
        return getClaims(token).getExpiration();
    }
}