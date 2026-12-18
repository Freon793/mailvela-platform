package com.mailvela.platform.entity;

/**
 * 新增员工时写入数据库的账号信息。
 */
public class NewUserAccount {

    /** 插入前为 null，插入成功后由 MyBatis 回填数据库生成的主键。 */
    private Long id;

    private String username;

    /** 调用方在插入前生成的 BCrypt 密码散列。 */
    private String passwordHash;

    private String email;

    private String displayName;

    private String role;

    // 管理员创建的员工默认启用，首次登录需要修改临时密码。
    private boolean active = true;

    private boolean mustChangePassword = true;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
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
