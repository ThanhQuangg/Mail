package com.ntq.mailserver.service;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String SECRET_KEY;
    private final long VALIDITY = 24 * 60 * 60 * 1000; // 24 hours

    /**
     * Tạo JWT token với username, role và refId
     */
    public String generateToken(String username, String role, String refId) {
        System.out.println("JwtTokenProvider - Generating token for username: " + username + ", role: " + role + ", refId: " + refId);
        String token = Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .claim("refId", refId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + VALIDITY))
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
        System.out.println("JwtTokenProvider - Token generated successfully");
        return token;
    }

    /**
     * Lấy username từ JWT token
     */
    public String getUsernameFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Lấy role từ JWT token
     */
    public String getRoleFromToken(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * Lấy refId từ JWT token
     */
    public String getRefIdFromToken(String token) {
        return getClaims(token).get("refId", String.class);
    }

    /**
     * Lấy Claims từ JWT token
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Xác thực JWT token
     */
    public boolean validateToken(String token) {
        System.out.println("JwtTokenProvider - Validating JWT token");
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            System.out.println("JwtTokenProvider - JWT token is valid");
            return true;
        } catch (SignatureException e) {
            System.out.println("JwtTokenProvider - Invalid JWT signature: " + e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            System.out.println("JwtTokenProvider - Invalid JWT token: " + e.getMessage());
            return false;
        } catch (ExpiredJwtException e) {
            System.out.println("JwtTokenProvider - JWT token is expired: " + e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            System.out.println("JwtTokenProvider - JWT token is unsupported: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.out.println("JwtTokenProvider - JWT claims string is empty: " + e.getMessage());
            return false;
        }
    }

    // ========== MỚI THÊM: HỖ TRỢ BASE64 TOKEN ==========

    /**
     * Kiểm tra xem token có phải là JWT không
     * JWT luôn có 3 phần ngăn cách bởi dấu "."
     */
    public boolean isJwtToken(String token) {
        return token != null && token.contains(".");
    }

    /**
     * Xác thực Base64 token (từ Web A)
     * Chỉ cần decode và validate UUID format
     */
    public boolean validateBase64Token(String token) {
        System.out.println("JwtTokenProvider - Validating Base64 token");
        try {
            String refId = decodeBase64Token(token);
            boolean isValid = isValidUUID(refId);
            if (isValid) {
                System.out.println("JwtTokenProvider - Base64 token is valid, refId: " + refId);
            } else {
                System.out.println("JwtTokenProvider - Invalid UUID format: " + refId);
            }
            return isValid;
        } catch (Exception e) {
            System.out.println("JwtTokenProvider - Invalid Base64 token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Decode Base64 token để lấy refId
     */
    public String decodeBase64Token(String token) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(token);
            return new String(decodedBytes);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid Base64 format: " + e.getMessage());
        }
    }

    /**
     * Validate UUID format: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
     */
    private boolean isValidUUID(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        String uuidRegex = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";
        return str.toLowerCase().matches(uuidRegex);
    }
}