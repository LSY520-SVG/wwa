package com.catering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.catering.dto.ProfileUpdateRequest;
import com.catering.entity.User;

public interface UserService extends IService<User> {
    User register(String username, String rawPassword);

    User updateProfile(Long userId, ProfileUpdateRequest request);

    void resetPassword(String username, String newPassword);
}
