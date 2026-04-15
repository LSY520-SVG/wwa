package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.AddressRequest;
import com.catering.dto.ChangePasswordRequest;
import com.catering.dto.ChangePhoneRequest;
import com.catering.dto.ProfileUpdateRequest;
import com.catering.dto.UserProfileResponse;
import com.catering.entity.User;
import com.catering.entity.UserAddress;
import com.catering.security.UserPrincipal;
import com.catering.service.FileStorageService;
import com.catering.service.UserAddressService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final UserAddressService userAddressService;
    private final FileStorageService fileStorageService;

    public UserController(
            UserService userService,
            UserAddressService userAddressService,
            FileStorageService fileStorageService) {
        this.userService = userService;
        this.userAddressService = userAddressService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me() {
        User user = getCurrentUser();
        UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStoreId(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getPhone(),
                user.getEmail(),
                user.getDefaultAddress(),
                user.getStatus());
        return ApiResponse.ok(response);
    }

    @PutMapping("/me")
    public ApiResponse<UserProfileResponse> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        User user = getCurrentUser();
        User updated = userService.updateProfile(user.getId(), request);
        UserProfileResponse response = new UserProfileResponse(
                updated.getId(),
                updated.getUsername(),
                updated.getRole(),
                updated.getStoreId(),
                updated.getNickname(),
                updated.getAvatarUrl(),
                updated.getPhone(),
                updated.getEmail(),
                updated.getDefaultAddress(),
                updated.getStatus());
        return ApiResponse.ok(response);
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        User user = getCurrentUser();
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "\u8bf7\u586b\u5199\u624b\u673a\u53f7");
        }
        if (user.getPhone() != null && !user.getPhone().isBlank()
                && !user.getPhone().equals(request.getPhone())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "\u624b\u673a\u53f7\u4e0d\u5339\u914d");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "\u9a8c\u8bc1\u7801\u4e0d\u80fd\u4e3a\u7a7a");
        }
        userService.resetPassword(user.getUsername(), request.getNewPassword());
        return ApiResponse.ok("\u5bc6\u7801\u5df2\u66f4\u65b0", null);
    }

    @PutMapping("/me/phone")
    public ApiResponse<Void> changePhone(@Valid @RequestBody ChangePhoneRequest request) {
        User user = getCurrentUser();
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "\u8bf7\u586b\u5199\u624b\u673a\u53f7");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "\u9a8c\u8bc1\u7801\u4e0d\u80fd\u4e3a\u7a7a");
        }
        user.setPhone(request.getPhone());
        userService.updateById(user);
        return ApiResponse.ok("\u624b\u673a\u53f7\u5df2\u66f4\u65b0", null);
    }

    @GetMapping("/addresses")
    public ApiResponse<List<UserAddress>> listAddresses() {
        User user = getCurrentUser();
        List<UserAddress> addresses = userAddressService.list(
                Wrappers.<UserAddress>lambdaQuery().eq(UserAddress::getUserId, user.getId()));
        return ApiResponse.ok(addresses);
    }

    @PostMapping("/addresses")
    public ApiResponse<UserAddress> addAddress(@Valid @RequestBody AddressRequest request) {
        User user = getCurrentUser();
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            userAddressService.update(
                    Wrappers.<UserAddress>lambdaUpdate()
                            .eq(UserAddress::getUserId, user.getId())
                            .set(UserAddress::getIsDefault, 0));
        }
        UserAddress address = new UserAddress();
        address.setUserId(user.getId());
        address.setAddressLine(request.getAddressLine());
        address.setContactName(request.getContactName());
        address.setContactPhone(request.getContactPhone());
        address.setIsDefault(request.getIsDefault() == null ? 0 : request.getIsDefault());
        userAddressService.save(address);
        return ApiResponse.ok(address);
    }

    @PutMapping("/addresses/{id}")
    public ApiResponse<UserAddress> updateAddress(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        User user = getCurrentUser();
        UserAddress address = userAddressService.getById(id);
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "\u5730\u5740\u4e0d\u5b58\u5728");
        }
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            userAddressService.update(
                    Wrappers.<UserAddress>lambdaUpdate()
                            .eq(UserAddress::getUserId, user.getId())
                            .set(UserAddress::getIsDefault, 0));
        }
        address.setAddressLine(request.getAddressLine());
        address.setContactName(request.getContactName());
        address.setContactPhone(request.getContactPhone());
        address.setIsDefault(request.getIsDefault() == null ? address.getIsDefault() : request.getIsDefault());
        userAddressService.updateById(address);
        return ApiResponse.ok(address);
    }

    @DeleteMapping("/addresses/{id}")
    public ApiResponse<Void> deleteAddress(@PathVariable Long id) {
        User user = getCurrentUser();
        UserAddress address = userAddressService.getById(id);
        if (address == null || !address.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "\u5730\u5740\u4e0d\u5b58\u5728");
        }
        userAddressService.removeById(address.getId());
        return ApiResponse.ok("\u5220\u9664\u6210\u529f", null);
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserProfileResponse> uploadAvatar(@RequestPart("avatar") MultipartFile avatar) {
        User user = getCurrentUser();
        String avatarUrl = fileStorageService.storeAvatar(avatar);
        user.setAvatarUrl(avatarUrl);
        userService.updateById(user);
        UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStoreId(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getPhone(),
                user.getEmail(),
                user.getDefaultAddress(),
                user.getStatus());
        return ApiResponse.ok(response);
    }

    private User getCurrentUser() {
        UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "\u672a\u767b\u5f55\u6216\u767b\u5f55\u5df2\u5931\u6548");
        }
        User user = userService.getById(principal.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "\u7528\u6237\u4e0d\u5b58\u5728");
        }
        return user;
    }
}
