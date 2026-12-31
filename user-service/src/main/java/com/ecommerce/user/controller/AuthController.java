package com.ecommerce.user.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.user.dto.LoginRequest;
import com.ecommerce.user.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(
                loginRequest.getEmail(),
                loginRequest.getPassword(),
                loginRequest.getUserType()));
    }

    @GetMapping("/logout")
    public Map<String, Object> logoutUser(HttpServletRequest request) {
        String msg = authService.logout(request);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", msg);
        return response;
    }

    @PostMapping("/refresh")
    public Map<String, Object> refreshToken(@RequestBody Map<String, String> refreshToken) {
        return authService.refreshToken(refreshToken.get("refreshToken"));
    }
}
