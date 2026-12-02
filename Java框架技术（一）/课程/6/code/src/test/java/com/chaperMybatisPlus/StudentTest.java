package com.chaperMybatisPlus;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.MybatisXMLConfigBuilder;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chaperMybatisPlus.config.MyMetaObjectHandler;
import com.chaperMybatisPlus.config.MybatisPlusConfig;
import com.chaperMybatisPlus.entity.Student;
import com.chaperMybatisPlus.mapper.StudentMapper;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MyBatis-Plus 核心知识点演示
 *
 * ── 本类覆盖的知识点 ──
 *
 * 1. 快速开始     —— BaseMapper 的 insert / selectById / updateById / deleteById
 * 2. 批量 CRUD    —— selectBatchIds / deleteBatchIds
 * 3. 条件构造器   —— QueryWrapper / LambdaQueryWrapper
 * 4. 更新构造器   —— UpdateWrapper / LambdaUpdateWrapper
 * 5. 分页查询     —— Page<T> + PaginationInnerInterceptor 插件
 * 6. 自动填充     —— MetaObjectHandler + @TableField(fill = ...)
 * 7. 逻辑删除     —— @TableLogic 删除变成 UPDATE
 * 8. 乐观锁       —— @Version + OptimisticLockerInnerInterceptor
 * 9. 字段策略     —— @TableField(updateStrategy = NOT_NULL)
 *
 * ── 运行前准备 ──
 *   1. 在 MySQL 的 test 库中执行 sql/mp_student.sql 建表 & 插入测试数据
 *   2. 确保 common/db.properties 中的数据库连接信息正确
 */
public class StudentTest {

    private SqlSession sqlSession;
    private StudentMapper studentMapper;

