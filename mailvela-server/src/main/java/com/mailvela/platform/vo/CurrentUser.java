package com.mailvela.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "当前会话中的用户")
public record CurrentUser(
        @Schema(description = "用户 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED) long id,
        @Schema(description = "用户名", example = "demo", requiredMode = Schema.RequiredMode.REQUIRED) String username
) implements Serializable {}
