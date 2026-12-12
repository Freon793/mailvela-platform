package com.mailvela.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户名密码登录请求")
public record LoginRequest(
        @Schema(description = "用户名，去除首尾空格后查询", example = "demo", minLength = 1, maxLength = 64,
                requiredMode = Schema.RequiredMode.REQUIRED) String username,
        @Schema(description = "密码，UTF-8 编码后最多 72 字节", format = "password", minLength = 1,
                accessMode = Schema.AccessMode.WRITE_ONLY, requiredMode = Schema.RequiredMode.REQUIRED) String password
) {}
