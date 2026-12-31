package com.ecommerce.user.utility;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class UserUtility {
    public static Long getUserId() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        return Long.valueOf(authentication.getName());
    }
    
    public static Boolean getUserType(String authority) {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_" + authority));
    }
}
