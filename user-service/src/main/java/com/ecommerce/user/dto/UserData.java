package com.ecommerce.user.dto;

import java.util.List;

public record UserData(
        Long id,
        String email,
        String firstName,
        String lastName,
        String status,
        String phone,
        String userType,
        String userLogin,
        List<UserProfileData> profiles) {

}
