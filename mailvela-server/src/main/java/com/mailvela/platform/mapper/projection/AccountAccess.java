package com.mailvela.platform.mapper.projection;

/**
 * 员工管理权限检查所需的账号字段。
 *
 * @param role 数据库中的当前角色
 * @param active 账号是否启用
 * @param mustChangePassword 是否仍需完成强制改密
 */
public record AccountAccess(
        String role,
        boolean active,
        boolean mustChangePassword
) {
}
