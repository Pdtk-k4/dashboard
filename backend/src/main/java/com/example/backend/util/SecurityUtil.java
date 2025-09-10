package com.example.backend.util;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.config.CustomUserDetails;

public class SecurityUtil {
    public static UserDetails getUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal() instanceof String) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Người dùng chưa đăng nhập");
        }
        return (UserDetails) authentication.getPrincipal();
    }

    public static Long getUsersIdFromPrincipal(UserDetails userDetails) {
        if (userDetails instanceof CustomUserDetails) {
            return ((CustomUserDetails) userDetails).getUsersId();
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lấy usersId từ UserDetails");
    }

    public static String getEmailFromPrincipal(UserDetails userDetails) {
        if (userDetails instanceof CustomUserDetails) {
            return ((CustomUserDetails) userDetails).getEmail();
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lấy email từ UserDetails");
    }
}
