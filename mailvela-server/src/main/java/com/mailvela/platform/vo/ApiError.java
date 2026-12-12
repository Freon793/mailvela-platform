package com.mailvela.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "认证失败或业务参数无效时返回的错误")
public record ApiError(
        @Schema(description = "用户可读的错误信息", requiredMode = Schema.RequiredMode.REQUIRED) String message
) {}
