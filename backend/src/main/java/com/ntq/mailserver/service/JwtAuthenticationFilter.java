package com.ntq.mailserver.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // ⭐ THÊM METHOD NÀY
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/auth/") ||
                path.startsWith("/swagger-ui/") ||
                path.startsWith("/v3/api-docs/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            String token = resolveToken(request);

            if (token != null) {
                System.out.println("🔍 Token extracted: YES");

                // ⭐ PHÁT HIỆN LOẠI TOKEN
                if (jwtTokenProvider.isJwtToken(token)) {
                    // ===== XỬ LÝ JWT TOKEN (WEB B) =====
                    handleJwtToken(token);
                } else {
                    // ===== XỬ LÝ BASE64 TOKEN (WEB A) =====
                    handleBase64Token(token);
                }
            } else {
                System.out.println("ℹ️ No token found - endpoint may be public");
            }

        } catch (Exception ex) {
            System.err.println("🚨 Error in JWT filter: " + ex.getMessage());
            ex.printStackTrace();
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Xử lý JWT token (từ Web B)
     */
    private void handleJwtToken(String token) {
        System.out.println("🔑 Detected JWT token");

        if (jwtTokenProvider.validateToken(token)) {
            System.out.println("✅ JWT token is valid");

            String username = jwtTokenProvider.getUsernameFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);
            String refId = jwtTokenProvider.getRefIdFromToken(token);

            System.out.println("📧 Username: " + username);
            System.out.println("👤 RefId: " + refId);
            System.out.println("🔑 Role: " + role);

            // ⭐ refId là principal
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            refId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );
            authentication.setDetails(username);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("✅ JWT Authentication set in SecurityContext");
        } else {
            System.out.println("⚠️ JWT token is invalid");
        }
    }

    /**
     * Xử lý Base64 token (từ Web A)
     */
    private void handleBase64Token(String token) {
        System.out.println("🔑 Detected Base64 token");

        if (jwtTokenProvider.validateBase64Token(token)) {
            System.out.println("✅ Base64 token is valid");

            String refId = jwtTokenProvider.decodeBase64Token(token);
            System.out.println("👤 RefId: " + refId);

            // ⭐ refId là principal, không có role cụ thể nên dùng ROLE_USER
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            refId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_USER"))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("✅ Base64 Authentication set in SecurityContext");
        } else {
            System.out.println("⚠️ Base64 token is invalid");
        }
    }

    /**
     * Lấy token từ cookie hoặc header
     */
    private String resolveToken(HttpServletRequest request) {
        // 1️⃣ ƯU TIÊN LẤY TỪ COOKIE
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("access_token".equals(cookie.getName())) {
                    System.out.println("✅ Found access_token in cookie");
                    return cookie.getValue();
                }
            }
        }

        // 2️⃣ FALLBACK: LẤY TỪ HEADER Authorization
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            System.out.println("✅ Found token in Authorization header");
            return bearerToken.substring(7);
        }

        return null;
    }

}