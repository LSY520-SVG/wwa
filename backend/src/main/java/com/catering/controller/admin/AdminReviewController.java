package com.catering.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.PageResponse;
import com.catering.dto.StatusUpdateRequest;
import com.catering.entity.Review;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.ReviewService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {
    private final ReviewService reviewService;
    private final UserService userService;

    public AdminReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Review>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        User currentUser = getCurrentUser();
        Long resolvedStoreId = resolveStoreId(storeId, currentUser);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        if (resolvedStoreId != null) {
            wrapper.eq(Review::getStoreId, resolvedStoreId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(Review::getStatus, status);
        }
        wrapper.orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewService.page(new Page<>(page, size), wrapper);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Review> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        User currentUser = getCurrentUser();
        Review review = reviewService.getById(id);
        if (review == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        ensureSameStore(review, currentUser);
        review.setStatus(request.getStatus());
        reviewService.updateById(review);
        return ApiResponse.ok(review);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        Review review = reviewService.getById(id);
        if (review != null) {
            ensureSameStore(review, currentUser);
        }
        reviewService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }

    private void ensureSameStore(Review review, User currentUser) {
        if (review == null) {
            return;
        }
        if (!isAdmin(currentUser) && !safeEquals(review.getStoreId(), currentUser.getStoreId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作该门店评价");
        }
    }

    private Long resolveStoreId(Long storeId, User currentUser) {
        if (isAdmin(currentUser)) {
            return storeId;
        }
        return currentUser == null ? null : currentUser.getStoreId();
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private boolean safeEquals(Long a, Long b) {
        return a != null && b != null && a.equals(b);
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
