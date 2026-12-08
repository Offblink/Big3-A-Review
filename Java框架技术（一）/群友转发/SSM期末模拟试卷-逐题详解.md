# SSM 期末模拟试卷 · 逐题详解

> 配套文件：`SSM期末模拟试卷（含答案与解析）.md`（同目录）。题干、答案与分值以原卷为准，本文件只回答「为什么对、为什么错」，单选与多选的每个选项都单独拆开。
>
> 卷面：单选 10×2 + 多选 10×2 + 填空 10×2 + 判断 10×2 + 简答改错 2×10 = 100 分；加练题不计入总分。

## 答案速查

| 题号 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|
| 一、单选 | B | C | D | B | C | C | B | A | B | C |
| 二、多选 | ABCD | ABC | ABC | ABC | ABCD | ABCD | ABC | ABC | ABCD | ABCD |
| 四、判断 | × | √ | × | √ | × | × | √ | √ | √ | × |

填空题逐题见第三部分。

## 一、单项选择题（每题 2 分，共 20 分）

### 1. 标识业务逻辑层的注解（答案 **B**）

- **A. @Repository** ✗ 标识持久层（DAO）组件。它还有一个附加职责：开启持久层异常转译，把各数据库厂商的异常包装成 Spring 的 `DataAccessException`。
- **B. @Service** ✓ 标识业务逻辑层组件。语义上就是「这是一个业务类」，本质仍是 `@Component`。
- **C. @Controller** ✗ 标识控制层（Web 层），负责接收请求、返回视图或响应。
- **D. @Transactional** ✗ 它不是组件注解，只声明事务边界，本身不会把类注册成 Bean。

补充：`@Service`、`@Repository`、`@Controller` 都带 `@Component` 元注解，扫描注册机制相同，区别只在语义（以及 `@Repository` 的异常转译）。

### 2. 依赖注入的说法，选错误的（答案 **C**）

- **A.** ✓ 正确。DI 是 IoC 思想的具体实现：对象的创建与装配交给容器，调用者不再自己控制。
- **B.** ✓ 正确。依赖从外部注入，可以替换实现、可以注入 mock，耦合度低、可测试性高。
- **C.** ✗ **错误项**，恰好说反了。DI 的目的就是让调用者**不要**自己 `new` 依赖对象。
- **D.** ✓ 正确。常见三种：构造方法注入、Setter 注入、注解字段注入（`@Autowired` 标在字段上）。

### 3. 类似 finally 的通知（答案 **D**）

- **A. @Before** ✗ 在目标方法**之前**执行。
- **B. @AfterReturning** ✗ 只在目标方法**正常返回**后执行，抛异常就不执行。
- **C. @AfterThrowing** ✗ 只在目标方法**抛异常**时执行。
- **D. @After** ✓ 最终通知，无论正常返回还是抛异常都会执行，语义等价于 `finally`。

补充：同一个切面内的执行顺序是 `@Around 进入 → @Before → 目标方法 → @AfterReturning 或 @AfterThrowing → @After → @Around 退出`。跨切面时才由 `@Order` 决定谁在外层。

### 4. 检查型异常也要回滚（答案 **B**）

- **A. readOnly = true** ✗ 只读事务，只是给驱动/数据库的优化提示（例如 Oracle 少分配 undo），与「异常时是否回滚」无关。
- **B. rollbackFor = Exception.class** ✓ 显式指定哪些异常触发回滚，`Exception` 覆盖了检查型异常（如 `IOException`）。
- **C. noRollbackFor = Exception.class** ✗ 方向相反：指定这些异常**不回滚**。
- **D. propagation = SUPPORTS** ✗ 这是传播行为：有事务就加入，没有就以非事务方式执行，与回滚规则无关。

补充：Spring 默认只对 `RuntimeException` 和 `Error` 回滚；`rollbackFor` 可以写多个类，也可以用 `rollbackForClassName` 写字符串。

### 5. `#{}` 与 `${}`（答案 **C**）

