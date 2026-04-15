package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.AppendReviewRequest;
import com.catering.dto.ReviewRequest;
import com.catering.dto.ReviewResponse;
import com.catering.entity.Order;
import com.catering.entity.OrderItem;
import com.catering.entity.Review;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.FileStorageService;
import com.catering.service.OrderItemService;
import com.catering.service.OrderService;
import com.catering.service.ReviewService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private static final BigDecimal HALF_STAR = new BigDecimal("0.5");

    private final ReviewService reviewService;
    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public ReviewController(
            ReviewService reviewService,
            OrderService orderService,
            OrderItemService orderItemService,
            UserService userService,
            FileStorageService fileStorageService) {
        this.reviewService = reviewService;
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public ApiResponse<ReviewResponse> create(@Valid @RequestBody ReviewRequest request) {
        User user = getCurrentUser();
        validateRating(request.getRating());
        String itemType = request.getItemType().toUpperCase();
        Order order = validateOrder(user.getId(), request.getOrderId());
        validateOrderItem(order.getId(), request.getItemId(), itemType);

        Review existing = reviewService.getOne(
                Wrappers.<Review>lambdaQuery()
                        .eq(Review::getUserId, user.getId())
                        .eq(Review::getOrderId, request.getOrderId())
                        .eq(Review::getItemType, itemType)
                        .eq(Review::getItemId, request.getItemId())
                        .last("LIMIT 1"));
        if (existing != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "该商品已评价，请使用跟评");
        }

        Review review = new Review();
        review.setUserId(user.getId());
        review.setOrderId(request.getOrderId());
        review.setStoreId(order.getStoreId());
        review.setItemType(itemType);
        review.setItemId(request.getItemId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setImageUrls(request.getImageUrls());
        review.setStatus("VISIBLE");
        reviewService.save(review);
        return ApiResponse.ok(toResponse(review, user));
    }

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        getCurrentUser();
        String url = fileStorageService.storeReviewImage(file);
        return ApiResponse.ok(Collections.singletonMap("url", url));
    }

    @PostMapping("/{id}/append")
    public ApiResponse<ReviewResponse> append(@PathVariable Long id, @RequestBody AppendReviewRequest request) {
        User user = getCurrentUser();
        Review review = reviewService.getById(id);
        if (review == null || !review.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        review.setReplyContent(request.getContent());
        review.setReplyImageUrls(request.getImageUrls());
        review.setReplyAt(LocalDateTime.now());
        reviewService.updateById(review);
        return ApiResponse.ok(toResponse(review, user));
    }

    @GetMapping
    public ApiResponse<List<ReviewResponse>> list(
            @RequestParam(required = false) Long itemId,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false, defaultValue = "DISH") String itemType) {
        List<Review> reviews = reviewService.list(
                Wrappers.<Review>lambdaQuery()
                        .eq(itemId != null, Review::getItemId, itemId)
                        .eq(storeId != null, Review::getStoreId, storeId)
                        .eq(Review::getItemType, itemType.toUpperCase())
                        .eq(Review::getStatus, "VISIBLE")
                        .orderByDesc(Review::getCreatedAt));
        return ApiResponse.ok(toResponses(reviews));
    }

    @GetMapping("/my")
    public ApiResponse<List<ReviewResponse>> myReviews() {
        User user = getCurrentUser();
        List<Review> reviews = reviewService.list(
                Wrappers.<Review>lambdaQuery()
                        .eq(Review::getUserId, user.getId())
                        .orderByDesc(Review::getCreatedAt));
        return ApiResponse.ok(toResponses(reviews));
    }

    private void validateRating(BigDecimal rating) {
        if (rating == null || rating.compareTo(new BigDecimal("0.5")) < 0 || rating.compareTo(new BigDecimal("5.0")) > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评分必须在 0.5 到 5.0 之间");
        }
        if (rating.remainder(HALF_STAR).compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "评分仅支持半星");
        }
    }

    private Order validateOrder(Long userId, Long orderId) {
        Order order = orderService.getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "订单完成后才能评价");
        }
        return order;
    }

    private OrderItem validateOrderItem(Long orderId, Long itemId, String itemType) {
        OrderItem orderItem = orderItemService.getOne(
                Wrappers.<OrderItem>lambdaQuery()
                        .eq(OrderItem::getOrderId, orderId)
                        .eq(OrderItem::getItemId, itemId)
                        .eq(OrderItem::getItemType, itemType)
                        .last("LIMIT 1"));
        if (orderItem == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单中不存在该商品");
        }
        return orderItem;
    }

    private List<ReviewResponse> toResponses(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> userIds = reviews.stream().map(Review::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        return reviews.stream()
                .map(review -> toResponse(review, userMap.get(review.getUserId())))
                .collect(Collectors.toList());
    }

    private ReviewResponse toResponse(Review review, User user) {
        String username = user == null ? "" : user.getUsername();
        String nickname = user == null ? "" : user.getNickname();
        if (nickname == null || nickname.isBlank()) {
            nickname = username;
        }
        return new ReviewResponse(
                review.getId(),
                review.getUserId(),
                username,
                nickname,
                user == null ? "" : user.getAvatarUrl(),
                review.getOrderId(),
                review.getItemType(),
                review.getItemId(),
                review.getRating(),
                review.getContent(),
                splitImages(review.getImageUrls()),
                review.getReplyContent(),
                splitImages(review.getReplyImageUrls()),
                review.getCreatedAt(),
                review.getReplyAt(),
                review.getStatus());
    }

    private List<String> splitImages(String imageUrls) {
        if (imageUrls == null || imageUrls.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(imageUrls.split(","))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .collect(Collectors.toList());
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
