# SSM 整合与简答改错

> 篇目 7/7 · 上一篇：[SpringMVC](05-SpringMVC.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
> 范围：§25–26（三层整合与父子容器、简答改错模板）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 25. SSM 三层整合（父子容器 + 四件套）

**题型**：综合/简答（SSM 整合）

**定义**

- 三层：表现层 Controller → 业务层 Service（`@Transactional`）→ 持久层 Mapper（接口 + XML）→ 数据库。
- **整合四件套**（父容器 `applicationContext.xml`）：
  1. `DataSource`（HikariCP 连接池）。
  2. `SqlSessionFactoryBean`（把 MyBatis 工厂交给 Spring；替代 `mybatis-config.xml`）。
  3. `MapperScannerConfigurer`（扫 Mapper 接口，生成 JDK 动态代理 Bean，无需实现类）。
  4. `DataSourceTransactionManager` + `<tx:annotation-driven/>`（支撑 `@Transactional`）。
- **父子容器**：
  - 父容器：`ContextLoaderListener` 加载 `applicationContext.xml`，管 Service/Mapper/事务/数据源，全局唯一。
  - 子容器：每个 `DispatcherServlet` 加载自己的 `spring-mvc.xml`，管 Controller/视图解析器/拦截器。
  - **可见性单向**：子能看到父（Controller 注入 Service）；父看不到子。
  - **两个坑**：父子都扫同一个包 → Service 两份，事务可能失效；Service 注入 Controller → 启动报 `NoSuchBeanDefinitionException`。

**代码落点 1：父容器四件套**

源码：[`applicationContext.xml`](<../课程/11/code/ssm/src/main/resources/ssm/applicationContext.xml#L28-L65>)　**L28–L65**

```xml
    <!-- 数据库连接参数（与 Spring/dao 模块共用同一份 db.properties） -->
    <context:property-placeholder location="classpath:common/db.properties"/>

    <!-- Service 层扫描：Controller 留给子容器（ssm/spring-mvc.xml）扫 -->
    <context:component-scan base-package="com.ssm.service"/>

    <!-- ① 连接池 -->
    <bean id="dataSource" class="com.zaxxer.hikari.HikariDataSource">
        <property name="driverClassName" value="${jdbc.driver}"/>
        <property name="jdbcUrl" value="${jdbc.url}"/>
        <property name="username" value="${jdbc.username}"/>
        <property name="password" value="${jdbc.password}"/>
        <property name="maximumPoolSize" value="10"/>
        <property name="minimumIdle" value="5"/>
    </bean>

    <!-- ② MyBatis 核心工厂：不再手写 SqlSessionFactoryBuilder.build()，
            Spring 启动时自动构建；mapperLocations 指向本模块的 SQL 文件 -->
    <bean id="sqlSessionFactory" class="org.mybatis.spring.SqlSessionFactoryBean">
        <property name="dataSource" ref="dataSource"/>
        <property name="mapperLocations" value="classpath:ssm/mapper/*.xml"/>
        <property name="typeAliasesPackage" value="com.ssm.entity"/>
    </bean>

    <!-- ③ Mapper 扫描：com.ssm.mapper 下每个接口 → 一个代理 Bean（无需实现类） -->
    <bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">
        <property name="basePackage" value="com.ssm.mapper"/>
        <property name="sqlSessionFactoryBeanName" value="sqlSessionFactory"/>
    </bean>

    <!-- ④ 事务：Spring 事务管理器接管 MyBatis（本质是接管 SqlSession 的提交/回滚） -->
    <bean id="transactionManager"
          class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
        <property name="dataSource" ref="dataSource"/>
    </bean>

    <!-- 开启 @Transactional 注解事务（对比 Spring/dao 模块的 XML 式 tx:advice） -->
    <tx:annotation-driven transaction-manager="transactionManager"/>
```

**代码落点 2：子容器只扫 Controller + 视图解析器**

源码：[`spring-mvc.xml`](<../课程/11/code/ssm/src/main/resources/ssm/spring-mvc.xml#L28-L35>)　**L28–L35**

```xml
    <mvc:annotation-driven/>

    <context:component-scan base-package="com.ssm.controller"/>

    <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix" value="/WEB-INF/views/"/>
        <property name="suffix" value=".jsp"/>
    </bean>
```

**代码落点 3：父容器由监听器启动**

源码：[`web.xml`](<../课程/11/code/ssm/src/main/webapp/WEB-INF/web.xml#L19-L25>)　**L19–L25**

```xml
    <context-param>
        <param-name>contextConfigLocation</param-name>
        <param-value>classpath:ssm/applicationContext.xml</param-value>
    </context-param>
    <listener>
        <listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
    </listener>
```

**代码落点 4：持久层 namespace = 接口全限定名（铁律）**

源码：[`StudentMapper.xml`](<../课程/11/code/ssm/src/main/resources/ssm/mapper/StudentMapper.xml#L15-L41>)　**L15–L41**

```xml
<mapper namespace="com.ssm.mapper.StudentMapper">

    <!-- 驼峰映射：数据库下划线列 ↔ 实体驼峰属性 -->
    <resultMap id="StudentMap" type="com.ssm.entity.Student">
        <id     property="id"    column="id"/>
        <result property="name"  column="name"/>
        <result property="age"   column="age"/>
        <result property="email" column="email"/>
        <result property="major" column="major"/>
        <result property="score" column="score"/>
    </resultMap>

    <select id="selectAll" resultMap="StudentMap">
        SELECT id, name, age, email, major, score FROM student ORDER BY id
    </select>

    <select id="selectById" parameterType="int" resultMap="StudentMap">
        SELECT id, name, age, email, major, score FROM student WHERE id = #{id}
    </select>

    <!-- useGeneratedKeys：自增主键回填到实体的 id 属性（keyProperty） -->
    <insert id="insert" parameterType="com.ssm.entity.Student"
            useGeneratedKeys="true" keyProperty="id">
        INSERT INTO student(name, age, email, major, score)
        VALUES(#{name}, #{age}, #{email}, #{major}, #{score})
    </insert>

```

**代码落点 5：Controller 构造器注入 Service（子取父）**

源码：[`StudentController.java`](<../课程/11/code/ssm/src/main/java/com/ssm/controller/StudentController.java#L26-L35>)　**L26–L35**

```java
@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
```

**得分点**

- 背“四件套 + 父子容器 + 单向可见”。
- 事务生效链：`@Transactional` → 事务代理 → `DataSourceTransactionManager` → 同一个 `Connection` 绑到 ThreadLocal。
- XML 的 `namespace` 必须等于接口全限定名，`id` 必须等于方法名，否则 `Invalid bound statement (not found)`。

---

## 📝 26. 简答第 1 题：MyBatis 源码改错（resultMap 一对多 / 防 SQL 注入，二选一）

**题型**：简答第 1 题二选一——resultMap 一对多，或防 SQL 注入（给一段有错的源码让你改）。第 2 题是 `AccountService` 转账（为什么回滚/怎么触发），在 [02-Spring-AOP与事务.md](02-Spring-AOP与事务.md#L385-L531) §8 里，本文不重复。

### 26.1 resultMap 一对多（EmpMapper）

**正确模板**（课程 `Chapter05DeptMapper.xml` L8–L36）：

```xml
<resultMap id="deptWithEmpsMap" type="com.entity.Dept">
    <id property="deptno" column="deptno"/>
    <result property="dname" column="dname"/>
    <result property="loc" column="loc"/>

    <collection property="emps" ofType="com.entity.Emp">
        <id property="empno" column="empno"/>
        <result property="ename" column="ename"/>
        <result property="deptno" column="emp_deptno"/>
    </collection>
</resultMap>

<select id="one2manyByXml" parameterType="int" resultMap="deptWithEmpsMap">
    SELECT d.deptno, d.dname, d.loc,
           e.empno, e.ename, e.deptno AS emp_deptno
    FROM dept d
    LEFT JOIN emp e ON d.deptno = e.deptno
    WHERE d.deptno = #{deptno}
    ORDER BY e.empno
</select>
```

**高频错误（看到就改）**：

| 错误 | 正确 | 原因 |
|---|---|---|
| 用 `<association>` 映射 `List<Emp>` | 用 `<collection>` | 一个对象 vs 一个集合 |
| `<collection javaType="Emp">` | `<collection ofType="Emp">` | `javaType` 是属性类型，`ofType` 是集合元素类型 |
| `SELECT *` 两个表都有 `deptno` | `e.deptno AS emp_deptno` | 同名列被覆盖，映射串列 |
| 同时写 `resultType` 和 `resultMap` | 只保留 `resultMap` | 二者互斥 |
| `namespace`/`id` 与方法名不一致 | 对齐接口全限定名/方法名 | `Invalid bound statement` |
| 只查主表不 JOIN | `LEFT JOIN emp` | 一对多需要从表数据 |

### 26.2 防 SQL 注入（`${}` → `#{}`）

**错误代码**：

```xml
<select id="findByUsername" resultType="com.entity.User">
    SELECT * FROM user WHERE username LIKE '%${username}%'
</select>
```

**改法**：

```xml
<select id="findByUsername" resultType="com.entity.User">
    SELECT * FROM user WHERE username LIKE CONCAT('%', #{username}, '%')
</select>
```

**说明原因**：

- `${}` 是字符串直接拼接，用户输入 `' OR 1=1 --` 会改变 SQL 语义。
- `#{}` 生成 `?` 占位符，用 `PreparedStatement` 设参，参数只当值，不当 SQL。
- 表名/列名/`ORDER BY` 不能用 `?` 的位置，如果必须动态，用**白名单**校验，不能直接拼用户输入。
- 注解版同理：`@Select("... LIKE '%${value}%'")` → `@Select("... LIKE CONCAT('%', #{value}, '%')")`。

### 26.3 答题格式（4 步拿满）

1. **指出错误**：第几行/哪个标签/哪个注解错了。
2. **说明原因**：为什么错（类型不匹配、注入风险、事务失效……）。
3. **给出改法**：贴改正后的关键代码，不必重抄全文。
4. **验证**：说清怎么证明改对了（日志 `Preparing/Parameters`、JUnit 断言、接口返回、断点）。

---

> 上一篇：[SpringMVC](05-SpringMVC.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
