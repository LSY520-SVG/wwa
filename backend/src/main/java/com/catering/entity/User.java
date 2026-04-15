package com.catering.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends BaseEntity {
    private String username;
    private String passwordHash;
    private String role;
    private Long storeId;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String email;
    private String defaultAddress;
    private String status;
}
