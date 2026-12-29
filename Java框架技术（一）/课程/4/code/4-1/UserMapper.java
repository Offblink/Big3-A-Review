package com.chapter02;

import com.entity.User;
import com.mapper.BaseUserMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper 接口（第2节：Mybatis的日志的使用）
 *
 * 本节演示：
 * 1. Mybatis 日志配置（Log4j、Logback）
 * 2. 日志输出级别
 * 3. 日志与 CRUD 结合
 *
 * @version 1.0
 */
public interface UserMapper extends BaseUserMapper {

    // 继承基础 CRUD 方法：findById, addUser, updateUser, deleteUser

    /**
     * 查询所有用户（演示日志输出）
     */
    @Select("SELECT * FROM user")
    List<User> findAll();

    /**
     * 根据用户名和密码查询（演示日志参数输出）
     */
    @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
    User login(String username, String password);
}