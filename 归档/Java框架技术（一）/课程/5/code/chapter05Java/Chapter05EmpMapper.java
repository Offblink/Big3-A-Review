package com.chapter05;

import com.entity.Emp;
import com.entity.Skill;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface Chapter05EmpMapper {

    // ==================== 一对一 ====================

    Emp one2oneByXml(Integer empno);

    @Select("SELECT e.empno, e.ename, e.job, e.sal, e.deptno, " +
            "d.deptno AS d_deptno, d.dname, d.loc " +
            "FROM emp e LEFT JOIN dept d ON e.deptno = d.deptno " +
            "WHERE e.empno = #{empno}")
    @Results({
            @Result(property = "empno", column = "empno"),
            @Result(property = "ename", column = "ename"),
            @Result(property = "job", column = "job"),
            @Result(property = "sal", column = "sal"),
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "dept", column = "deptno",
                    one = @One(select = "com.chapter05.Chapter05DeptMapper.findById"))
    })
    Emp one2oneByAnn(Integer empno);

    // ==================== 多对一 ====================

    List<Emp> many2oneByXml();

    @Select("SELECT e.empno, e.ename, e.job, e.sal, e.deptno, " +
            "d.deptno AS d_deptno, d.dname, d.loc " +
            "FROM emp e LEFT JOIN dept d ON e.deptno = d.deptno")
    @Results({
            @Result(property = "empno", column = "empno"),
            @Result(property = "ename", column = "ename"),
            @Result(property = "job", column = "job"),
            @Result(property = "sal", column = "sal"),
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "dept", column = "deptno",
                    one = @One(select = "com.chapter05.Chapter05DeptMapper.findById"))
    })
    List<Emp> many2oneByAnn();

    // ==================== 多对多 ====================

    Emp many2manyByXml(Integer empno);

    @Select("SELECT * FROM emp WHERE empno = #{empno}")
    @Results({
            @Result(property = "empno", column = "empno"),
            @Result(property = "ename", column = "ename"),
            @Result(property = "job", column = "job"),
            @Result(property = "sal", column = "sal"),
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "skills", column = "empno",
                    many = @Many(select = "com.chapter05.Chapter05EmpMapper.selectSkillsByEmpno"))
    })
    Emp many2manyByAnn(Integer empno);

    @Select("SELECT s.id, s.name, s.description " +
            "FROM skill s " +
            "INNER JOIN emp_skill es ON s.id = es.skill_id " +
            "WHERE es.empno = #{empno}")
    List<Skill> selectSkillsByEmpno(@Param("empno") Integer empno);


    //针对注解的N+1方式的书写
    @Select("SELECT * FROM emp WHERE deptno = #{deptno}")
    List<Emp> selectListByDeptno(@Param("deptno") Integer deptno);

}