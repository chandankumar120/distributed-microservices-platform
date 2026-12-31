package com.ecommerce.user.dto;

/**
 * UserProfileData
 */
public record UserProfileData(
        Long id,
        String profileName,
        String address,
        String city,
        String phoneNumber,
        Boolean isSelected) {

}
