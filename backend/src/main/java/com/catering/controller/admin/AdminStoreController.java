package com.catering.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catering.common.ApiResponse;
import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import com.catering.dto.PageResponse;
import com.catering.dto.StoreRequest;
import com.catering.entity.Store;
import com.catering.entity.User;
import com.catering.security.UserPrincipal;
import com.catering.service.StoreService;
import com.catering.service.UserService;
import com.catering.util.SecurityUtil;
import java.util.List;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stores")
public class AdminStoreController {
    private final StoreService storeService;
    private final UserService userService;

    public AdminStoreController(StoreService storeService, UserService userService) {
        this.storeService = storeService;
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<Store>> list(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        User currentUser = getCurrentUser();
        if (!isAdmin(currentUser)) {
            Long storeId = currentUser.getStoreId();
            if (storeId == null) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "无门店访问权限");
            }
            Store store = storeService.getById(storeId);
            List<Store> records = store == null ? List.of() : List.of(store);
            return ApiResponse.ok(new PageResponse<>(records.size(), records));
        }
        Page<Store> result = storeService.page(new Page<>(page, size));
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getRecords()));
    }

    @PostMapping
    public ApiResponse<Store> create(@Valid @RequestBody StoreRequest request) {
        ensureAdmin();
        Store store = new Store();
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setPhone(request.getPhone());
        store.setOpenHours(request.getOpenHours());
        store.setStatus(request.getStatus() == null ? "ACTIVE" : request.getStatus());
        storeService.save(store);
        return ApiResponse.ok(store);
    }

    @PutMapping("/{id}")
    public ApiResponse<Store> update(@PathVariable Long id, @Valid @RequestBody StoreRequest request) {
        ensureAdmin();
        Store store = storeService.getById(id);
        if (store == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "门店不存在");
        }
        store.setName(request.getName());
        store.setAddress(request.getAddress());
        store.setPhone(request.getPhone());
        store.setOpenHours(request.getOpenHours());
        if (request.getStatus() != null) {
            store.setStatus(request.getStatus());
        }
        storeService.updateById(store);
        return ApiResponse.ok(store);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ensureAdmin();
        storeService.removeById(id);
        return ApiResponse.ok("删除成功", null);
    }

    private void ensureAdmin() {
        User currentUser = getCurrentUser();
        if (!isAdmin(currentUser)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作门店");
        }
    }

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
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
