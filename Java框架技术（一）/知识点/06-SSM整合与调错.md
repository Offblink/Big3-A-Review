# SSM 整合与调错

> 篇目 7/8 · 上一篇：[SpringMVC](05-SpringMVC.md) · 下一篇：[考试专项：AI 规范与简答改错](07-考试专项-AI规范与改错.md) · [返回索引](README.md)
> 范围：§25–26（三层整合与父子容器、调 bug 方法与高频错误）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 25. SSM 三层整合（父子容器 + 四件套）

**题型**：综合/简答；也是“调 bug”题的背景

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

## 26. 简答“调 bug”：方法 + 高频错误对照

**题型**：简答题“调 bug”

**答题框架（4 步，老师要的是过程不是背答案）**

1. **看现象/日志**：先定位第一处异常（`Caused by`），不要从最后一屏开始猜。
2. **缩范围**：二分注释/最小复现；确认是配置、映射、参数还是事务问题。
3. **验证假设**：改一个变量、跑一次；用日志（`Preparing/Parameters`）证明 SQL 是否发出、参数是什么。
4. **回归**：修复后重跑同类用例，确认没有把别的功能带崩。

**高频 bug 对照表（都来自课件“常见坑”）**

| 现象 | 根因 | 修复 | 课程证据 |
|---|---|---|---|
| `Invalid bound statement (not found)` | XML `namespace` ≠ 接口全限定名，或 `id` ≠ 方法名；Mapper 没注册 | 对齐 namespace/id；`<mapper resource>` 或 `<package>` 注册 | 第 25 节 L15；第 9 节 `<mappers>` |
| 查询结果字段全是 `null` | 列名与属性名不一致，没开驼峰/没起别名 | `mapUnderscoreToCamelCase=true` 或 SQL 别名或 `resultMap` | 第 11 节 |
| 参数绑定报错/取不到 | 多参数没 `@Param`；`${}` 没加引号；`@RequestParam` 必传缺参 | 加 `@Param`、改 `#{}`、`required=false` | 第 10、21 节 |
| 事务不回滚 | 异常被 catch；受检异常；同类自调用；父子容器重复扫描 | 继续抛/`rollbackFor`/走代理/只扫 controller | 第 7、25 节 |
| 拦截器不生效 | 没注册；mapping 写错；类没被扫描 | `<mvc:interceptors>` + 正确 path | 第 23 节 |
| 全局异常不生效 | `@ControllerAdvice` 类没被组件扫描 | 加 `<context:component-scan>` | 第 24 节；`springmvc-servlet.xml` L44 |
| 返回 JSON 500/乱码 | 缺 Jackson；没 `@ResponseBody`；转换器 ISO-8859-1 | 加依赖/注解/UTF-8 转换器 | 第 20 节 |
| 逻辑删除“删了还能查到” | 只加字段没加 `@TableLogic`；自定义 SQL 没过 MP | 加注解；自定义 SQL 手动过滤 | 第 16 节 |
| 乐观锁更新 0 行 | 没带旧 `version`；没注册插件 | 先查后改；注册 `OptimisticLockerInnerInterceptor` | 第 17 节 |
| 二级缓存不命中 | 没 `<cache/>`；实体没序列化；没 `close/commit` | 四个前提逐条查 | 第 14 节 |

**得分点**

- 简答不要只写“加日志”。按“**现象 → 定位 → 假设 → 验证 → 回归**”写，并给一个具体例子（如 `Invalid bound statement` 查 namespace）。
- 能说出“用日志看 `Preparing/Parameters` 判断 SQL 是否发出”，比空谈“调试”高分。

---

> 上一篇：[SpringMVC](05-SpringMVC.md) · 下一篇：[考试专项：AI 规范与简答改错](07-考试专项-AI规范与改错.md) · [返回索引](README.md)