- **A.** ✗ 说反了：`#{}` 是预编译占位符，不是字符串拼接。
- **B.** ✗ 也说反了：`${}` 才是直接拼接，正是注入风险的来源。
- **C.** ✓ `#{}` 会被解析成 `?` 占位符，由 `PreparedStatement` 设参并走类型处理器，参数只当值、不当 SQL 片段，因此能防注入。
- **D.** ✗ 两者的底层执行方式完全不同：`#{}` 是 `PreparedStatement` 设参，`${}` 是拼进 SQL 字符串后交给 `Statement` 执行。

补充：`${}` 并非一无是处，动态表名、动态列名、`ORDER BY` 字段这类**不能**用占位符的位置才用它，且必须做白名单校验。

### 6. 支持方法引用的条件构造器（答案 **C**）

- **A. QueryWrapper** ✗ 也能做条件查询，但列名要写字符串（`"username"`），拼错只有运行期才暴露。
- **B. UpdateWrapper** ✗ 面向 UPDATE 的 `set` 与条件拼接，不是题目问的查询构造器。
- **C. LambdaQueryWrapper** ✓ 用 `User::getUsername` 这种方法引用指定列，列名由实体元数据解析，编译期就能发现字段名写错。
- **D. BaseMapper** ✗ 它是 Mapper 接口，提供 `selectById`、`selectList` 等 CRUD 方法，本身不是条件构造器。

补充：`LambdaQueryWrapper` 也能用于 update/delete 的 where 条件；只做 update 的 `set` 时用 `LambdaUpdateWrapper`。

### 7. 逻辑删除与乐观锁注解（答案 **B**）

- **A. @TableId 和 @TableField** ✗ `@TableId` 标主键，`@TableField` 标普通字段（填充、存在性等）。
- **B. @TableLogic 和 @Version** ✓ `@TableLogic` 标逻辑删除字段，`@Version` 标乐观锁版本号字段。
- **C. @TableName 和 @Version** ✗ `@TableName` 标表名。
- **D. @Version 和 @TableLogic** ✗ 顺序反了，题目问的是「逻辑删除、版本号」这个顺序。

补充：`@TableLogic` 生效后 `deleteById()` 底层是 `UPDATE ... SET deleted = 1`；`@Version` 还要注册乐观锁插件，并在更新前先查出带版本号的对象。

### 8. Spring MVC 核心组件执行顺序（答案 **A**）

- **A.** ✓ 顺序正确：`DispatcherServlet → HandlerMapping → HandlerAdapter → ViewResolver`（省略了中间的 Controller 调用与最终渲染）。
- **B.** ✗ `DispatcherServlet` 是前端控制器，必须在最前面，不可能排在 `HandlerMapping` 后面。
- **C.** ✗ 视图解析发生在处理器执行**之后**，不可能在 `HandlerMapping` 之前。
- **D.** ✗ `HandlerAdapter` 负责调用处理器，不可能最先执行。

补充：完整链路是 `DispatcherServlet → HandlerMapping → HandlerAdapter → Controller → postHandle → ViewResolver → 渲染 → afterCompletion`。

### 9. 两个拦截器的执行顺序（答案 **B**）

- **A.** ✗ 把 `postHandle` 和 `afterCompletion` 当成了正序；它们实际是逆序（栈式，先进后出）。
- **B.** ✓ `pre1 → pre2 → Controller → post2 → post1 → after2 → after1`。
- **C.** ✗ 顺序完全混乱，`post1/after1` 不可能在 `Controller` 之前。
- **D.** ✗ `preHandle` 按注册顺序正序执行，`pre2` 不可能先于 `pre1`。

补充：`afterCompletion` 只对 `preHandle` 返回过 `true` 的拦截器执行——谁放行谁收尾；某个拦截器返回 `false` 时，后面的 `preHandle`、Controller、所有 `postHandle` 都不执行。

### 10. AI 辅助开发的工程规范（答案 **C**）

