package com.catering.util;

import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;

public final class PasswordValidator {
    private PasswordValidator() {
    }

    public static void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "密码长度至少为8位");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "密码必须包含字母和数字");
        }
    }
}

