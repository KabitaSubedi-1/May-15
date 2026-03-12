package com.example.ecommerce.util;

import com.example.ecommerce.exception.UnauthorizedException;
import com.example.ecommerce.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedException("Authenticated user not found");
        }
        return userDetails.getUserId();
    }

    public String getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedException("Authenticated user not found");
        }
        return userDetails.getRole();
    }

    public void validateAdminOrOwner(Long userId) {
        if (!"ADMIN".equals(getCurrentUserRole()) && !getCurrentUserId().equals(userId)) {
            throw new UnauthorizedException("You are not allowed to access this resource");
        }
    }
}