- **A.** ✗ 把生产库密码、私钥贴给 AI，属于直接泄密。
- **B.** ✗ 不读代码、只要不报红就合并，等于把质量责任交给工具。
- **C.** ✓ 人工审查 + 逻辑核对 + 单元测试验证后再提交，这是唯一符合工程规范的做法。
- **D.** ✗ 隐瞒隐患、把责任推给 AI，既不合规也不现实。

补充：AI 生成的代码应当作「外部提交」对待——审查、测试、许可证检查、密钥隔离，一个都不能省。

## 二、多项选择题（每题 2 分，共 20 分）

### 1. Bean 的创建与生命周期（答案 **ABCD**）

- **A.** ✓ 容器第一步就是实例化：通过构造方法（或工厂方法）创建对象。
- **B.** ✓ 属性注入发生在实例化之后（`populateBean` 阶段），顺序是「先造壳、再填属性」。
- **C.** ✓ `@PostConstruct` 在属性注入完成后执行，属于初始化阶段。
- **D.** ✓ 单例 Bean 在容器正常关闭时调用 `@PreDestroy`。

补充：完整七段——实例化 → 依赖注入 → Aware 回调 → 初始化前（BPP before）→ 初始化（`@PostConstruct` → `afterPropertiesSet` → `init-method`）→ 初始化后（BPP after）→ 使用/销毁。

### 2. `@Autowired`、`@Qualifier`、`@Resource`（答案 **ABC**）

- **A.** ✓ `@Autowired` 是 Spring 的注解，默认按类型（byType）装配。
- **B.** ✓ `@Qualifier` 常与 `@Autowired` 配合，按名称（byName）在多个同类型候选中指定一个。
- **C.** ✓ `@Resource` 是 JSR-250 规范，默认优先按名称装配，找不到再按类型。
- **D.** ✗ 两处都错：`@Autowired` 默认按**类型**；它不仅可以和 `@Qualifier` 同时使用，实战里还经常这么用。

补充：同类型多候选时，解析顺序大致是 `@Qualifier` > `@Primary` > 字段名匹配；`@Autowired(required = false)` 表示找不到就注入 null。

### 3. AOP 注解的书写位置（答案 **ABC**）

- **A.** ✓ `@Aspect` 标在切面类上；通常还要 `@Component`（或 XML 声明成 Bean），否则容器不知道有这个切面。
- **B.** ✓ `@Pointcut` 标在一个空方法上，方法体为空，只是给切点表达式起个名字供复用。
- **C.** ✓ `@Before`、`@Around` 等通知注解标在切面的方法上，用 `value`/`pointcut` 绑定切点。
- **D.** ✗ `@Aspect` 标在**切面类**上，不是目标业务方法；标错位置切面不生效。

### 4. 类上与方法上的 `@Transactional`（答案 **ABC**）

- **A.** ✓ 标在类上时，对该类中所有可被代理拦截的 public 方法生效。
- **B.** ✓ 标在方法上时，只对当前方法生效。
- **C.** ✓ 类和方法同时标注时，方法级配置优先（属性合并时方法覆盖类）。
- **D.** ✗ `private` 方法不会被 JDK 动态代理或 CGLIB 代理增强，事务不生效；`final`、`static` 方法同理。

补充：同类内部 `this.methodB()` 自调用也不走代理，事务同样失效——这是本卷第 10 道判断题的考点。

### 5. 请求参数绑定（答案 **ABCD**）

- **A.** ✓ `@PathVariable` 取 URL 模板里的 `{id}` 这类占位符参数。
- **B.** ✓ `@RequestParam` 绑定查询参数/表单参数，支持 `defaultValue`、`required`。
- **C.** ✓ `@RequestBody` 通过 `HttpMessageConverter` 把请求体 JSON 反序列化成 Java 对象。
- **D.** ✓ 形参是 POJO 时，请求参数名与属性名一致即可自动封装（WebDataBinder 完成绑定）。

