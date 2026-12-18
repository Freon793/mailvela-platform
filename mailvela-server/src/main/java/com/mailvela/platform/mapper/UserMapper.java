package com.mailvela.platform.mapper;

import com.mailvela.platform.entity.NewUserAccount;
import com.mailvela.platform.entity.UserAccount;
import com.mailvela.platform.mapper.projection.AccountAccess;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("SELECT id, username, password_hash FROM app_user WHERE username = #{username}")
    UserAccount findByUsername(@Param("username") String username);

    /**
     * 查询本次授权所需的账号状态，包括已停用的账号。
     *
     * @param id 当前会话中的用户 ID
     * @return 账号权限信息，账号不存在时返回 {@code null}
     */
    @Select("""
            SELECT role,
                   is_active AS active,
                   must_change_password AS mustChangePassword
            FROM app_user
            WHERE id = #{id}
            """)
    AccountAccess findAccessById(@Param("id") Long id);

    /**
     * 判断用户名是否已被占用。
     *
     * @param username 登录用户名
     * @return 用户名已存在时返回 true
     */
    @Select("""
            SELECT EXISTS(
                SELECT 1
                FROM app_user
                WHERE username = #{username}
            )
            """)
    boolean existsByUsername(@Param("username") String username);

    /**
     * 判断邮箱是否已被占用。
     *
     * @param email 邮箱
     * @return 邮箱已被使用时返回 true
     */
    @Select("""
            SELECT EXISTS(
                SELECT 1
                FROM app_user
                WHERE email = #{email}
            )
            """)
    boolean existsByEmail(@Param("email") String email);

    /**
     * 写入员工账号。并发创建时，由数据库唯一索引保证用户名和邮箱唯一。
     *
     * @param account 待写入的账号，插入成功后可通过 {@code account.getId()} 读取主键
     * @return 受影响的行数
     */
    @Insert("""
            INSERT INTO app_user (
                username, password_hash, email, display_name,
                role, is_active, must_change_password
            ) VALUES (
                #{username}, #{passwordHash}, #{email}, #{displayName},
                #{role}, #{active}, #{mustChangePassword}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(NewUserAccount account);
}
