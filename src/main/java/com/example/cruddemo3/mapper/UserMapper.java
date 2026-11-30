package com.example.cruddemo3.mapper;

import com.example.cruddemo3.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper：接口设计与 SQL 实现分离，SQL 见 resources/mapper/UserMapper.xml
 */
@Mapper
public interface UserMapper {

    /** 登录用：按用户名查询（含密码） */
    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    int insert(User user);

    /** 用户名是否已存在 */
    int countByUsername(@Param("username") String username);

    /** 手机号是否已存在（排除指定用户自身，用于更新场景） */
    int countByPhoneExcludeId(@Param("phone") String phone, @Param("excludeId") Long excludeId);

    int updatePhone(@Param("id") Long id, @Param("phone") String phone);
}
