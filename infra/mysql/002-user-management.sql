ALTER TABLE app_user
  ADD COLUMN email VARCHAR(200) NULL
    COMMENT '邮箱；迁移阶段允许 NULL，新增员工由接口强制要求',
  ADD COLUMN display_name VARCHAR(100) NULL
    COMMENT '显示名；新增未填时应用层使用 username，旧账号由下方语句回填',
  ADD COLUMN role VARCHAR(16) NOT NULL DEFAULT 'user'
    COMMENT '角色：user/admin',
  ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE
    COMMENT '是否启用',
  ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE
    COMMENT '是否必须修改密码；管理员新建账号由 Service 显式置 TRUE',
  ADD COLUMN last_login_at DATETIME(3) NULL
    COMMENT '最后登录时间；从未登录为 NULL';

-- 旧账号的 display_name 从 username 回填
UPDATE app_user
SET display_name = username
WHERE display_name IS NULL OR display_name = '';

-- created_at：先加可空列，回填迁移时间，再改为 NOT NULL + 默认当前时间
ALTER TABLE app_user
    ADD COLUMN created_at DATETIME(3) NULL
    COMMENT '创建时间；旧行回填为迁移时间';

UPDATE app_user
SET created_at = CURRENT_TIMESTAMP(3)
WHERE created_at IS NULL;

ALTER TABLE app_user
    MODIFY COLUMN created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
    COMMENT '创建时间；旧行回填为迁移时间';

-- email 唯一索引；MySQL 唯一索引允许多个 NULL
ALTER TABLE app_user
    ADD UNIQUE KEY uk_app_user_email (email);