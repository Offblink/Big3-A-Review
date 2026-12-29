package com.chaperMybatisPlus;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.MybatisXMLConfigBuilder;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chaperMybatisPlus.config.MyMetaObjectHandler;
import com.chaperMybatisPlus.config.MybatisPlusConfig;
import com.chaperMybatisPlus.entity.StudentAR;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;
import java.util.List;

/**
 * MyBatis-Plus Active Record (AR) 模式演示
 *
 * ── AR 模式核心思想 ──
 *
 *   传统 Mapper 方式：
 *     StudentMapper mapper = ...;
 *     Student student = new Student();
 *     mapper.insert(student);
 *
 *   AR 方式（实体即 DAO）：
 *     StudentAR student = new StudentAR();
 *     student.insert();           ← 实体自己调 CRUD！
 *     student.selectById();
 *     student.updateById();
 *     student.deleteById();
 *
 * ── 启用 AR 模式的两个必要条件 ──
 *   1. 实体类 extends Model<T>               ← 让实体继承 MP 的 Model 基类
 *   2. 存在对应的 Mapper extends BaseMapper<T>  ← 依然需要 Mapper（底层还是走 Mapper）
 *
 * ── 为什么需要 Mapper？ ──
 *   Model 类内部没有 SQL 实现，它通过反射找到对应的 Mapper，
 *   再把调用委托给 BaseMapper 的默认方法。
 *
 * ── AR 模式 vs Mapper 模式 ──
 *   ✅ AR 模式：代码更直观，实体 = 数据 = DAO，适合简单单表 CRUD
 *   ❌ AR 模式：复杂条件查询、多表关联、自定义 SQL 仍需 Mapper + Wrapper
 *   💡 结论：两种模式可以混用，简单操作用 AR，复杂操作用 Mapper
 *
 * ── Model 类提供的 CRUD 方法一览 ──
 *   insert() / deleteById() / updateById() / selectById() / selectAll()
 *   selectOne(Wrapper) / selectList(Wrapper) / selectCount(Wrapper)
 *   selectPage(Page, Wrapper) / selectObjs(Wrapper)
 *   insertOrUpdate() / baseMapper()
 */
public class StudentARTest {

    private SqlSession sqlSession;

    @Before
    public void init() throws Exception {
        InputStream is = Resources.getResourceAsStream("mybatisplus/mybatis-plus-config.xml");

        MybatisXMLConfigBuilder parser = new MybatisXMLConfigBuilder(is);
        MybatisConfiguration configuration = (MybatisConfiguration) parser.parse();

        configuration.addInterceptor(MybatisPlusConfig.buildInterceptor());

        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setMetaObjectHandler(new MyMetaObjectHandler());
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);

        SqlSessionFactory sqlSessionFactory = new MybatisSqlSessionFactoryBuilder().build(configuration);

        globalConfig.setSqlSessionFactory(sqlSessionFactory);

