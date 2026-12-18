package com.mailvela.platform.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "新增员工成功响应")
public record CreateUserResponse(
        @Schema(description = "员工 ID", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @Schema(description = "登录用户名", example = "member01", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,

        @Schema(description = "员工角色", example = "user", requiredMode = Schema.RequiredMode.REQUIRED)
        String role,

        @Schema(description = "显示名称", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonProperty("display_name")
        String displayName,

        @Schema(description = "邮箱", example = "member01@example.com", types = {"string", "null"})
        String email,

        @Schema(description = "是否启用", example = "true", defaultValue = "true")
        @JsonProperty("is_active")
        boolean active,

        @Schema(description = "创建时间", example = "2026-12-15T10:15:30Z", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonProperty("created_at")
        Instant createdAt,

        @Schema(description = "最后登录时间，从未登录时为 null", types = {"string", "null"}, format = "date-time")
        @JsonProperty("last_login_at")
        Instant lastLoginAt,

        @Schema(description = "仅在创建成功时展示一次的临时密码", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonProperty("temp_password")
        String tempPassword
) {
    // 限制对象日志中的字段，避免 record 自动生成的 toString() 输出临时密码。
    @Override
    public String toString() {
        return "CreateUserResponse[id=" + id + ", role=" + role + ", active=" + active + "]";
    }
}
