package com.project.hsh.Jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    private SecretKey key;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-expire-millis}")
    private long accessExpireMillis;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // access token 생성.
    public String generateAccessToken(String userId , Map<String , Object> extraClaims) {
        long now = System.currentTimeMillis();
        long expireTime = now + accessExpireMillis;

        JwtBuilder builder = Jwts.builder()
                .subject(userId)
                .issuedAt(new Date(now))
                .expiration(new Date(expireTime))
                .claim("type" , "ACCESS");

        if (extraClaims != null) {
            extraClaims.forEach(builder::claim);
        }

        return builder
                .signWith(key)
                .compact();
    }

    // 토큰 검증 + payload 꺼내기.
    public Claims getClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isBearer(String header) {
        return header != null && header.startsWith("Bearer ");
    }

    public String removeBearer(String header) {
        return header.substring("Bearer ".length());
    }
}