补充：`@RequestParam Map<String, String>` 可以一次收全部参数；多值参数用 `MultiValueMap`；`@ModelAttribute` 也是 POJO 绑定的常见写法。

### 6. MyBatis 动态 SQL 标签（答案 **ABCD**）

- **A.** ✓ `<if test="...">` 按条件决定是否拼接片段。
- **B.** ✓ `<where>` 自动补 `WHERE`，并去掉开头多余的 `AND`/`OR`。
- **C.** ✓ `<set>` 用于 UPDATE，自动补 `SET` 并去掉末尾多余逗号。
- **D.** ✓ `<choose>` + `<when>` + `<otherwise>` 实现多分支（类似 switch），只命中第一个满足条件的分支。

补充：`<where>`、`<set>` 的底层都是 `<trim>`；`<foreach>` 负责遍历集合（IN 条件、批量插入），不在本题四个选项里。

### 7. 静态资源放行与视图解析（答案 **ABC**）

- **A.** ✓ `DispatcherServlet` 映射为 `/` 会覆盖容器默认 Servlet，CSS/JS/图片请求也被它接管，必须配置静态资源放行。
- **B.** ✓ `InternalResourceViewResolver` 用 `prefix + 逻辑视图名 + suffix` 拼出物理视图路径。
- **C.** ✓ XML 的 `<mvc:resources>` 或 Java 配置重写 `addResourceHandlers()` 都能映射静态资源目录。
- **D.** ✗ 视图解析器的前后缀只负责「逻辑视图名 → 物理视图」，和静态资源放行是两套独立配置。

### 8. Bean 的作用域（答案 **ABC**）

- **A.** ✓ `singleton` 是默认作用域，容器里只有一个共享实例。
- **B.** ✓ `prototype` 每次 `getBean()` 都创建新实例。
- **C.** ✓ Web 环境下还有 `request`、`session`、`application`（以及 `websocket`）等作用域。
- **D.** ✗ 容器只负责创建 prototype Bean，不跟踪、不销毁，容器关闭时不会调用它的销毁方法。

补充：prototype Bean 注入到 singleton Bean 里时只注入一次，之后单例一直持有同一个对象，实际效果仍像单例。

### 9. 一级缓存与二级缓存（答案 **ABCD**）

- **A.** ✓ 一级缓存是 `SqlSession` 级别，默认开启。
- **B.** ✓ 执行 insert/update/delete（默认 `flushCache=true`）、调用 `clearCache()` 或 `commit()` 都会清空一级缓存。
- **C.** ✓ 二级缓存是 Mapper（namespace）级别，跨 `SqlSession` 共享，默认关闭，需要 `<cache/>` 或 `@CacheNamespace` 显式开启。
- **D.** ✓ 开启二级缓存后，同一 namespace 下的增删改会刷新该 namespace 的二级缓存。

补充：在 Spring 集成下，一级缓存是否真能命中，取决于多次 Mapper 调用是否落在同一个 `SqlSession`——同一事务内共享，非事务的每次调用可能各拿各的。

### 10. 拦截器参数与数据传递（答案 **ABCD**）

- **A.** ✓ 三个方法的签名都带 `Object handler` 参数：`preHandle(request, response, handler)`、`postHandle(request, response, handler, modelAndView)`、`afterCompletion(request, response, handler, ex)`。
- **B.** ✓ `handler` 通常就是 `HandlerMethod`，可以据此拿到目标类、方法、注解。
- **C.** ✓ `ModelAndView` 同时装模型数据和逻辑视图名。
- **D.** ✓ 控制器方法形参是 `Map`/`Model` 时，存进去的数据最终作为 request attribute 供视图渲染。

补充：`postHandle` 在视图渲染**之前**执行，`afterCompletion` 在渲染**之后**执行。

## 三、填空题（每题 2 分，共 20 分）

### 1. `@Autowired` 的默认装配方式

**答案：byType**

按类型在容器里找匹配的 Bean；同类型有多个候选时，才退到按名称、`@Qualifier`、`@Primary` 等规则。

