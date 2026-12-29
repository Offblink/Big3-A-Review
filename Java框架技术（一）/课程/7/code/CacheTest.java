package com.chapterCatch;

import com.chapterCatch.entity.Student;
import com.chapterCatch.mapper.StudentMapper;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;

/**
 * MyBatis 缓存机制完整演示
 *
 * ── 一级缓存（LocalCache）───────────────────────────────────────
 * · 作用域：同一个 SqlSession 内,具体的一个数据库的连接对象
 * · 默认开启，无法关闭（只能通过 localCacheScope=STATEMENT 禁用）
 * · 触发失效：增删改 / commit() / rollback() / close() / clearCache() --会手动的清空一级存存
 *
 * ── 二级缓存（Mapper Cache）─────────────────────────────────────
 * · 作用域：同一个 Mapper 的所有 SqlSession 共享
 * · 默认不开启，需要：
 *     ① 全局 cacheEnabled=true（默认就是 true）
 *     ② Mapper XML 中加 <cache/> 或接口 @CacheNamespace
 *     ③ 实体类 implements Serializable
 *     ④ SqlSession 执行 commit() 或 close()（缓存才提交）
 * · 触发失效：增删改 / 手动 flushCache
 * · 互不影响：不同 Mapper 的二级缓存互相隔离
 *
 * ── 缓存查询流程 ────────────────────────────────────────────────
 *   查询请求
 *     ↓
 *   查一级缓存（当前 SqlSession）── 命中 → 直接返回
 *     ↓ 未命中
 *   查二级缓存（当前 Mapper 所有 SqlSession 共享）── 命中 → 返回并写入一级
 *     ↓ 未命中
 *   查数据库 → 结果写入一级缓存 → （commit/close 时）写入二级缓存
 *
 * ── 日志中的关键字 ──────────────────────────────────────────────
 *   "Preparing: ..."  —— 真的发了 SQL 到数据库
 *   "==>  Preparing"  —— 同上
 *   没有 SQL 日志      —— 走了缓存！
 */
public class CacheTest {

    private SqlSessionFactory sqlSessionFactory;

    @Before
    public void init() throws Exception {
        InputStream is = Resources.getResourceAsStream("chapterCatch/mybatis-config.xml");
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(is);
    }

    // ================================================================
    // 一、一级缓存（SqlSession 级别）
    // ================================================================

    @Test
    public void testL1Cache_sameSqlSession() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║ 一、一级缓存：同一个 SqlSession 中，相同查询只发 1 次 SQL ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
        //前提 ：同一个 SqlSession 中 进行sql的查询
        SqlSession sqlSession = sqlSessionFactory.openSession(); // 打开一个数据库连接对象 使用一级缓存
        StudentMapper mapper = sqlSession.getMapper(StudentMapper.class);

        System.out.println(">>> 第 1 次 selectById(1)");
        Student s1 = mapper.selectById(1); //查询后的结果会被缓存到一级缓存中
        System.out.println("    结果: " + s1.getName());

        System.out.println("\n>>> 第 2 次 selectById(1) —— 应该命中一级缓存，不发 SQL！");
        Student s2 = mapper.selectById(1);//执行的sql语句和参数与第1次查询相同，所以命中一级缓存
        System.out.println("    结果: " + s2.getName());

        System.out.println("\n>>> 第 3 次 selectById(2) —— id 不同，缓存 key 不同，要发 SQL");
        Student s3 = mapper.selectById(2);//执行的sql语句和参数与第1次查询不同，所以不命中一级缓存
        System.out.println("    结果: " + s3.getName());

        System.out.println("\n>>> s1 == s2 ? " + (s1 == s2) + "（同一个对象！一级缓存直接返回引用）");