        sqlSession = sqlSessionFactory.openSession(true);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.close();
        }
    }

    // ================================================================
    // AR 模式 —— 全部通过实体对象自身调用 CRUD
    // ================================================================

    /**
     * 1. 插入 —— 实体直接 .insert()
     */
    @Test
    public void testARInsert() {
        System.out.println("══════════ AR 1. 插入 insert() ══════════");

        StudentAR student = new StudentAR();
        student.setName("AR-张三");
        student.setAge(25);
        student.setEmail("ar_zhangsan@test.com");
        student.setMajor("AR演示");
        student.setScore(88.0);

        boolean success = student.insert();
        System.out.println("insert() 返回: " + success);
        System.out.println("插入后实体（id/createTime/updateTime 自动填充）:\n  " + student);
    }

    /**
     * 2-1. 根据 ID 查询 —— selectById() （用当前实体的 id）
     */
    @Test
    public void testARSelectById() {
        System.out.println("══════════ AR 2-1. 根据 ID 查询 selectById() ══════════");

        StudentAR probe = new StudentAR();
        probe.setId(1L);

        StudentAR result = probe.selectById();
        System.out.println("probe(id=1).selectById():\n  " + result);
    }

    /**
     * 2-2. 根据 ID 查询 —— selectById(Serializable) （指定 id）
     */
    @Test
    public void testARSelectByIdWithArg() {
        System.out.println("══════════ AR 2-2. 指定 ID 查询 selectById(id) ══════════");

        StudentAR student = new StudentAR();
        StudentAR result = student.selectById(2L);

        System.out.println("new StudentAR().selectById(2L):\n  " + result);
    }

    /**
     * 2-3. 查询全部 —— selectAll()
     */
    @Test
    public void testARSelectAll() {
        System.out.println("══════════ AR 2-3. 查询全部 selectAll() ══════════");

        StudentAR student = new StudentAR();
        List<StudentAR> all = student.selectAll();

        System.out.println("总记录数: " + all.size());
        all.forEach(s -> System.out.println("  " + s.getId() + " | " + s.getName() +
                " | " + s.getMajor() + " | score:" + s.getScore()));
    }

    /**
     * 3. 更新 —— updateById()
     */
    @Test
    public void testARUpdateById() {
        System.out.println("══════════ AR 3. 更新 updateById() ══════════");

        StudentAR student = new StudentAR();
        student.setId(1L);

        StudentAR before = student.selectById();
        System.out.println("更新前: " + before);

        before.setScore(100.0);
        boolean updated = before.updateById();

        System.out.println("updateById() 返回: " + updated);

        StudentAR after = before.selectById();
        System.out.println("更新后: " + after);
        System.out.println(">>> 观察: updateTime 自动更新, version 自动 +1");
    }

    /**
     * 4. 删除 —— deleteById() （逻辑删除）
     */
    @Test
    public void testARDeleteById() {
        System.out.println("══════════ AR 4. 删除 deleteById() ══════════");

        StudentAR tmp = new StudentAR();
        tmp.setName("AR临时删除测试");
        tmp.setAge(30);
        tmp.setEmail("ar_del@test.com");
        tmp.setMajor("AR");
        tmp.setScore(50.0);

        tmp.insert();
        System.out.println("插入临时学生 id = " + tmp.getId());

        boolean deleted = tmp.deleteById();
        System.out.println("deleteById() 返回: " + deleted);

        StudentAR check = new StudentAR();
        check.setId(tmp.getId());
        StudentAR shouldBeNull = check.selectById();
        System.out.println("删除后再查: " + shouldBeNull);
        System.out.println(">>> 观察: 逻辑删除生效, selectById 查不到了");
    }

    /**
     * 5. 条件查询 —— selectList(Wrapper)
     */
    @Test
    public void testARSelectList() {
        System.out.println("══════════ AR 5. 条件查询 selectList(Wrapper) ══════════");

        StudentAR student = new StudentAR();

        List<StudentAR> list = student.selectList(
                new LambdaQueryWrapper<StudentAR>()
                        .eq(StudentAR::getMajor, "计算机")
                        .gt(StudentAR::getScore, 80)
                        .orderByDesc(StudentAR::getScore)
        );

        System.out.println("计算机专业 AND score>80:");
        list.forEach(s -> System.out.println("  " + s.getName() + " | score:" + s.getScore()));
    }

    /**
     * 6. 统计 —— selectCount(Wrapper)
     */
    @Test
    public void testARSelectCount() {
        System.out.println("══════════ AR 6. 统计 selectCount(Wrapper) ══════════");

        StudentAR student = new StudentAR();

        Long count = student.selectCount(
                new QueryWrapper<StudentAR>().lt("score", 60)
        );
        System.out.println("score < 60 的学生数量: " + count);

        Long total = student.selectCount(null);
        System.out.println("学生总数: " + total);
    }

    /**
     * 7. 分页查询 —— selectPage(Page, Wrapper)
     */
    @Test
    public void testARSelectPage() {
        System.out.println("══════════ AR 7. 分页查询 selectPage(Page, Wrapper) ══════════");

        StudentAR student = new StudentAR();

        Page<StudentAR> page = new Page<>(1, 3);

        IPage<StudentAR> result = student.selectPage(
                page,
                new LambdaQueryWrapper<StudentAR>()
                        .orderByDesc(StudentAR::getScore)
        );

        System.out.println("总记录数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        System.out.println("第 1 页 (每页 3 条):");
        result.getRecords().forEach(s ->
                System.out.println("  " + s.getName() + " | score:" + s.getScore() + " | " + s.getMajor()));
    }

    /**
     * 8. 插入或更新 —— insertOrUpdate()
     *    主键有值 → updateById()
     *    主键无值 → insert()
     */
    @Test
    public void testARInsertOrUpdate() {
        System.out.println("══════════ AR 8. 插入或更新 insertOrUpdate() ══════════");

        StudentAR newStudent = new StudentAR();
        newStudent.setName("AR-insertOrUpdate-新增");
        newStudent.setAge(22);
        newStudent.setEmail("ar_iuo@test.com");
        newStudent.setMajor("AR");
        newStudent.setScore(77.0);

        boolean r1 = newStudent.insertOrUpdate();
        System.out.println("第一次 (无id, 走insert): " + r1 + ", id=" + newStudent.getId());

        newStudent.setScore(99.0);
        boolean r2 = newStudent.insertOrUpdate();
        System.out.println("第二次 (有id, 走updateById): " + r2 + ", score=" + newStudent.getScore());
    }

    /**
     * 9. selectOne —— 查单条
     */
    @Test
    public void testARSelectOne() {
        System.out.println("══════════ AR 9. 查单条 selectOne(Wrapper) ══════════");

        StudentAR student = new StudentAR();

        StudentAR one = student.selectOne(
                new LambdaQueryWrapper<StudentAR>()
                        .eq(StudentAR::getName, "李四")
        );

        System.out.println("name=李四: " + one);
    }

}