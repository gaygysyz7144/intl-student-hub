package com.example.intlhub.service;

import com.example.intlhub.dto.UserResponse;
import com.example.intlhub.entity.User;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

// AI-assisted: admin actions on users. Only the senior flag can be changed here. Becoming an admin is not possible
// through the API on purpose: the ADMIN role is set directly in the database, so a stolen token cannot create admins.
@Service
public class UserAdminService {

    private final UserMapper userMapper;

    public UserAdminService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public UserResponse setSenior(Long userId, boolean isSenior, String role) {
        if (!"ADMIN".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin only");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
        userMapper.updateSenior(userId, isSenior);
        return UserResponse.from(userMapper.findById(userId));
    }
}
