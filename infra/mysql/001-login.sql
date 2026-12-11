-- 本地联调专用。手动执行前请选择 mailvela 库。
CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 仅在用户名不存在时插入，重复执行保留已有密码。
INSERT INTO app_user (username, password_hash)
SELECT 'demo', '$2b$12$PxknqKHHeeCSf7glYPWOEuobTGwTdZ8BH/u32P2wUWPD6t6UKf6kO'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE username = 'demo');
