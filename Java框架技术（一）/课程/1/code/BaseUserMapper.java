package com.mapper;

import com.entity.User;
import java.util.List;

/**
 * 公共用户 Mapper 接口（所有章节共用）
 *
 * 提取原因：
 * 1. chapter01/02/03 都有相同的 User 实体类
 * 2. 避免代码重复，便于维护
 * 3. 统一基础方法定义
 *
 * 命名说明：
 * - 代码中使用 addUser/updateUser/deleteUser/findById/findAll（原有命名）
 * - HTML 教学中使用 insert/update/delete/selectById/selectAll（标准 MyBatis 命名）
 * - 本接口同时提供两种命名方式，保持向后兼容
 *
 * @version 2.0
 */
public interface BaseUserMapper {

    // ==================== 原有方法（保持兼容）====================

    /**
     * 根据ID查询用户
     */
    User findById(Integer id);

    /**
     * 添加用户
     */
    int addUser(User user);

    /**
     * 更新用户
     */
    int updateUser(User user);

    /**
     * 删除用户
     */
    int deleteUser(Integer id);

    // ==================== 别名方法（与 HTML 教学一致）====================

    /**
     * 根据ID查询用户（别名：selectById）
     */
    User selectById(Integer id);

    /**
     * 添加用户（别名：insert）
     */
    int insert(User user);

    /**
     * 更新用户（别名：update）
     */
    int update(User user);

    /**
     * 删除用户（别名：deleteById）
     */
    int deleteById(Integer id);

    /**
     * 查询所有用户（别名：selectAll）
     */
    List<User> selectAll();
}
