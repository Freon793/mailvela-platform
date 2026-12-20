package com.mailvela.platform.enums;

import org.springframework.http.HttpStatus;

/**
 * 业务错误对应的 HTTP 状态码和可直接返回给用户的提示。
 */
public enum ErrorCode {

    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "用户名已被使用"),

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "邮箱已被注册"),

    /** 并发写入触发唯一约束且无法确定冲突字段时使用。 */
    ACCOUNT_ALREADY_EXISTS(HttpStatus.CONFLICT, "账号已存在");

    private final HttpStatus status;

    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
