package com.ecommerce.user.service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.user.model.Users;
import com.ecommerce.user.model.UserLoginStorage;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.repository.UserLoginStorageRepository;
import com.ecommerce.user.security.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserLoginStorageRepository loginStorageRepo;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CommonUserService commonUserService;
    private final Long ttl;

    public AuthService(UserRepository userRepository,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager,
            UserLoginStorageRepository loginStorageRepo,
            @Value("${security.expiration-time}") Long ttl,
            CommonUserService commonUserService) {
        this.userRepository = userRepository;
        this.loginStorageRepo = loginStorageRepo;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.ttl = ttl;
        this.commonUserService = commonUserService;
    }

    public Map<String, Object> login(String email, String password, String userType) {

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));

        if (userType != null && !userType.isBlank() && !userType.equalsIgnoreCase(user.getUserType())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        Map<String, Object> loggedUserData = commonUserService.login(user);

        return loggedUserData;
    }

    public String logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String sessionId = jwtUtil.extractSessionId(token);

            loginStorageRepo.findBySessionId(sessionId).ifPresent(session -> {
                loginStorageRepo.delete(session);
                ;
            });
        }
        return "Logout successfully";
    }

    public Map<String, Object> refreshToken(String refreshToken) {
        UserLoginStorage userLoginStorage = loginStorageRepo.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        Long expirationTime = Long.valueOf(userLoginStorage.getExpiration());
        Long currentTime = Instant.now()
                .toEpochMilli();

        if (currentTime > expirationTime) {
            throw new RuntimeException("Refresh token is expired.");
        }

        Long userId = userLoginStorage.getUserId();
        String sessionId = userLoginStorage.getSessionId();

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));    

        String token = jwtUtil.generateToken(userId, user.getEmail(), user.getUserType(), sessionId);

        Map<String, Object> loggedUserData = new HashMap<>();
        loggedUserData.put("accessToken", token);
        loggedUserData.put("refreshToken", refreshToken);
        loggedUserData.put("ttl", ttl);

        return loggedUserData;
    }
}
