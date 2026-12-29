package com.chapter05;

import com.entity.Dept;
import org.apache.ibatis.annotations.*;

public interface Chapter05DeptMapper {

    @Select("SELECT * FROM dept WHERE deptno = #{deptno}")
    Dept findById(Integer deptno);
    //上面的这条语句 是根据部门编号查询部门信息 n+1工作方式的查询
    //查询部门信息时，会根据部门编号查询部门下的所有员工信息，导致查询次数增加

    // ==================== 一对多 ====================

    Dept one2manyByXml(Integer deptno);

    @Select("SELECT * FROM dept WHERE deptno = #{deptno}")
    @Results({
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "dname", column = "dname"),
            @Result(property = "loc", column = "loc"),
            @Result(property = "emps", column = "deptno",
                    many = @Many(select = "com.chapter05.Chapter05EmpMapper.selectListByDeptno"))
    })
    Dept one2manyByAnn(Integer deptno);

}