### 2. 四种通知的注解拼写

**答案：@Before；@Around；@AfterReturning；@AfterThrowing**

注意拼写与大小写：`@AfterReturning`（Returning，不是 Return）、`@AfterThrowing`（Throwing）；环绕通知用 `@Around`，方法参数是 `ProceedingJoinPoint`。

### 3. 自定义结果映射与关联标签

**答案：`<resultMap>`；`<collection>`；`<association>`**

- 自定义结果映射用 `<resultMap>`，不是 `resultType`；
- 一对多用 `<collection ofType="...">`；
- 多对一/一对一用 `<association javaType="...">`。
- 注意题目问的是**标签**；写成 `@Collection`、`@Association` 这类注解名是另一套写法。

### 4. `<foreach>` 的两个常见方向

**答案：批量查询 / 批量删除（IN 条件）；批量插入（一次性写入多条记录）**

IN 条件写法：`WHERE id IN <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>`。
批量插入写法：`INSERT INTO t (...) VALUES <foreach collection="list" item="it" separator=",">(#{it.a}, #{it.b})</foreach>`。
`<foreach>` 也能写批量更新，但题干第二个空举例是「一次性写入多条记录」，对应批量插入。

### 5. URL 路径传参

**答案：{id}；@PathVariable**

映射写 `@GetMapping("/users/{id}")`，方法参数写 `@PathVariable("id") Long id`。
拼写注意：`PathVariable`，不是 `PathVarible`；`@RequestParam` 取的是查询参数（`?id=1001`），不是路径。

### 6. 全局异常处理

**答案：@ControllerAdvice（或 @RestControllerAdvice）；@ExceptionHandler**

`@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`，适合返回 JSON 的接口。`@ExceptionHandler(IOException.class)` 指定要处理的异常类型。

### 7. 视图解析器属性名

**答案：prefix；suffix**

典型配置：`prefix = /WEB-INF/views/`、`suffix = .jsp`，于是逻辑视图名 `user/list` 解析成 `/WEB-INF/views/user/list.jsp`。

### 8. 直接写响应体

**答案：@ResponseBody**

标在方法或类上，返回值经 `HttpMessageConverter` 转成 JSON/XML 等直接写入响应体，不再经过视图解析器。`@RestController` 就是 `@Controller` + `@ResponseBody`。

### 9. 注册多个拦截器

**答案：addInterceptors；registry.addInterceptor(...)**

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new Interceptor1()).addPathPatterns("/**");
    registry.addInterceptor(new Interceptor2()).addPathPatterns("/**");
}
```

补充：`.order(1)` 可以显式指定顺序；`preHandle` 按注册顺序执行。

### 10. 乐观锁与悲观锁

**答案：返回影响行数（如 rows > 0）；FOR UPDATE**

乐观锁：先查出带 `version` 的实体，`updateById` 时 SQL 自动带 `WHERE version = ?`，返回影响行数 > 0 说明更新成功，为 0 说明被别人改过。
悲观锁：`queryWrapper.last("FOR UPDATE")` 拼在 SQL 末尾，在事务内锁行。

## 四、判断题（每题 2 分，共 20 分）

### 1. AI 代码能编译运行就不审查（答案 **×**）

能编译只说明语法对，逻辑错误、安全漏洞、许可证问题都还在。AI 生成代码必须人工审查 + 测试验证后才能上线。

### 2. 四个分层注解的注册机制相同（答案 **√**）

`@Component`、`@Service`、`@Repository`、`@Controller` 本质都是 `@Component` 派生，扫描注册机制相同，区别在语义层次。`@Repository` 额外开启持久层异常转译。

### 3. `@Transactional` 默认对所有 Exception 回滚（答案 **×**）

默认只对 `RuntimeException` 和 `Error` 回滚；`IOException` 这类检查型异常要有 `rollbackFor = Exception.class` 才会回滚。

### 4. `@Around` 不调用 `proceed()`，目标方法不执行（答案 **√**）

环绕通知完全控制目标方法的调用时机；不调 `ProceedingJoinPoint.proceed()`，目标方法就不会执行，这正是它的能力（权限校验、缓存、重试都靠它）。

### 5. `${}` 拼接能防注入（答案 **×**）

`${}` 是字面拼接、不经过预编译，用户输入直接进 SQL 文本，正是注入漏洞的来源。能防注入的是 `#{}`。

