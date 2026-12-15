package com.mailvela.platform.mapper;

import com.mailvela.platform.entity.UserAccount;
import com.mailvela.platform.mapper.projection.AccountAccess;
import org.apache.ibatis.annotations.Mapper;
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
}
