package com.ecommerce.user.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ecommerce.user.dto.UserData;
import com.ecommerce.user.model.UserLoginStorage;
import com.ecommerce.user.model.Users;
import com.ecommerce.user.repository.UserLoginStorageRepository;
import com.ecommerce.user.security.JwtUtil;

@Service
public class CommonUserService {
    private final JwtUtil jwtUtil;
    private final UserLoginStorageRepository loginStorageRepo;
    private final Long ttl;

    public CommonUserService(JwtUtil jwtUtil,
            UserLoginStorageRepository loginStorageRepo,
            @Value("${security.expiration-time}") Long ttl) {
        this.jwtUtil = jwtUtil;
        this.loginStorageRepo = loginStorageRepo;
        this.ttl = ttl;
    }

    public UserData fiterUserData(Users user) {
        return new UserData(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getUserType(),
                user.getUserLogin(),
                user.getStatus(),
                user.getProfiles().stream()
                        .map(profile -> new com.ecommerce.user.dto.UserProfileData(
                                profile.getId(),
                                profile.getProfileName(),
                                profile.getAddress(),
                                profile.getCity(),
                                profile.getPhoneNumber(),
                                profile.getIsSelected()))
                        .toList());
    }

    public String generateRefreshToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);
        String refreshToken = Base64.getUrlEncoder().encodeToString(randomBytes);
        return refreshToken;
    }

    public Map<String, Object> login(Users user) {
        String sessionId = UUID.randomUUID().toString();
        Long userId = user.getId();

        String token = jwtUtil.generateToken(userId, user.getEmail(), user.getUserType(), sessionId);
        String refreshToken = this.generateRefreshToken();

        Long expirationTimestamp = Instant.now()
                .plus(Duration.ofDays(7))
                .toEpochMilli();

        UserLoginStorage userLoginStorage = new UserLoginStorage();
        userLoginStorage.setSessionId(sessionId);
        userLoginStorage.setUserId(userId);
        userLoginStorage.setRefreshToken(refreshToken);
        userLoginStorage.setExpiration(String.valueOf(expirationTimestamp));
        loginStorageRepo.save(userLoginStorage);

        Map<String, Object> loggedUserData = new HashMap<>();
        loggedUserData.put("id", userId);
        loggedUserData.put("userType", user.getUserType());
        loggedUserData.put("accessToken", token);
        loggedUserData.put("refreshToken", refreshToken);
        loggedUserData.put("ttl", ttl);

        return loggedUserData;
    }
}
