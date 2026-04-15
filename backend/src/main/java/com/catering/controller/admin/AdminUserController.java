package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.PageResponse;
import com.catering.dto.StatusUpdateRequest;
import com.catering.dto.StoreAdminCreateRequest;
import com.catering.dto.UserSummaryResponse;
import com.catering.entity.Store;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.StoreService;
import com.catering.service.UserService;
import com.catering.util.PasswordValidator;
import com.catering.util.SecurityUtil;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserService userService;
    private final StoreService storeService;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserService userService, StoreService storeService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.storeService = storeService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserSummaryResponse>> list(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        ensureAdmin();
        Page<User> result = userService.page(new Page<>(page, size));
        List<UserSummaryResponse> records = result.getRecords().stream()
                .map(user -> new UserSummaryResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getRole(),
                        user.getStoreId(),
                        user.getNickname(),
                        user.getPhone(),
                        user.getEmail(),
                        user.getStatus(),
                        user.getCreatedAt()))
                .collect(Collectors.toList());
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), records));
    }

    @PostMapping("/store-admin")
    public ApiResponse<UserSummaryResponse> createStoreAdmin(@Valid @RequestBody StoreAdminCreateRequest request) {
        ensureAdmin();
        if (userService.getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, request.getUsername())) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }
        Store store = storeService.getById(request.getStoreId());
        if (store == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "门店不存在");
        }
        PasswordValidator.validate(request.getPassword());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("STORE_ADMIN");
        user.setStoreId(request.getStoreId());
        user.setNickname(request.getUsername());
        user.setStatus("ACTIVE");
        userService.save(user);

        UserSummaryResponse response = new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStoreId(),
                user.getNickname(),
                user.getPhone(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt());
        return ApiResponse.ok(response);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<UserSummaryResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        ensureAdmin();
        User user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus(request.getStatus());
        userService.updateById(user);
        UserSummaryResponse response = new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStoreId(),
                user.getNickname(),
                user.getPhone(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt());
        return ApiResponse.ok(response);
    }

    private void ensureAdmin() {
        User currentUser = getCurrentUser();
        if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限访问用户管理");
        }
    }

    private User getCurrentUser() {
        UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录或登录已失效");
        }
        User user = userService.getById(principal.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }
        return user;
    }
}
