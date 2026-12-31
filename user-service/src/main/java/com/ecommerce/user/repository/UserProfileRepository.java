package com.ecommerce.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.user.model.UserProfile;

import java.util.List;


public interface UserProfileRepository extends JpaRepository<UserProfile, Long>,JpaSpecificationExecutor<UserProfile> {
    
    List<UserProfile> findByUserId(Long userId);

    @Query("""
        SELECT p FROM UserProfile p 
        WHERE (:id IS NULL OR p.id = :id)
        AND (:isSelected IS NULL OR p.isSelected = :isSelected)
    """)
    List<UserProfile> findWithFilters(
        @Param("id") Long id,
        @Param("isSelected") Boolean isSelected
    );

    @Modifying
    @Query("UPDATE UserProfile p SET p.isSelected = false WHERE p.user.id = :userId")
    void deselectAllProfiles(@Param("userId") Long userId);

    @Modifying
    @Query("""
            UPDATE UserProfile SET isSelected = true WHERE id = :profileId AND user.id = :userId
            """)
    int selectProfile(@Param("profileId") Long id, @Param("userId") Long userId);
}
