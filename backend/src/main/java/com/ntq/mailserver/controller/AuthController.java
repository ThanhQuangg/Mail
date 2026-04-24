package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.UsersDTO;
import com.ntq.mailserver.entity.Users;
import com.ntq.mailserver.enums.Role;
import com.ntq.mailserver.repository.UserRepository;
import com.ntq.mailserver.service.JwtTokenProvider;
import com.ntq.mailserver.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
//@CrossOrigin(origins = {"http://localhost:5173", "https://uat.mailix.vn"}, allowCredentials = "true")
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UsersDTO usersDTO) {
        try {
            userService.createUser(usersDTO);
            return ResponseEntity.ok("User registered successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest loginRequest,
            HttpServletRequest request,  // ← Thêm HttpServletRequest
            HttpServletResponse response
    ) {
        String identifier = loginRequest.getIdentifier();
        String password = loginRequest.getPassword();

        logger.info("Attempting login with identifier: {}", identifier);

        Users user = userRepository.findByEmail(identifier)
                .orElseGet(() ->
                        userRepository.findByUsername(identifier)
                                .orElseThrow(() -> new RuntimeException("User not found"))
                );

        if (!passwordEncoder.matches(password, user.getPassword())) {
            logger.warn("Invalid credentials for identifier: {}", identifier);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid credentials"));
        }

        String role = user.getRole().name();
        String token = jwtTokenProvider.generateToken(user.getUsername(), role, user.getRefId());

        // ⭐ Tự động phát hiện môi trường
        String origin = request.getHeader("Origin");
        boolean isLocalhost = origin != null && origin.contains("localhost");

        logger.info("🌐 Request origin: {}", origin);
        logger.info("🔒 Is localhost: {}", isLocalhost);

        // ⭐ SET COOKIE với cấu hình động
        ResponseCookie cookie = ResponseCookie.from("access_token", token)
                .httpOnly(true)
                .secure(!isLocalhost)           // true cho production, false cho localhost
                .sameSite(isLocalhost ? "Lax" : "None")  // None cho cross-site (production)
                .path("/")
                .maxAge(Duration.ofHours(24))   // 24h thay vì 2h
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        logger.info("✅ Cookie 'access_token' created: httpOnly=true, secure={}, sameSite={}",
                !isLocalhost, isLocalhost ? "Lax" : "None");

        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Đăng nhập thành công");
        body.put("user", Map.of(
                "refId", user.getRefId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "role", role
        ));

        return ResponseEntity.ok(body);
    }
}

class LoginRequest {
    private String identifier;
    private String password;

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}