### 6. 一级缓存默认关闭（答案 **×**）

一级缓存（`SqlSession` 级）默认开启；默认关闭、需要 `<cache/>` 或 `@CacheNamespace` 显式开启的是二级缓存。

### 7. `@TableLogic` 后 `deleteById` 是 UPDATE（答案 **√**）

逻辑删除把物理 `DELETE` 改写成 `UPDATE ... SET deleted = 1`，数据还在，只是被标记为已删除，查询时自动附加 `deleted = 0` 条件。

### 8. 拦截器 2 返回 false 时，拦截器 1 仍执行 afterCompletion（答案 **√**）

`preHandle` 返回 `false` 会中断后续链条：Controller 和所有 `postHandle` 不执行；但已经放行的拦截器 1 会逆序执行 `afterCompletion` 做收尾。

### 9. `@RestController` = `@Controller` + `@ResponseBody`（答案 **√**）

组合注解，类中方法的返回值直接写入响应体，不经过视图解析。

### 10. 同类 `this.methodB()` 调用事务仍生效（答案 **×**）

自调用走的是对象内部的 `this`，不经过 Spring 生成的代理对象，事务切面根本没机会介入，事务不生效。修法：把方法拆到另一个 Bean、注入自身代理，或用 `AopContext.currentProxy()`。

## 五、简答与代码改错题（每题 10 分，共 20 分）

### 第 1 题：MyBatis SQL 注入改错

**漏洞位置（三处）：**

- `login` 里的 `username = '${username}'`、`password = '${password}'`；
- `searchByName` 里的 `username LIKE '%${keyword}%'`。

**原因：** `${}` 在 XML 解析后直接做**字符串替换**，替换结果作为 SQL 文本交给 `Statement` 执行，参数会被当成 SQL 语法的一部分。攻击者输入 `admin' OR '1'='1`，SQL 就变成 `WHERE username = 'admin' OR '1'='1' AND ...`，条件恒真。`#{}` 则被解析成 `ParameterMapping`，生成 `?` 占位符由 `PreparedStatement` 设参，参数只当「值」，不会改变 SQL 结构。

**改正：**

```xml
<mapper namespace="com.example.mapper.UserMapper">
    <!-- 改正1：改用 #{} 预编译占位符，且无需手动加单引号 -->
    <select id="login" resultType="com.example.entity.User">
        SELECT id, username, password, status
        FROM t_user
        WHERE username = #{username} AND password = #{password}
    </select>

    <!-- 改正2：模糊查询用 CONCAT 拼接 %，参数仍走 #{} -->
    <select id="searchByName" resultType="com.example.entity.User">
        SELECT id, username, status
        FROM t_user
        WHERE username LIKE CONCAT('%', #{keyword}, '%')
    </select>
</mapper>
```

**加分细节：**

- 不要在 `#{}` 外面再套引号（`'#{keyword}'` 会变成字符串字面量 `?`，查不到数据）；
- `%` 不能写进 `#{}` 里（占位符不支持表达式），要么用 `CONCAT`，要么在 Java 侧拼好再传；
- `${}` 只留给动态表名、动态列名、`ORDER BY` 字段这类位置，并做白名单校验。

### 第 2 题：Spring 声明式事务改错

**错误 1：** `@Transactional` 没有配 `rollbackFor`。默认只对 `RuntimeException`/`Error` 回滚，题目要求 `IOException` 也要回滚，必须写 `rollbackFor = Exception.class`。

