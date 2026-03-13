package com.project.hsh.mapper;

import com.project.hsh.dto.res.UserAuthDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    int existsUsername(@Param("username") String username);
    int existsNickname(@Param("nickname") String nickname);
    int existsEmail(@Param("email") String email);
    int insertUser(@Param("username") String username , @Param("email") String email ,
                   @Param("passwordHash") String passwordHash , @Param("nickname") String nickname);
    UserAuthDto findUserByUsername(@Param("username") String username);
}
