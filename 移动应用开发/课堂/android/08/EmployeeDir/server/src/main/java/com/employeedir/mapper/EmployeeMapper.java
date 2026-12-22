package com.employeedir.mapper;

import com.employeedir.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis Mapper：SQL 全部写在 resources/mapper/EmployeeMapper.xml。
 * 增删改返回受影响行数（0 = 目标 id 不存在）。
 */
@Mapper
public interface EmployeeMapper {

    /** 全部员工，按分组字母 + 姓名排序（组内最终顺序由客户端 Collator 重排） */
    List<Employee> selectAll();

    Employee selectById(@Param("id") int id);

    /** 插入并回填自增主键到 employee.id */
    int insert(Employee employee);

    int update(Employee employee);

    int deleteById(@Param("id") int id);
}
