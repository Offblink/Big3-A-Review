package com.chapter01;

import com.entity.User;
import com.mapper.BaseUserMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper 接口（第1节：Mybatis的组件）
 *
 * 本节演示：
 * 1. Mybatis 核心组件
 * 2. 基础 CRUD 操作
 * 3. 日志配置
 *  创建一个用户Mapper接口 替换mapper.xml的定义
 * @version 1.0
 */
public interface UserMapper extends BaseUserMapper {

    // 继承基础 CRUD 方法：findById, addUser, updateUser, deleteUser

    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM user")
    List<User> findAll();// 在当前的接口中进行操作方法的声明

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Integer id);

    /**
     * 根据用户名模糊查询
     * 注意：${value} 有 SQL 注入风险，仅演示用
     */
    @Select("SELECT * FROM user WHERE username LIKE '%${value}%'")
    List<User> findByUsernameLike(String username);

    @Insert("INSERT INTO user (username, password) VALUES (#{username}, #{password})")
    int insert(User user);
}