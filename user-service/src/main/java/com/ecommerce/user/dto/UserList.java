package com.ecommerce.user.dto;

public record UserList(
        Long id,
        String email,
        String firstName,
        String lastName,
        String status,
        String phone) {
}
