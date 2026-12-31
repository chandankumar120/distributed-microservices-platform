package com.ecommerce.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.user.model.UserLoginStorage;

public interface UserLoginStorageRepository extends JpaRepository<UserLoginStorage, String> {

    Optional<UserLoginStorage> findBySessionId(String sessionId);

    Optional<UserLoginStorage> findByRefreshToken(String refreshToken);
    
    List<UserLoginStorage> findByUserId(Long userId);
}
