# MyBatis-Plus

> 篇目 5/7 · 上一篇：[MyBatis](03-MyBatis.md) · 下一篇：[SpringMVC](05-SpringMVC.md) · [返回索引](README.md)
> 范围：§15–18（核心组件与注解、逻辑删除、乐观/悲观锁、分页与自动填充）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 15. MP 核心组件与实体注解

**题型**：选择题“mp：四大组件 注解”

**说明**：课件没有写“四大组件”这个术语；**新录音**老师明确举例 `BaseMapper`、`QueryWrapper`，并强调 Lambda。因此按两组口径准备：

- **组件口径（新录音）**：`BaseMapper`、`IService`+`ServiceImpl`、`Wrapper`（`QueryWrapper`/`LambdaQueryWrapper`）、`Page`+分页插件。详见 15.1。
- **注解口径（课件）**：实体五注解 `@TableName`、`@TableId`、`@TableField`、`@TableLogic`、`@Version`。
- **BaseMapper 四方法**：`insert`、`selectById`、`updateById`、`deleteById`。

**考试怎么选**：如果选项是**组件/方法**，按 15.1 的四个组件选；如果选项是**注解**，选 `@TableName` / `@TableId` / `@TableField` / `@TableLogic`（第五个是 `@Version`）。

**定义**

- `BaseMapper<T>`：只要 `interface XxxMapper extends BaseMapper<T>`，不写 SQL、不写 XML，就获得单表 17 个方法（增删改查、批量、分页）。
- `@TableName("表名")`：类名与表名不一致时指定。
- `@TableId(type = IdType.AUTO)`：主键字段与策略（`AUTO` 自增、`ASSIGN_ID` 雪花、`ASSIGN_UUID`、`INPUT`）。
- `@TableField`：列名映射、`updateStrategy`（null 不更新）、`fill`（自动填充）。
- `@TableLogic`：逻辑删除（第 16 节）。
- `@Version`：乐观锁（第 17 节）。
- MP 必须走自己的构建链：`MybatisXMLConfigBuilder` → `MybatisConfiguration` → `MybatisSqlSessionFactoryBuilder`；用原生 `SqlSessionFactoryBuilder` 会 `Invalid bound statement`。

**代码落点 1：实体上的五个注解**