        sqlSession.close();
    }

    @Test
    public void testL1Cache_differentSqlSession() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║ 二、一级缓存：不同 SqlSession 之间不共享缓存               ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        SqlSession session1 = sqlSessionFactory.openSession();
        SqlSession session2 = sqlSessionFactory.openSession();

        StudentMapper m1 = session1.getMapper(StudentMapper.class);
        StudentMapper m2 = session2.getMapper(StudentMapper.class);

        System.out.println(">>> Session1 查询 id=1");
        m1.selectById(1);

        System.out.println("\n>>> Session2 查询 id=1 —— 不同 SqlSession，一级缓存不共享，必须再发 SQL");
        m2.selectById(1);
        System.out.println("m1 == m2 ? " + (m1 == m2 ? "是" : "否"));
        session1.close();
        session2.close();
    }

    @Test
    public void testL1Cache_invalidateByUpdate() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║ 三、一级缓存失效：增删改会清空当前 SqlSession 的一级缓存   ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        SqlSession sqlSession = sqlSessionFactory.openSession();
        StudentMapper mapper = sqlSession.getMapper(StudentMapper.class);

        System.out.println(">>> 1. 先查一次 id=1，进入一级缓存");
        mapper.selectById(1);

        System.out.println("\n>>> 2. 执行 updateById —— 增删改操作会清空一级缓存！");
        Student update = new Student();
        update.setId(1);
        update.setName("Zhang San Updated");
        update.setAge(20);
        update.setEmail("zhangsan@test.com");
        update.setMajor("Computer");
        update.setScore(88.5);
        mapper.updateById(update);

        System.out.println("\n>>> 3. 再查 id=1 —— 一级缓存已被清空，必须重新查数据库");
        mapper.selectById(1);

        sqlSession.rollback();
        sqlSession.close();
    }

    @Test
    public void testL1Cache_clearCache() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║ 四、一级缓存失效：手动 clearCache() / close() / commit() ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        SqlSession sqlSession = sqlSessionFactory.openSession();
        StudentMapper mapper = sqlSession.getMapper(StudentMapper.class);

        System.out.println(">>> 1. 查 id=1");
        mapper.selectById(1);

        System.out.println("\n>>> 2. 手动 sqlSession.clearCache() —— 清空一级缓存");
        sqlSession.clearCache();

        System.out.println("\n>>> 3. 再查 id=1 —— 缓存已清空，重新查库");
        mapper.selectById(1);

        System.out.println("\n>>> 4. 再查 id=1 —— 这次又命中缓存了");
        mapper.selectById(1);

        sqlSession.close();
    }

    // ================================================================
    // 二、二级缓存（Mapper 级别） 多个 SqlSession 共享二级缓存 sessionfactory 级别的缓存
    // ================================================================

    @Test
    public void testL2Cache_basic() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 五、二级缓存：跨 SqlSession 共享（关键：close/commit 才提交）║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> ===== Session1：查询后关闭（数据提交到二级缓存）=====");
        SqlSession session1 = sqlSessionFactory.openSession();
        StudentMapper m1 = session1.getMapper(StudentMapper.class);
        m1.selectById(1);
        System.out.println("    Session1 关闭，缓存数据提交到二级缓存");
        session1.close();//关闭session1，提交一级缓存数据到二级缓存

        System.out.println("\n>>> ===== Session2：相同 Mapper，应该命中二级缓存！=====");
        SqlSession session2 = sqlSessionFactory.openSession();
        StudentMapper m2 = session2.getMapper(StudentMapper.class);
        m2.selectById(1);
        System.out.println("    如果没看到 SQL 日志 → 命中二级缓存 ✅");
        session2.close();
    }

    @Test
    public void testL2Cache_notCommitNoCache() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 六、二级缓存：不 close/commit → 数据不会提交到二级缓存       ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> ===== Session1：查询后不提交，直接丢失 =====\n");
        SqlSession session1 = sqlSessionFactory.openSession();
        StudentMapper m1 = session1.getMapper(StudentMapper.class);
        m1.selectById(1);
        System.out.println("    ⚠️ 注意：这里没有 close() / commit()，一级缓存数据没提交到二级");

        System.out.println("\n>>> ===== Session2：不会命中二级缓存，要重新查库 =====\n");
        SqlSession session2 = sqlSessionFactory.openSession();
        StudentMapper m2 = session2.getMapper(StudentMapper.class);
        m2.selectById(1);
        System.out.println("    Session2 close");
        session2.close();
    //?  m1.selectById(1); 再次执行 ,问 命中的是一级 还是2级缓存
        session1.close();
    }

    @Test
    public void testL2Cache_invalidateByUpdate() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 七、二级缓存失效：增删改操作会清空本 Mapper 的二级缓存        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> 1. Session1 查 id=1 并关闭 → 写入二级缓存");
        SqlSession s1 = sqlSessionFactory.openSession();
        s1.getMapper(StudentMapper.class).selectById(1);
        s1.close();

        System.out.println("\n>>> 2. Session2 查 id=1 → 命中二级缓存 ✅");
        SqlSession s2 = sqlSessionFactory.openSession();
        s2.getMapper(StudentMapper.class).selectById(1);
        s2.close();

        System.out.println("\n>>> 3. Session3 执行 insert → 增删改清空二级缓存！");
        SqlSession s3 = sqlSessionFactory.openSession();
        StudentMapper m3 = s3.getMapper(StudentMapper.class);
        Student newStu = new Student("TempStudent", 18, "temp@test.com", "Temp", 60.0);
        m3.insert(newStu);
        s3.commit();
        s3.close();

        System.out.println("\n>>> 4. Session4 再查 id=1 → 二级缓存已清空，重新查库");
        SqlSession s4 = sqlSessionFactory.openSession();
        s4.getMapper(StudentMapper.class).selectById(1);
        s4.close();

        System.out.println("\n>>> 5. 清理测试数据（删除 TempStudent）");
        SqlSession s5 = sqlSessionFactory.openSession();
        s5.getMapper(StudentMapper.class).deleteById(newStu.getId());
        s5.commit();
        s5.close();
    }

    @Test
    public void testL2Cache_differentMapperIsolation() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 八、二级缓存隔离：不同 Mapper 的二级缓存互不影响             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> 1. 先查询 major=Computer（条件查询有自己的缓存 key）");
        SqlSession s1 = sqlSessionFactory.openSession();
        s1.getMapper(StudentMapper.class).selectByMajor("Computer");
        s1.close();

        System.out.println("\n>>> 2. Session2 查询 selectByMajor 同样条件 → 应该命中二级缓存");
        SqlSession s2 = sqlSessionFactory.openSession();
        s2.getMapper(StudentMapper.class).selectByMajor("Computer");
        s2.close();
    }

    @Test
    public void testL2Cache_useCacheFalse() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 九、useCache=\"false\"：某些查询不放入二级缓存                  ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> selectAll 在 XML 中 useCache=\"false\"");
        SqlSession s1 = sqlSessionFactory.openSession();
        s1.getMapper(StudentMapper.class).selectAll();
        s1.close();

        System.out.println("\n>>> Session2 再 selectAll —— 不走二级缓存，每次都查数据库");
        SqlSession s2 = sqlSessionFactory.openSession();
        s2.getMapper(StudentMapper.class).selectAll();
        s2.close();
    }

    // ================================================================
    // 三、一级 vs 二级 完整对比
    // ================================================================

    @Test
    public void testL1VsL2_overview() {
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║ 十、一级 vs 二级缓存 完整对比                                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║ 阶段 1: Session1 查询 → 一级缓存命中                             ║");
        System.out.println("║ 阶段 2: Session1.close() → 数据提交到二级缓存                    ║");
        System.out.println("║ 阶段 3: Session2 查询 → 一级没命中 → 二级命中 ✅                 ║");
        System.out.println("║ 阶段 4: Session3 增删改 → 一级+二级全部清空                       ║");
        System.out.println("║ 阶段 5: Session4 查询 → 重新查数据库                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");

        System.out.println("──── 阶段 1+2: Session1 查询并关闭 ────");
        SqlSession s1 = sqlSessionFactory.openSession();
        s1.getMapper(StudentMapper.class).selectById(1);
        s1.close();

        System.out.println("\n──── 阶段 3: Session2 命中二级缓存 ────");
        SqlSession s2 = sqlSessionFactory.openSession();
        s2.getMapper(StudentMapper.class).selectById(1);
        s2.close();

        System.out.println("\n──── 阶段 4: Session3 清空缓存 ────");
        SqlSession s3 = sqlSessionFactory.openSession();
        StudentMapper m3 = s3.getMapper(StudentMapper.class);
        Student update = new Student();
        update.setId(5);
        update.setName("Qi Qi Modified");
        update.setAge(20);
        update.setEmail("qianqi@test.com");
        update.setMajor("BigData");
        update.setScore(85.0);
        m3.updateById(update);
        s3.commit();
        s3.close();

        System.out.println("\n──── 阶段 5: Session4 重新查库 ────");
        SqlSession s4 = sqlSessionFactory.openSession();
        StudentMapper m4 = s4.getMapper(StudentMapper.class);
        m4.selectById(1);
        m4.selectById(5);
        s4.close();

        System.out.println("\n──── 恢复数据 ────");
        SqlSession s5 = sqlSessionFactory.openSession();
        StudentMapper m5 = s5.getMapper(StudentMapper.class);
        Student rollback = new Student();
        rollback.setId(5);
        rollback.setName("Qi Qi");
        rollback.setAge(20);
        rollback.setEmail("qianqi@test.com");
        rollback.setMajor("BigData");
        rollback.setScore(85.0);
        m5.updateById(rollback);
        s5.commit();
        s5.close();
    }

    // ================================================================
    // 四、缓存 key 结构 —— 理解为什么不同查询不共享
    // ================================================================

    @Test
    public void testCacheKey() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 十一、缓存 key 由哪些部分组成？                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println("缓存 Key = Mapper ID + SQL 语句 + 参数值 + RowBounds + BoundSql");
        System.out.println("同一个 Mapper，SQL 和参数完全一样 → 同一个 key → 命中缓存\n");

        SqlSession session = sqlSessionFactory.openSession();
        StudentMapper mapper = session.getMapper(StudentMapper.class);

        System.out.println(">>> 查询 id=1");
        mapper.selectById(1);

        System.out.println("\n>>> 再查 id=1 —— key 完全相同 → 命中缓存 ✅");
        mapper.selectById(1);

        System.out.println("\n>>> 查询 id=2 —— 参数不同 → key 不同 → 发 SQL");
        mapper.selectById(2);

        System.out.println("\n>>> 查询 major=Computer —— SQL 不同 → key 不同 → 发 SQL");
        mapper.selectByMajor("Computer");

        System.out.println("\n>>> 再查 major=Computer —— key 相同 → 命中缓存 ✅");
        mapper.selectByMajor("Computer");

        session.close();
    }

    @After
    public void cleanup() {
    }
}