**错误 2（更隐蔽）：** `catch (Exception e) { e.printStackTrace(); }` 把异常吞掉了，没有重新抛出。事务切面靠异常判断成败，异常被吞就等于「方法正常结束」，事务照样提交，扣款不会回滚。所以即使配了 `rollbackFor`，这段 try-catch 不改也白搭。

**改正：**

```java
@Service
public class AccountService {
    @Autowired
    private AccountMapper accountMapper;

    // 改正1：显式配置 rollbackFor，检查型异常也回滚
    @Transactional(rollbackFor = Exception.class)
    public void transfer(Long fromId, Long toId, Double money) throws IOException {
        // 改正2：移除吞异常的 try-catch（或记录日志后重新抛出）
        accountMapper.decreaseBalance(fromId, money);

        if (money > 1000) {
            throw new IOException("写入对账日志失败");
        }

        accountMapper.increaseBalance(toId, money);
    }
}
```

**加分细节：**

- 如果确实要记日志，写成 `catch (Exception e) { log.error(...); throw e; }`，不能只打印不抛；
- `rollbackFor` 也可以写 `IOException.class`，但写 `Exception.class` 覆盖面更稳；
- 顺带提一句：同类内部 `this.transfer(...)` 自调用同样会让事务失效。

## 六、加练题：MyBatis 返回对象全为 null（不计分）

**原因：** MyBatis 用 `resultType` 做自动映射时，拿结果集的**列名**去匹配实体类的**属性名**（大小写不敏感）。本题表列是下划线命名（`order_id`、`order_no`…），实体是驼峰命名（`orderId`、`orderNo`…），并且 `mapUnderscoreToCamelCase = false`，下划线不会转驼峰，于是四列一个都匹配不上，所有属性保持默认值 `null`。注意这不是「查不到数据」——行数是 1，只是字段没填进去。

**改正：显式写 `<resultMap>`，把 `resultType` 换成 `resultMap`。**

```xml
<mapper namespace="com.example.mapper.OrderMapper">
    <resultMap id="orderResultMap" type="com.example.entity.Order">
        <id column="order_id" property="orderId"/>
        <result column="order_no" property="orderNo"/>
        <result column="user_name" property="userName"/>
        <result column="create_time" property="createTime"/>
    </resultMap>

    <select id="selectById" resultMap="orderResultMap">
        SELECT order_id, order_no, user_name, create_time
        FROM t_order
        WHERE order_id = #{orderId}
    </select>
</mapper>
```

**另外两种等价改法：**

- 开启全局驼峰映射：`mapUnderscoreToCamelCase = true`（MyBatis-Plus 默认就是开的，MyBatis 原生默认关）；
- SQL 里起别名：`SELECT order_id AS orderId, order_no AS orderNo ...`。

**为什么主键用 `<id>` 而不是 `<result>`：** `<id>` 标记主键，MyBatis 用它计算结果行的身份（`CacheKey`），嵌套映射（一对多）靠它判断两行是不是同一个对象，缓存与合并都依赖它；普通列用 `<result>` 即可。

## 七、易错点速记

- 通知顺序：`@Around 进入 → @Before → 目标 → @AfterReturning/@AfterThrowing → @After → @Around 退出`。
- 事务默认只回滚 `RuntimeException`/`Error`；检查型异常要 `rollbackFor`；`catch` 里只打印不抛 = 吞异常，照样提交。
- 拦截器：`pre` 正序、`post`/`after` 逆序；`afterCompletion` 只对放行过的拦截器执行。
- 一级缓存默认开、`SqlSession` 级；二级缓存默认关、namespace 级、要 `<cache/>`。
- 填空最爱考拼写：`@PathVariable`、`@AfterReturning`、`@AfterThrowing`、`addInterceptors`。
- `resultType` 自动映射不转下划线，除非开 `mapUnderscoreToCamelCase`；否则用 `<resultMap>`。
- `@TableLogic` 的删除是 `UPDATE`；`@Version` 还要乐观锁插件 + 先查后更。
- `${}` 只用于不能预编译的位置（表名/列名/排序字段），其余一律 `#{}`。
