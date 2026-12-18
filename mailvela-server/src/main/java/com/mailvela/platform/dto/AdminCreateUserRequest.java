package com.mailvela.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "管理员新增员工请求")
public class AdminCreateUserRequest {

    @Schema(description = "员工登录用户名", example = "member01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度应为3至50位")
    @Pattern(
            regexp = "^[a-zA-Z0-9_]+$",
            message = "用户名只能包含字母、数字和下划线"
    )
    private String username;

    @Schema(description = "员工邮箱", format = "email", example = "member01@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(min = 5, max = 200, message = "邮箱长度应为5至200位")
    private String email;

    @Schema(description = "员工显示名称", example = "张三", types = {"string", "null"})
    @JsonProperty("display_name")
    @Size(max = 100, message = "显示名称不能超过100个字符")
    private String displayName;

    // 省略角色时使用普通员工权限，显式传入 null 或空白值时由校验器拒绝。
    @Schema(
            description = "员工角色",
            allowableValues = {"admin", "user"},
            requiredMode = Schema.RequiredMode.NOT_REQUIRED,
            defaultValue = "user"
    )
    @NotBlank(message = "角色不能为空")
    @Pattern(
            regexp = "^(admin|user)$",
            message = "角色只能为admin或user"
    )
    private String role = "user";

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
