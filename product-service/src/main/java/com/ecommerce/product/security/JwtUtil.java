/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.jsonwebtoken.Claims
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.security.Keys
 *  org.springframework.stereotype.Component
 */
package com.ecommerce.product.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    private final String SECRET_KEY = "your-very-secure-and-long-secret-key-for-jwt-signing-must-be-at-least-256-bits";
    private final Key key = Keys.hmacShaKeyFor((byte[])"your-very-secure-and-long-secret-key-for-jwt-signing-must-be-at-least-256-bits".getBytes());

    public String extractUserId(String token) {
        return ((Claims)Jwts.parserBuilder().setSigningKey(this.key).build().parseClaimsJws(token).getBody()).getSubject();
    }

    public String extractEmail(String token) {
        return (String)((Claims)Jwts.parserBuilder().setSigningKey(this.key).build().parseClaimsJws(token).getBody()).get("email", String.class);
    }

    public String extractUserType(String token) {
        return (String)((Claims)Jwts.parserBuilder().setSigningKey(this.key).build().parseClaimsJws(token).getBody()).get("userType", String.class);
    }

    public String extractSessionId(String token) {
        return (String)((Claims)Jwts.parserBuilder().setSigningKey(this.key).build().parseClaimsJws(token).getBody()).get("sessionId", String.class);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(this.key).build().parseClaimsJws(token);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }
}

