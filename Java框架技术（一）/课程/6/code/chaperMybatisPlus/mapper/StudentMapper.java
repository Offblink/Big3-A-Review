package com.chaperMybatisPlus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chaperMybatisPlus.entity.Student;

/**
 * StudentMapper 接口
 *
 * MyBatis-Plus 的核心：BaseMapper<T>
 *   继承 BaseMapper 后，无需写任何 SQL，自动拥有以下 17 个方法：
 *
 *   —— 插入 ——
 *     insert(T entity)                         插入一条记录
 *
 *   —— 删除 ——
 *     deleteById(Serializable id)               根据 ID 删除
 *     delete(T entity)                         根据 entity 条件删除（非 null 字段作为条件）
 *     deleteBatchIds(Collection<?>)            根据 ID 批量删除
 *     deleteByMap(Map<String, Object>)         根据 map 条件删除
 *
 *   —— 更新 ——
 *     updateById(T entity)                     根据 ID 更新（entity 必须有 id）
 *     update(T entity, Wrapper<T> wrapper)     根据条件构造器更新
 *
 *   —— 查询 ——
 *     selectById(Serializable id)              根据 ID 查询
 *     selectBatchIds(Collection<?>)             根据 ID 批量查询
 *     selectOne(Wrapper<T> wrapper)            查询一条（有多个结果会报错）
 *     selectCount(Wrapper<T> wrapper)          查询总数
 *     selectList(Wrapper<T> wrapper)           查询列表
 *     selectObjs(Wrapper<T> wrapper)           查询列表（只返回第一个字段的值）
 *     selectPage(IPage<T>, Wrapper<T>)         分页查询
 *     selectMapsPage(IPage<T>, Wrapper<T>)     分页查询（返回 Map 列表）
 *     selectMaps(Wrapper<T> wrapper)           查询列表（返回 Map 列表）
 *
 * 如果需要自定义 SQL，有两种方式：
 *   1. 在接口上加 @Select / @Update 等注解（简单 SQL）
 *   2. 在 resources 下写对应的 XML Mapper（复杂 SQL）
 */
public interface StudentMapper extends BaseMapper<Student> {
 //创建一个对应Student表的Mapper接口
}