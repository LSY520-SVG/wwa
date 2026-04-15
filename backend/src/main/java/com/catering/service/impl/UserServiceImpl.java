package com.catering.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.ProfileUpdateRequest;
import com.catering.entity.User;
import com.catering.mapper.UserMapper;
import com.catering.service.UserService;
import com.catering.util.PasswordValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(String username, String rawPassword) {
        if (baseMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username)) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }
        PasswordValidator.validate(rawPassword);
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole("CUSTOMER");
        user.setStoreId(1001L);
        user.setStatus("ACTIVE");
        user.setNickname(username);
        baseMapper.insert(user);
        return user;
    }

    @Override
    public User updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (request.getUsername() != null && !request.getUsername().isBlank()
                && !request.getUsername().equals(user.getUsername())) {
            if (baseMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername())) != null) {
                throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
            }
            user.setUsername(request.getUsername());
        }
        user.setNickname(user.getUsername());
        user.setAvatarUrl(request.getAvatarUrl());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setDefaultAddress(request.getDefaultAddress());
        baseMapper.updateById(user);
        return user;
    }

    @Override
    public void resetPassword(String username, String newPassword) {
        User user = baseMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        PasswordValidator.validate(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        baseMapper.updateById(user);
    }
}