源码：[`Student.java`](<../课程/6/code/chaperMybatisPlus/entity/Student.java#L30-L93>)　**L30–L93**

```java
@TableName("mp_student")  //指定表名 标准的映射关系
@Data //自动添加getter和setter方法
@AllArgsConstructor
@NoArgsConstructor
public class Student implements Serializable { //创建一个模型类

    private static final long serialVersionUID = 1L;

    /**
     * 主键 —— 数据库自增
     * IdType.AUTO：数据库自增（最常用）
     * 其他策略：ASSIGN_ID(雪花算法)、ASSIGN_UUID、INPUT(手动赋值) 等
     */
    @TableId( value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 姓名 —— 普通字段
     * 表字段名默认为 name（驼峰转下划线），若不一致可用 value 属性指定
     */
    @TableField("name")
    private String name;

    private Integer age;

    private String email;

    private String major;

    /**
     * 分数 —— 演示 updateStrategy = NOT_NULL
     * 当 score 为 null 时，UPDATE 语句不会包含该字段（避免把原值覆盖为 null）
     */
    @TableField(updateStrategy = FieldStrategy.NOT_NULL) //字段取值上的约束，当值为null时，不更新该字段
    private Double score;

    /**
     * 乐观锁版本号
     * 更新时 MP 自动追加 WHERE version = 旧值，并 SET version = 旧值+1
     * 配合 MybatisPlusConfig 中的 OptimisticLockerInnerInterceptor 插件生效
     */
    @Version
    private Integer version;

    /**
     * 逻辑删除标记
     * 0 = 未删除，1 = 已删除
     * 删除时执行 UPDATE SET deleted = 1，查询时自动追加 WHERE deleted = 0
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间 —— 自动填充（INSERT 时填充）
     * 填充逻辑在 MyMetaObjectHandler 中实现
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间 —— 自动填充（INSERT 和 UPDATE 时都填充）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
```

**代码落点 2：BaseMapper 零 SQL**

源码：[`StudentMapper.java`](<../课程/6/code/chaperMybatisPlus/mapper/StudentMapper.java#L40-L42>)　**L40–L42**

```java
public interface StudentMapper extends BaseMapper<Student> {
 //创建一个对应Student表的Mapper接口
}
```

**代码落点 3：插件链（分页/防全表/乐观锁）**

源码：[`MybatisPlusConfig.java`](<../课程/6/code/chaperMybatisPlus/config/MybatisPlusConfig.java#L23-L30>)　**L23–L30**

```java
    public static MybatisPlusInterceptor buildInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        //分页插件：必加，否则 selectPage 不生效
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit(500L);
        interceptor.addInnerInterceptor(pagination);
//乐观锁插件
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor()); // 防止全表更新删除
```

源码：[`MybatisPlusConfig.java`](<../课程/6/code/chaperMybatisPlus/config/MybatisPlusConfig.java#L91-L93>)　**L91–L93**

```java
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        return interceptor;
```

**易错点**

- 包名是 `chaperMybatisPlus`（少一个 `t`），照抄项目拼写，别自动“纠正”。
- `@TableLogic` 与 `@Version` 都需要**插件/配置**配合；只加注解不生效。
- `BaseMapper` 只能做**单表**；多表要自己写 XML/注解 SQL。

### 15.1 新录音“四大核心组件” + Lambda 写法（单选第 6 题）

老师新录音明确举例 `BaseMapper`、`QueryWrapper`，并强调 **Lambda 表达式写法**。按“组件”而不是“注解”准备：

| # | 组件 | 作用 | 课程落点 |
|---|---|---|---|
| 1 | `BaseMapper<T>` | 单表 CRUD 17 个方法，不写 SQL/XML | `StudentMapper.java` L40–L42 |
| 2 | `IService<T>` / `ServiceImpl<M,T>` | Service 层 CRUD、批量、`saveOrUpdate` | 课件提到（本项目未单独写 Service） |
| 3 | `Wrapper`（`QueryWrapper` / `LambdaQueryWrapper` / `UpdateWrapper`） | 条件构造器 | `StudentTest.java` L176–L259 |
| 4 | `Page<T>` + `PaginationInnerInterceptor` | 物理分页 | `StudentTest.java` L283–L300；`MybatisPlusConfig.java` L23–L30 |

- 如果题目问“四大组件”而选项是**注解**，改用实体五注解：`@TableName`、`@TableId`、`@TableField`、`@TableLogic`、`@Version`。
- 如果选项混着“BaseMapper、QueryWrapper、Page、IService”，选这四个。

**Lambda 写法（背模板）**

源码：[`StudentTest.java`](<../课程/6/code/src/test/java/com/chaperMybatisPlus/StudentTest.java#L176-L300>)　**L176–L300**

```java
// 1) Lambda 条件查询：用 getter 方法引用，不写数据库列名
LambdaQueryWrapper<Student> qw = new LambdaQueryWrapper<>();
qw.eq(Student::getMajor, "Software")
  .ge(Student::getScore, 80)
  .likeRight(Student::getName, "Li")
  .orderByAsc(Student::getAge);
List<Student> list = studentMapper.selectList(qw);

// 2) Lambda 条件更新
LambdaUpdateWrapper<Student> uw = new LambdaUpdateWrapper<>();
uw.eq(Student::getMajor, "AI").lt(Student::getScore, 90);
studentMapper.update(entity, uw);

// 3) 分页：Page + selectPage + PaginationInnerInterceptor
Page<Student> page = new Page<>(2, 6);
IPage<Student> result = studentMapper.selectPage(page, qw);
```

- `Student::getMajor` 是方法引用：编译期就能检查字段名，避免 `"major"` 写错；`QueryWrapper` 的字符串版写的是**数据库列名**，`LambdaQueryWrapper` 写的是**实体 getter**。
- 常用条件：`eq`、`ne`、`gt`、`ge`、`lt`、`le`、`like`、`likeLeft`、`likeRight`、`in`、`between`、`isNull`、`orderByAsc/Desc`。
- 分页三件套：`Page` 对象 + `selectPage` + `PaginationInnerInterceptor`；缺插件就变内存分页/全量。

---

## 16. 逻辑删除

**题型**：选择题“逻辑删除”

**定义**

- **物理删除**：`DELETE FROM 表 WHERE id=?`，数据真的没了。
- **逻辑删除**：表加标记列（如 `deleted`，0 未删 / 1 已删）；删除时执行 `UPDATE 表 SET deleted=1 WHERE id=?`；查询自动追加 `WHERE deleted=0`。
- MP 做法：实体字段加 `@TableLogic`；`deleteById` 自动改写成 UPDATE，`selectById/selectList/selectCount` 自动过滤已删除数据。
- 好处：可恢复、可审计、不破坏外键；坏处：表会变大、唯一索引要带删除标记、必须记得过滤。

**代码落点：`@TableLogic` 字段与注释**

源码：[`Student.java`](<../课程/6/code/chaperMybatisPlus/entity/Student.java#L74-L80>)　**L74–L80**

```java
    /**
     * 逻辑删除标记
     * 0 = 未删除，1 = 已删除
     * 删除时执行 UPDATE SET deleted = 1，查询时自动追加 WHERE deleted = 0
     */
    @TableLogic
    private Integer deleted;
```

**得分点**

- 写清“**删改写、查加条件**”：`deleteById` → `UPDATE ... SET deleted=1`；`select` → 自动加 `WHERE deleted=0`。
- 需要真删时：自定义 SQL 或去掉 `@TableLogic`。

---

## 17. 乐观锁 / 悲观锁

**题型**：填空题“mp 乐观/悲观锁”

**定义**

| | 悲观锁 | 乐观锁 |
|---|---|---|
| 思想 | 先锁住再操作，认为冲突**一定**发生 | 先操作再校验，认为冲突**很少** |
| 数据库实现 | `SELECT ... FOR UPDATE` | `version` 字段 + `WHERE version=旧值` |
| MP 对应 | 手动写 `FOR UPDATE`（**无插件**） | `@Version` + `OptimisticLockerInnerInterceptor` |
| 并发 | 低（锁等待） | 高（无锁） |
| 场景 | 写多、冲突频繁、资金 | 读多写少、偶尔冲突 |

**乐观锁流程**：查数据拿到 `version=1` → 改内存对象 → 更新时插件改写成 `SET ..., version=version+1 WHERE id=? AND version=1` → 匹配到则成功；匹配不到 `rows=0`，业务重试或报错。

**代码落点 1：`@Version` 字段**

源码：[`Student.java`](<../课程/6/code/chaperMybatisPlus/entity/Student.java#L66-L72>)　**L66–L72**

```java
    /**
     * 乐观锁版本号
     * 更新时 MP 自动追加 WHERE version = 旧值，并 SET version = 旧值+1
     * 配合 MybatisPlusConfig 中的 OptimisticLockerInnerInterceptor 插件生效
     */
    @Version
    private Integer version;
```

**代码落点 2：插件注册 + 两种锁的对照注释（课件原话）**

源码：[`MybatisPlusConfig.java`](<../课程/6/code/chaperMybatisPlus/config/MybatisPlusConfig.java#L40-L91>)　**L40–L91**

```java
        // 【锁的两大流派对比】
        //
        //   ┌──────────────┬───────────────────────────┬──────────────────────┐
        //   │              │  悲观锁 Pessimistic Lock   │ 乐观锁 Optimistic Lock│
        //   ├──────────────┼───────────────────────────┼──────────────────────┤
        //   │ 核心思想     │ 先锁住再操作，冲突必发生   │ 先操作再校验，冲突少 │
        //   │ 数据库实现   │ SELECT ... FOR UPDATE     │ version 字段 + WHERE │
        //   │ MP 中对应    │ 手动加 FOR UPDATE        │ @Version + 本插件     │
        //   │ 并发吞吐     │ 低（锁等待）               │ 高（无锁）           │
        //   │ 适用场景     │ 写多、冲突频繁、资金操作   │ 读多写少、偶尔冲突   │
        //   └──────────────┴───────────────────────────┴──────────────────────┘
        //
        // 【乐观锁工作流程（本项目实际使用的方式）】
        //
        //   ① SELECT 读取数据时，拿到 version = 1
        //   ② 业务层修改对象（内存中）
        //   ③ UPDATE 时，OptimisticLockerInnerInterceptor 自动改写 SQL：
        //
        //        你写的：UPDATE student SET score=66 WHERE id=3
        //        插件改：UPDATE student SET score=66, version=version+1
        //                               WHERE id=3 AND version=1
        //
        //   ④ WHERE version=1 匹配到 → 更新成功，version 自动 +1
        //      匹配不到（被别人抢先改过了） → rows=0，业务层自行重试/报错
        //
        // 【本项目中的完整配置链】
        //
        //   DB 表： student 表必须有 version 列（INT，默认值 0）
        //   实体类：@Version  private Integer version;        ← 见 Student.java:70
        //   插件：  下一行 ↓
        //   业务层：updateById(student) 即可，无需手动管理 version
        //
        // 【冲突时怎么办？】rows=0 说明乐观锁冲突，典型处理方式：
        //
        //   // 方案一：简单重试（适合冲突极少的场景）
        //   for (int i = 0; i < 3; i++) {
        //       Student s = studentMapper.selectById(id);
        //       s.setScore(newScore);
        //       if (studentMapper.updateById(s) > 0) break;
        //   }
        //
        //   // 方案二：抛异常让上层决定（推荐）
        //   if (studentMapper.updateById(s) == 0) {
        //       throw new RuntimeException("数据已被他人修改，请刷新后重试");
        //   }
        //
        // 【悲观锁简单对比（本项目未启用，了解即可）】
        //   // 写法：加 FOR UPDATE 锁住行直到事务结束
        //   SELECT * FROM student WHERE id = 3 FOR UPDATE
        //   // 其他线程必须等你 COMMIT/ROLLBACK 后才能读这行
        //   // 代价：长事务 + 锁等待，吞吐量下降
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
```

**易错点**

- 乐观锁必须**先查后改**（要带旧 `version`）；直接 `new Student()` 只设 id 和 version 会更新 0 行。
- 悲观锁 `FOR UPDATE` 必须在**事务内**，否则锁立刻释放；长事务会拖垮吞吐。
- `@Version` 只对 `updateById` / `update(entity, wrapper)` 生效，自己写的 SQL 不管。

### 🧩 17.1 填空：乐观锁/悲观锁插件声明（拼写不能错）

**乐观锁三件套**：

```java
// 1. 实体字段
@Version
private Integer version;

// 2. 插件注册
MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

// 3. 业务：先查后改，updateById 自动带 version 条件
Student s = studentMapper.selectById(3L);
s.setScore(66.0);
studentMapper.updateById(s);
```

- 拼写：`OptimisticLockerInnerInterceptor`（Optimistic + Locker + Inner + Interceptor），不是 `OptimisticLockInterceptor`。
- 悲观锁没有 MP 插件：手写 `SELECT ... FROM student WHERE id = #{id} FOR UPDATE`，且必须在事务里。

---

## 18. 分页与自动填充（MP 的另两个“组件”）

**题型**：选择题/填空题中与“mp 四大组件”同题出现

**定义**

- **分页**：`Page<T> page = new Page<>(页码, 每页条数)` → `mapper.selectPage(page, wrapper)` → `IPage` 回填 `total/pages/current/size/records`。必须注册 `PaginationInnerInterceptor`，否则不分页（内存分页/全量）。
- **自动填充**：实体字段标 `@TableField(fill = FieldFill.INSERT / INSERT_UPDATE)`；处理器实现 `MetaObjectHandler`，在 `insertFill/updateFill` 里 `strictInsertFill`（null 才填）或 `setFieldValByName`（强制覆盖）。处理器挂在 `GlobalConfig` 上，**不是** `InnerInterceptor`。

**代码落点 1：分页插件**

见第 15 节 [`MybatisPlusConfig.java`](<../课程/6/code/chaperMybatisPlus/config/MybatisPlusConfig.java#L23-L30>) L23–L30（`PaginationInnerInterceptor(DbType.MYSQL)` + `setMaxLimit(500)`）。

**代码落点 2：自动填充处理器**

源码：[`MyMetaObjectHandler.java`](<../课程/6/code/chaperMybatisPlus/config/MyMetaObjectHandler.java#L21-L46>)　**L21–L46**

```java
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();

        /**
         * strictInsertFill —— 严格填充
         *   只有当字段为 null 时才填充（不会覆盖手动设置的值）
         *
         * setFieldValByName —— 强制填充
         *   不管字段是否已有值，都会覆盖
         *
         * 推荐用 strictInsertFill，更安全
         */
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        /**
         * INSERT_UPDATE 类型的字段，在 UPDATE 时也会走这里
         */
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
```

**代码落点 3：填充注解字段**

见第 15 节 [`Student.java`](<../课程/6/code/chaperMybatisPlus/entity/Student.java#L82-L93>) L82–L93（`@TableField(fill=...)`，不重复贴）。

**得分点**

- 分页三件套：`Page` 对象 + `selectPage` + `PaginationInnerInterceptor`。
- 自动填充四件套：`@TableField(fill)` + `MetaObjectHandler` + `GlobalConfig` 注册 + `strictInsertFill`。

---

> 上一篇：[MyBatis](03-MyBatis.md) · 下一篇：[SpringMVC](05-SpringMVC.md) · [返回索引](README.md)
