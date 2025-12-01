package utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtil {
    
    private static final String SECRET_KEY = "THAAI_MAAMAN@#4567890_SMARTMOI_WEBAPP_SECRETKEY";
    private static final long EXPIRATION_TIME = 86400000; // 24 hours in milliseconds
    private static final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    
    public static String generateToken(Long userId, String email, int role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .claim("email", email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    
    public static Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    public static Long getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("userId", Long.class);
    }
    
    public static String getEmailFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.getSubject();
    }
    
    public static Integer getRoleFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("role", Integer.class);
    }
}