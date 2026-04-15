package com.catering.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.FavoriteRequest;
import com.catering.entity.Favorite;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.FavoriteService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;
    private final UserService userService;

    public FavoriteController(FavoriteService favoriteService, UserService userService) {
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<List<Favorite>> list() {
        User user = getCurrentUser();
        List<Favorite> favorites = favoriteService.list(
                Wrappers.<Favorite>lambdaQuery().eq(Favorite::getUserId, user.getId()));
        return ApiResponse.ok(favorites);
    }

    @PostMapping
    public ApiResponse<Favorite> add(@Valid @RequestBody FavoriteRequest request) {
        User user = getCurrentUser();
        String itemType = request.getItemType().toUpperCase();
        if (!"DISH".equals(itemType) && !"COMBO".equals(itemType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "商品类型不合法");
        }
        Favorite existing = favoriteService.getOne(
                Wrappers.<Favorite>lambdaQuery()
                        .eq(Favorite::getUserId, user.getId())
                        .eq(Favorite::getItemType, itemType)
                        .eq(Favorite::getItemId, request.getItemId()));
        if (existing != null) {
            return ApiResponse.ok(existing);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(user.getId());
        favorite.setItemType(itemType);
        favorite.setItemId(request.getItemId());
        favoriteService.save(favorite);
        return ApiResponse.ok(favorite);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        User user = getCurrentUser();
        Favorite favorite = favoriteService.getById(id);
        if (favorite == null || !favorite.getUserId().equals(user.getId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Favorite not found");
        }
        favoriteService.removeById(id);
        return ApiResponse.ok("删除成功", null);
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