    @Before
    public void init() throws Exception {
        /**
         * ╔══════════════════════════════════════════════════════════════════╗
         * ║  关键：MyBatis-Plus 必须使用 MP 自己的全套构建组件，          ║
         * ║        不能混用原生 MyBatis 的构建器！                         ║
         * ╠══════════════════════════════════════════════════════════════════╣
         * ║ ❌ 错误链路：                                                   ║
         * ║   XMLConfigBuilder → Configuration → SqlSessionFactoryBuilder   ║
         * ║   走原生 MapperRegistry → 不会注入 BaseMapper CRUD 方法！      ║
         * ╠══════════════════════════════════════════════════════════════════╣
         * ║ ✅ 正确链路：                                                   ║
         * ║   MybatisXMLConfigBuilder → MybatisConfiguration               ║
         * ║       → MP MapperRegistry → 注入 BaseMapper CRUD 方法 ✔        ║
         * ║   MybatisSqlSessionFactoryBuilder.build(MybatisConfiguration)  ║
         * ╚══════════════════════════════════════════════════════════════════╝
         *
         * 注册顺序（全部在 build 之前完成）：
         *   1. MybatisXMLConfigBuilder.parse() 解析 XML → 拿到 MybatisConfiguration
         *   2. addInterceptor()                注册分页 + 乐观锁（InnerInterceptor）
         *   3. GlobalConfigUtils.setGlobalConfig()   注册 MetaObjectHandler（自动填充）
         *   4. MybatisSqlSessionFactoryBuilder.build(configuration) → 构建工厂
         */
        InputStream is = Resources.getResourceAsStream("mybatisplus/mybatis-plus-config.xml");
        //构建mp的读取方式
        MybatisXMLConfigBuilder parser = new MybatisXMLConfigBuilder(is);
        MybatisConfiguration configuration = (MybatisConfiguration) parser.parse();

        //插件和handler的配置
        configuration.addInterceptor(MybatisPlusConfig.buildInterceptor());//添加核心插件：分页 + 乐观锁
        GlobalConfig globalConfig = GlobalConfigUtils.getGlobalConfig(configuration);
        globalConfig.setMetaObjectHandler(new MyMetaObjectHandler());

        SqlSessionFactory sqlSessionFactory = new MybatisSqlSessionFactoryBuilder().build(configuration);

        sqlSession = sqlSessionFactory.openSession(true); //true:自动提交事务
        studentMapper = sqlSession.getMapper(StudentMapper.class);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.close();
        }
    }

    // ================================================================
    // 1. 快速开始 —— BaseMapper 四大天王
    // ================================================================

    @Test
    public void testInsert() {
        System.out.println("========== 1-1 插入（自动填充 createTime/updateTime）==========");

        Student student = new Student("Tomcat123", 20, "tom@test.com", "计算机", 85.0);
        int rows = studentMapper.insert(student);

        System.out.println("影响行数: " + rows);
        System.out.println("插入后实体（MP 自动回填自增 ID 和 自动填充字段）: " + student);
        System.out.println(">>> 观察：id / createTime / updateTime 已被自动赋值");
    }

    @Test
    public void testSelectById() {
        System.out.println("========== 1-2 根据 ID 查询 ==========");

        Student student = studentMapper.selectById(21);
        System.out.println("查询结果: " + student);
    }

    @Test
    public void testUpdateById() {
        System.out.println("========== 1-3 根据 ID 更新 ==========");

        Student student = studentMapper.selectById(21);
        student.setScore(155.0);
        int rows = studentMapper.updateById(student);

        System.out.println("影响行数: " + rows);
        Student updated = studentMapper.selectById(1L);
        System.out.println("更新后: " + updated);
        System.out.println(">>> 观察：updateTime 自动更新了");
    }

    @Test
    public void testDeleteById() {
        System.out.println("========== 1-4 根据 ID 删除（逻辑删除）==========");

        Student tmp = new Student("测试数据1", 18, "t23456@test.com", "测试", 60.0);
        studentMapper.insert(tmp);
        Long tmpId = tmp.getId();//同步数据库自增ID到实体类
        System.out.println("插入临时学生 ID = " + tmpId);

        int rows = studentMapper.deleteById(tmpId);
        System.out.println("deleteById 返回影响行数: " + rows);

        Student s = studentMapper.selectById(tmpId);
        System.out.println("删除后再查: " + s);
        System.out.println(">>> 观察：deleteById 实际执行 UPDATE，selectById 自动过滤已删除数据");
    }

    // ================================================================
    // 2. 批量 CRUD
    // ================================================================

    @Test
    public void testBatchIds() {
        System.out.println("========== 2 批量查询 ==========");

        List<Student> list = studentMapper.selectBatchIds(Arrays.asList(1L, 2L, 3L));
        System.out.println("批量 selectBatchIds(1,2,3) 结果:");
        list.forEach(s -> System.out.println("  " + s));


    }



    // ================================================================
    // 3. QueryWrapper 条件构造器 where的字句
    // ================================================================

    @Test
    public void testQueryWrapperBasic() {
        System.out.println("========== 3-1 QueryWrapper 基本条件 ==========");

        QueryWrapper<Student> wrapper = new QueryWrapper<>(); //声明一个QueryWrapper对象，用于构建查询条件集合
        wrapper
                .eq("major", "Computer")
                .gt("score", 70)
                .lt("score", 95)
                .like("name", "Zhang")
                .orderByDesc("score");

        List<Student> list = studentMapper.selectList(wrapper);
        System.out.println("条件查询（major=Computer AND 70<score<95 AND name含'Zhang'）:");
        list.forEach(s -> System.out.println("  " + s.getName() + " | score:" + s.getScore()));
    }

    @Test
    public void testQueryWrapperOr() {
        System.out.println("========== 3-2 QueryWrapper 的 OR 嵌套 ==========");

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper
                .eq("major", "Computer")
                .and(w -> w.gt("score", 90).or().gt("age", 21))
                .orderByDesc("score");

        List<Student> list = studentMapper.selectList(wrapper);
        System.out.println("查询结果（Computer AND (score>90 OR age>21)）:");
        list.forEach(s -> System.out.println("  " + s));
    }

    @Test
    public void testSelectCountAndOne() { //使用最为频繁的操作
        System.out.println("========== 3-3 selectCount / selectOne ==========");

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("major", "Computer");
        Long count = studentMapper.selectCount(wrapper);
        System.out.println("Computer 专业学生总数: " + count);  // 如何同时 获取 count max min avg sum 的值

        QueryWrapper<Student> wrapper2 = new QueryWrapper<>();
        wrapper2.eq("name", "Zhang San");
        Student one = studentMapper.selectOne(wrapper2);
        System.out.println("name=Zhang San 的学生: " + one);
    }

    // ================================================================
    // 4. LambdaQueryWrapper —— 推荐！类型安全
    // ================================================================

    @Test
    public void testLambdaQueryWrapper() {
        System.out.println("========== 4 LambdaQueryWrapper（类型安全，推荐）==========");

        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(Student::getMajor, "Software")
                .ge(Student::getScore, 80)
                .likeRight(Student::getName, "Li")
                .orderByAsc(Student::getAge);

        List<Student> list = studentMapper.selectList(wrapper);
        System.out.println("Software AND score>=80 AND name以'Li'开头:");
        list.forEach(s -> System.out.println("  " + s));
    }

    // ================================================================
    // 5. LambdaUpdateWrapper 条件更新 + 字段策略
    // ================================================================

    @Test
    public void testUpdateWrapper() {
        System.out.println("========== 5-1 LambdaUpdateWrapper 条件更新 ==========");

        Student setEntity = new Student();
        setEntity.setScore(100.0);

        LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>(); // 声明一个 LambdaUpdateWrapper 对象，用于构建更新条件集合
        wrapper.eq(Student::getMajor, "AI").lt(Student::getScore, 90);

        int rows = studentMapper.update(setEntity, wrapper);
        System.out.println("把 AI 专业 AND score<90 的 score 改成100，影响行数: " + rows);
    }

    @Test
    public void testUpdateByIdFieldStrategy() {
        System.out.println("========== 5-2 @TableField(updateStrategy = NOT_NULL) 字段策略 ==========");

        Student student = studentMapper.selectById(19);
        System.out.println("更新前 score = " + student.getScore());

        student.setName("李四（改名版）");
        student.setScore(null);  //总成绩的null的操作
        System.out.println("手动把 score 设为 null，调用 updateById");

        studentMapper.updateById(student);

        Student after = studentMapper.selectById(2L);
        System.out.println("更新后 score = " + after.getScore());
        System.out.println(">>> 观察：score 没被覆盖为 null（NOT_NULL 策略），name 正常更新了");
    }

    // ================================================================
    // 6. 分页查询
    // ================================================================

    @Test
    public void testPage() {
        System.out.println("========== 6 分页查询 ==========");

        Page<Student> page = new Page<>(2, 6);

        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Student::getScore);

        IPage<Student> result = studentMapper.selectPage(page, wrapper);

        System.out.println("总记录数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        System.out.println("当前页: " + result.getCurrent());
        System.out.println("每页条数: " + result.getSize());
        System.out.println("第 2 页数据（按分数降序，每页 3 条）:");
        result.getRecords().forEach(s ->
                System.out.println("  " + s.getName() + " | 专业:" + s.getMajor() + " | 分数:" + s.getScore()));
    }

    // ================================================================
    // 7. 自动填充 MetaObjectHandler
    // ================================================================

    @Test
    public void testAutoFill() {
        System.out.println("========== 7 自动填充 createTime / updateTime ==========");

        Student student = new Student();
        student.setName("自动填充测试");
        student.setAge(36);
        student.setEmail("auto@test.com");
        student.setMajor("自动化");
        student.setScore(99.9);

        studentMapper.insert(student);

        Student after = studentMapper.selectById(student.getId());
        System.out.println("插入后: " + after);
        System.out.println(">>> 观察：createTime / updateTime 被 MyMetaObjectHandler 自动填充了");
    }

    // ================================================================
    // 8. 逻辑删除 @TableLogic
    // ================================================================

    @Test
    public void testLogicDelete() {
        System.out.println("========== 8 逻辑删除 ==========");

        Student tmp = new Student("逻辑删除测试", 30, "logic@test.com", "测试", 50.0);
        studentMapper.insert(tmp);
        Long tmpId = tmp.getId();
        System.out.println("插入后 deleted = " + tmp.getDeleted());

        studentMapper.deleteById(tmpId);

        Student deleted = studentMapper.selectById(tmpId);
        System.out.println("deleteById 后再 selectById: " + deleted);
        System.out.println(">>> 观察：deleteById 实际是 UPDATE SET deleted=1，selectById 自动加 WHERE deleted=0");
    }

    // ================================================================
    // 9. 乐观锁 @Version --以插件的方式出现
    // ================================================================

    @Test
    public void testOptimisticLock() {
        System.out.println("========== 9 乐观锁 @Version ==========");

        Student student = studentMapper.selectById(3L);
        int beforeVersion = student.getVersion();
        System.out.println("读取时 version = " + beforeVersion);

        student.setScore(66.0);
        studentMapper.updateById(student);

        Student after = studentMapper.selectById(3L);
        System.out.println("更新后 version = " + after.getVersion());
        System.out.println(">>> 观察：version 自动 +1");

        Student stale = new Student();
        stale.setId(3L);
        stale.setName("过期版本更新");
        stale.setVersion(0);
        int rows = studentMapper.updateById(stale);
        System.out.println("用过期 version=0 更新，影响行数 = " + rows);
        System.out.println(">>> 观察：rows=0，WHERE version=0 匹配不到，更新被丢弃 ✅");
    }

    // ================================================================
    // 10. select + selectMaps
    // ================================================================

    @Test
    public void testSelectOnlySomeFields() {
        System.out.println("========== 10 只查询部分字段 ==========");

        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Student::getId, Student::getName, Student::getScore)
                .gt(Student::getScore, 90);

        List<Student> list = studentMapper.selectList(wrapper);
        System.out.println("只查 id/name/score，分数>90:");
        list.forEach(s -> System.out.println("  id=" + s.getId() + " name=" + s.getName() +
                " score=" + s.getScore() + " major=" + s.getMajor()));
        System.out.println(">>> 观察：major 没查出来，值为 null");

        QueryWrapper<Student> qw = new QueryWrapper<>();
        qw.select("name", "score", "major").eq("major", "Computer");
        List<Map<String, Object>> maps = studentMapper.selectMaps(qw);
        System.out.println("\nselectMaps 返回 Map 列表 (major=Computer):");
        maps.forEach(m -> System.out.println("  " + m));
    }

    // ================================================================
    // 11. 分组聚合
    // ================================================================

    @Test
    public void testGroupBy() {
        System.out.println("========== 11 分组统计 ==========");

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.select("major", "AVG(score) AS avg_score", "COUNT(*) AS count")
                .groupBy("major")
                .orderByDesc("avg_score");

        List<Map<String, Object>> maps = studentMapper.selectMaps(wrapper);
        System.out.println("各专业平均分 & 人数:");
        maps.forEach(m -> System.out.println("  " + m));
    }

    // ================================================================
    // 12. selectByMap
    // ================================================================

    @Test
    public void testSelectByMap() {
        System.out.println("========== 12 selectByMap ==========");

        Map<String, Object> map = new HashMap<>();
        map.put("major", "Computer");
        map.put("age", 20);

        List<Student> list = studentMapper.selectByMap(map);
        System.out.println("major=Computer AND age=20:");
        list.forEach(s -> System.out.println("  " + s));
    }
}