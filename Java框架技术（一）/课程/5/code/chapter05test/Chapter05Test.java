package com.chapter05;

import com.entity.Dept;
import com.entity.Emp;
import com.entity.Skill;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;
import java.util.List;

public class Chapter05Test {

    private SqlSession sqlSession;
    private Chapter05EmpMapper empMapper;
    private Chapter05DeptMapper deptMapper;

    @Before
    public void init() throws Exception {
        InputStream is = Resources.getResourceAsStream("chapter05/mybatis-config.xml");
        SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(is);
        sqlSession = sqlSessionFactory.openSession(true);
        empMapper = sqlSession.getMapper(Chapter05EmpMapper.class);
        deptMapper = sqlSession.getMapper(Chapter05DeptMapper.class);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.close();
        }
    }

    // ==================== 一对一 ====================

    @Test
    public void testOne2oneByXml() {
        System.out.println("========== 一对一（XML方式）==========");
        System.out.println("知识点：<association> + 嵌套结果映射");

        Emp emp = empMapper.one2oneByXml(7369);
        if (emp != null) {
            System.out.println("员工：" + emp.getEname() + " (编号:" + emp.getEmpno() + ")");
            System.out.println("部门：" + (emp.getDept() != null ? emp.getDept().getDname() : "无"));
            System.out.println("位置：" + (emp.getDept() != null ? emp.getDept().getLoc() : "无"));
        }
    }

    @Test
    public void testOne2oneByAnn() {
        System.out.println("========== 一对一（注解方式）==========");
        System.out.println("知识点：@Results + @One(select = ...) 嵌套 select");

        Emp emp = empMapper.one2oneByAnn(7499);
        if (emp != null) {
            System.out.println("员工：" + emp.getEname() + " (编号:" + emp.getEmpno() + ")");
            System.out.println("部门：" + (emp.getDept() != null ? emp.getDept().getDname() : "无"));
            System.out.println("位置：" + (emp.getDept() != null ? emp.getDept().getLoc() : "无"));
        }
    }

    // ==================== 多对一 ====================

    @Test
    public void testMany2oneByXml() {
        System.out.println("========== 多对一（XML方式）==========");
        System.out.println("知识点：一条 JOIN 查询，resultMap 复用 association");

        List<Emp> emps = empMapper.many2oneByXml();
        System.out.println("员工总数：" + emps.size());
        for (Emp emp : emps) {
            String deptName = emp.getDept() != null ? emp.getDept().getDname() : "无";
            System.out.println("  " + emp.getEmpno() + " - " + emp.getEname() + " -> " + deptName);
        }
    }

    @Test
    public void testMany2oneByAnn() {
        System.out.println("========== 多对一（注解方式）==========");
        System.out.println("知识点：一条 JOIN 查询，@Results 复用 @One");

        List<Emp> emps = empMapper.many2oneByAnn();
        System.out.println("员工总数：" + emps.size());
        for (Emp emp : emps) {
            String deptName = emp.getDept() != null ? emp.getDept().getDname() : "无";
            System.out.println("  " + emp.getEmpno() + " - " + emp.getEname() + " -> " + deptName);
        }
    }

    // ==================== 一对多 ====================

    @Test
    public void testOne2manyByXml() {
        System.out.println("========== 一对多（XML方式）==========");
        System.out.println("知识点：<collection> + ofType 指定元素类型 + 嵌套结果映射");

        Dept dept = deptMapper.one2manyByXml(20);
        if (dept != null) {
            System.out.println("部门：" + dept.getDname() + " (编号:" + dept.getDeptno() + ")");
            System.out.println("位置：" + dept.getLoc());
            System.out.println("员工数量：" + (dept.getEmps() != null ? dept.getEmps().size() : 0));
            if (dept.getEmps() != null) {
                for (Emp emp : dept.getEmps()) {
                    System.out.println("  - " + emp.getEname() + " (" + emp.getJob() + ")");
                }
            }
        }
    }

    @Test
    public void testOne2manyByAnn() {
        System.out.println("========== 一对多（注解方式）==========");
        System.out.println("知识点：@Results + @Many(select = ...) 嵌套 select");

        Dept dept = deptMapper.one2manyByAnn(30);
        if (dept != null) {
            System.out.println("部门：" + dept.getDname() + " (编号:" + dept.getDeptno() + ")");
            System.out.println("位置：" + dept.getLoc());
            System.out.println("员工数量：" + (dept.getEmps() != null ? dept.getEmps().size() : 0));
            if (dept.getEmps() != null) {
                for (Emp emp : dept.getEmps()) {
                    System.out.println("  - " + emp.getEname() + " (" + emp.getJob() + ")");
                }
            }
        }
    }

    // ==================== 多对多 ====================

    @Test
    public void testMany2manyByXml() {
        System.out.println("========== 多对多（XML方式）==========");
        System.out.println("知识点：中间表 emp_skill + 两次 LEFT JOIN + <collection> + DISTINCT 去重");

        Emp emp = empMapper.many2manyByXml(7566);
        if (emp != null) {
            System.out.println("员工：" + emp.getEname() + " (编号:" + emp.getEmpno() + ")");
            System.out.println("技能数量：" + (emp.getSkills() != null ? emp.getSkills().size() : 0));
            if (emp.getSkills() != null) {
                for (Skill skill : emp.getSkills()) {
                    System.out.println("  - " + skill.getName() + ": " + skill.getDescription());
                }
            }
        }
    }

    @Test
    public void testMany2manyByAnn() {
        System.out.println("========== 多对多（注解方式）==========");
        System.out.println("知识点：@Many(select = ...) 调用另一个查询方法");

        Emp emp = empMapper.many2manyByAnn(7788);
        if (emp != null) {
            System.out.println("员工：" + emp.getEname() + " (编号:" + emp.getEmpno() + ")");
            System.out.println("技能数量：" + (emp.getSkills() != null ? emp.getSkills().size() : 0));
            if (emp.getSkills() != null) {
                for (Skill skill : emp.getSkills()) {
                    System.out.println("  - " + skill.getName() + ": " + skill.getDescription());
                }
            }
        }
    }

    // ==================== XML vs 注解 对比 ====================

    @Test
    public void testComparison() {
        System.out.println("========== XML vs 注解 方式对比 ==========");

        System.out.println("\n--- 一对一 ---");
        Emp empXml = empMapper.one2oneByXml(7369);
        Emp empAnn = empMapper.one2oneByAnn(7369);
        System.out.println("XML: 员工=" + empXml.getEname() + ", 部门=" + empXml.getDept().getDname());
        System.out.println("Ann: 员工=" + empAnn.getEname() + ", 部门=" + empAnn.getDept().getDname());

        System.out.println("\n--- 一对多 ---");
        Dept deptXml = deptMapper.one2manyByXml(20);
        Dept deptAnn = deptMapper.one2manyByAnn(20);
        System.out.println("XML: " + deptXml.getDname() + " 员工数=" + deptXml.getEmps().size());
        System.out.println("Ann: " + deptAnn.getDname() + " 员工数=" + deptAnn.getEmps().size());

        System.out.println("\n--- 多对多 ---");
        Emp empXmlM2M = empMapper.many2manyByXml(7566);
        Emp empAnnM2M = empMapper.many2manyByAnn(7566);
        System.out.println("XML: " + empXmlM2M.getEname() + " 技能数=" +
                (empXmlM2M.getSkills() != null ? empXmlM2M.getSkills().size() : 0));
        System.out.println("Ann: " + empAnnM2M.getEname() + " 技能数=" +
                (empAnnM2M.getSkills() != null ? empAnnM2M.getSkills().size() : 0));
    }
}