package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.dto.ForgotPasswordCheckRequest;
import com.catering.dto.ForgotPasswordRequest;
import com.catering.dto.LoginRequest;
import com.catering.dto.LoginResponse;
import com.catering.entity.User;
import com.catering.security.JwtTokenProvider;
import com.catering.security.UserPrincipal;
import com.catering.service.FileStorageService;
import com.catering.service.UserService;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final FileStorageService fileStorageService;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserService userService,
            JwtTokenProvider tokenProvider,
            FileStorageService fileStorageService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<LoginResponse> register(
            @RequestPart("username") String username,
            @RequestPart("password") String password,
            @RequestPart("avatar") MultipartFile avatar) {
        String avatarUrl = fileStorageService.storeAvatar(avatar);
        User user = userService.register(username, password);
        user.setAvatarUrl(avatarUrl);
        userService.updateById(user);
        UserPrincipal principal = new UserPrincipal(user.getId(), user.getUsername(), "", user.getRole());
        String token = tokenProvider.createToken(principal);
        return ApiResponse.ok(new LoginResponse(
                token,
                user.getId(),
                user.getRole(),
                user.getStoreId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl()));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userService.getById(principal.getUserId());
        String token = tokenProvider.createToken(principal);
        return ApiResponse.ok(new LoginResponse(
                token,
                user.getId(),
                user.getRole(),
                user.getStoreId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatarUrl()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok("\u5df2\u9000\u51fa\u767b\u5f55", null);
    }

    @PostMapping("/forgot-password/check")
    public ApiResponse<Void> checkForgotPassword(@Valid @RequestBody ForgotPasswordCheckRequest request) {
        User user = userService.getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (user == null) {
            return ApiResponse.fail("NOT_FOUND", "\u7528\u6237\u4e0d\u5b58\u5728");
        }
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            return ApiResponse.fail("BAD_REQUEST", "\u8be5\u7528\u6237\u672a\u7ed1\u5b9a\u624b\u673a\u53f7");
        }
        if (!user.getPhone().equals(request.getPhone())) {
            return ApiResponse.fail("BAD_REQUEST", "\u624b\u673a\u53f7\u4e0d\u5339\u914d");
        }
        return ApiResponse.ok("\u6821\u9a8c\u901a\u8fc7", null);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        User user = userService.getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername()));
        if (user == null) {
            return ApiResponse.fail("NOT_FOUND", "\u7528\u6237\u4e0d\u5b58\u5728");
        }
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            return ApiResponse.fail("BAD_REQUEST", "\u8be5\u7528\u6237\u672a\u7ed1\u5b9a\u624b\u673a\u53f7");
        }
        if (!user.getPhone().equals(request.getPhone())) {
            return ApiResponse.fail("BAD_REQUEST", "\u624b\u673a\u53f7\u4e0d\u5339\u914d");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            return ApiResponse.fail("BAD_REQUEST", "\u9a8c\u8bc1\u7801\u4e0d\u80fd\u4e3a\u7a7a");
        }
        userService.resetPassword(request.getUsername(), request.getNewPassword());
        return ApiResponse.ok("\u5bc6\u7801\u5df2\u91cd\u7f6e\uff0c\u8bf7\u4f7f\u7528\u65b0\u5bc6\u7801\u767b\u5f55", null);
    }
}
