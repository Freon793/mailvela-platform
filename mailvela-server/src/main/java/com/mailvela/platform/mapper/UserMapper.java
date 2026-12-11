package com.mailvela.platform.mapper;

import com.mailvela.platform.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("SELECT id, username, password_hash FROM app_user WHERE username = #{username}")
    UserAccount findByUsername(@Param("username") String username);
}
