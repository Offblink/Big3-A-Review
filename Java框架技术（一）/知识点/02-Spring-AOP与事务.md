# Spring AOP 与事务

> 篇目 3/7 · 上一篇：[Spring IoC / Bean](01-Spring-IoC与Bean.md) · 下一篇：[MyBatis](03-MyBatis.md) · [返回索引](README.md)
> 范围：§5–8（AOP 概念与通知、切点与代理、声明式事务、转账案例）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 5. AOP 核心概念与通知（含“四大类”）

**题型**：选择题“通知 aop”；多选题“AOP”；填空题“aop，四大类”

**定义**

- **AOP（Aspect Oriented Programming，面向切面编程）**：把日志、事务、权限等**横切关注点**从业务方法中抽出来，运行期通过动态代理“织入”到方法调用前后。
- **AOP 的前提是 IoC**：对象必须由 Spring 创建，Spring 才能把它替换成代理。

### 5.1 四大核心概念（新录音口径）

- 四大核心概念（**多选第 3 题按这个背**）：
  1. **切面 Aspect**：`LogAspect` 类（`@Aspect`），横切逻辑的模块化。
  2. **切点 Pointcut**：`execution(...)` 表达式，选中哪些方法。
  3. **通知 Advice**：拦截后做什么（Before/Around/…）。
  4. **织入 Weaving**：把切面接到目标对象上的过程；Spring 用运行期动态代理完成。
- 课件补充口径（也对）：切面 Aspect、**连接点 JoinPoint**、切点 Pointcut、通知 Advice；另有目标对象 Target、代理对象 Proxy、织入 Weaving。
- 连接点 vs 切点：连接点是**所有可被拦截的方法**，切点是**表达式真正选中的那些方法**（子集）。
- 五类通知（“四大类”口径二：除 `@Around` 外的四类；但标准答案是**五种**）：

| 通知 | 注解 | XML 标签 | 时机/特点 |
|---|---|---|---|
| 前置 | `@Before` | `<aop:before>` | 目标方法前；**拦不住**目标方法 |
| 后置返回 | `@AfterReturning` | `<aop:after-returning>` | 正常返回后；`returning="result"` 拿返回值 |
| 后置异常 | `@AfterThrowing` | `<aop:after-throwing>` | 抛异常后；`throwing="ex"` 拿异常 |
| 最终 | `@After` | `<aop:after>` | 无论正常/异常都执行（类似 finally） |
| 环绕 | `@Around` | `<aop:around>` | 最强：可改参数/返回值、捕获异常、控制是否执行目标方法 |

- **执行顺序（单切面、正常返回）**：`@Around 进入 → @Before → 目标方法 → @AfterReturning → @After → @Around 退出`。
- 异常时：`@Around 进入 → @Before → 目标方法抛异常 → @AfterThrowing → @After → @Around 异常退出`（没有 `@AfterReturning`）。

### 5.2 通知“四类六表现”（新录音口径）

- **四类**：前置、后置、环绕、异常。
- **六表现**：`before`；`afterReturning`、`afterThrowing`、`after`（finally）；`around` 进入、`around` 退出。
- 重点看 `@Around`（能改参数/返回值、控制是否执行目标方法）和 `@AfterReturning` / `@AfterThrowing`（拿返回值/异常）。
- 注：课件标准写法是“五类通知”（上表），老师口述的“四类六表现”是另一种数法；单选按“前置/后置/环绕/异常”选，多选/填看见 `@After`、`@AfterReturning`、`@AfterThrowing` 都要选。

**代码落点 1：注解版五通知（同一类里看全）**

源码：[`LogAspect.java`](<../课程/9/code/springaop/src/main/java/com/Spring/Aop/Annotation/LogAspect.java#L16-L75>)　**L16–L75**

```java
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.Spring.Aop.Annotation.UserService.*(..))")
    public void servicePointcut() {
    }

    @Before("servicePointcut()")
    public void beforeLog(JoinPoint jp) {
        String method = jp.getSignature().getName();
        Object[] args = jp.getArgs();
        System.out.println("  ⏰ @Before — [" + method + "] 参数: " + Arrays.toString(args));
    }

    @AfterReturning(pointcut = "servicePointcut()", returning = "result")
    public void afterReturningLog(JoinPoint jp, Object result) {
        String method = jp.getSignature().getName();
        Object[] args = jp.getArgs();
        System.out.println("  ✅ @AfterReturning — [" + method + "] 参数: " + Arrays.toString(args) + " → 返回: " + result);
    }

    @AfterThrowing(pointcut = "servicePointcut()", throwing = "ex")
    public void afterThrowingLog(JoinPoint jp, Throwable ex) {
        String method = jp.getSignature().getName();
        Object[] args = jp.getArgs();
        System.out.println("  ❌ @AfterThrowing — [" + method + "] 参数: " + Arrays.toString(args) + " 异常: " + ex.getMessage());
    }

    @After("servicePointcut()")
    public void afterLog(JoinPoint jp) {
        String method = jp.getSignature().getName();
        Object[] args = jp.getArgs();
        System.out.println("  🔔 @After — [" + method + "] 参数: " + Arrays.toString(args));
    }

    @Around("servicePointcut()")
    public Object aroundLog(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().getName();
        Object[] args = pjp.getArgs();
        System.out.println("  🌯 @Around — 进入 [" + method + "] 参数: " + Arrays.toString(args));

        Object[] newArgs = args.clone();
        if (newArgs.length > 0 && newArgs[0] instanceof String) {
            newArgs[0] = "[已加密]" + newArgs[0];
            System.out.println("  🌯 @Around — 修改参数后: " + Arrays.toString(newArgs));
        }

        long start = System.currentTimeMillis();
        try {
            Object ret = pjp.proceed(newArgs);
            long cost = System.currentTimeMillis() - start;
            System.out.println("  🌯 @Around — 退出 [" + method + "] 耗时: " + cost + "ms 返回: " + ret);
            return ret;
        } catch (Throwable t) {
            long cost = System.currentTimeMillis() - start;
            System.out.println("  🌯 @Around — 异常 [" + method + "] 耗时: " + cost + "ms");
            throw t;
        }
    }
```

**代码落点 2：XML 版五通知（切面类退化成普通 POJO）**

源码：[`aop-xml.xml`](<../课程/9/code/springaop/src/main/resources/springaop/aop-xml.xml#L15-L39>)　**L15–L39**

```xml
    <aop:config>
        <aop:aspect ref="logAspect">

            <aop:pointcut id="servicePointcut"
                          expression="execution(* com.Spring.Aop.xml.UserService.*(..))"/>

            <aop:before method="beforeLog"
                        pointcut-ref="servicePointcut"/>

            <aop:after-returning method="afterReturningLog"
                                 pointcut-ref="servicePointcut"
                                 returning="result"/>

            <aop:after-throwing method="afterThrowingLog"
                                pointcut-ref="servicePointcut"
                                throwing="ex"/>

            <aop:after method="afterLog"
                       pointcut-ref="servicePointcut"/>

            <aop:around method="aroundLog"
                        pointcut-ref="servicePointcut"/>

        </aop:aspect>
    </aop:config>
```

**得分点**

- 填空“AOP 四大类”若给的是通知空位，写 **前置、后置返回、后置异常、最终（+环绕）**；若给的是概念空位，写 **切面、连接点、切点、通知**。两种都准备。
- `@Around` 必须 `return pjp.proceed(...)`，否则调用方拿到 `null`；异常必须往外抛，否则事务/上层感知不到。
- 通知顺序不要死背：课件实测 XML 版是 `@Before` 先、注解版是 `@Around` 先进入；不同版本/组合会有差异，答题以“正常返回：Before→目标→After→AfterReturning；异常：Before→目标→After→AfterThrowing”为主。

---

## 6. 切点表达式与代理方式

**题型**：选择题“AOP 底层怎么实现 / JDK 代理与 CGLIB”

**定义**

- **切点表达式**：`execution(修饰符? 返回值 包.类.方法(参数) throws?)`。
  - `*` 任意字符（不跨包）；`..` 任意层包 / 任意个参数；`+` 该类及子类。
  - 例：`execution(* com.Spring.Aop.Annotation.UserService.*(..))`。
- **两种代理**：
  - **JDK 动态代理**：目标类**必须实现接口**；`Proxy.newProxyInstance`；只能按接口类型取 Bean。
  - **CGLIB**：生成子类；无接口也能代理；`final` 类/方法不能代理。
  - 切换：`@EnableAspectJAutoProxy(proxyTargetClass = false)` → 有接口用 JDK；`true` → 一律 CGLIB。
- 结论：**AOP = 动态代理 + 通知链**；Spring 默认有接口走 JDK，无接口走 CGLIB。

**代码落点 1：开启自动代理**

源码：[`AopAnnotationConfig.java`](<../课程/9/code/springaop/src/main/java/com/Spring/Aop/Annotation/AopAnnotationConfig.java#L7-L10>)　**L7–L10**

```java
@Configuration
@ComponentScan(basePackages = "com.Spring.Aop.Annotation")
@EnableAspectJAutoProxy(proxyTargetClass = false)
public class AopAnnotationConfig {
```

**代码落点 2：命名切点（空方法只作名字用）**

源码：[`LogAspect.java`](<../课程/9/code/springaop/src/main/java/com/Spring/Aop/Annotation/LogAspect.java#L20-L22>)　**L20–L22**

```java
    @Pointcut("execution(* com.Spring.Aop.Annotation.UserService.*(..))")
    public void servicePointcut() {
    }
```

**代码落点 3：目标类实现了接口，所以走 JDK 代理**

源码：[`UserServiceImpl.java`](<../课程/9/code/springaop/src/main/java/com/Spring/Aop/Annotation/UserServiceImpl.java#L5-L11>)　**L5–L11**

```java
@Component("userService")
public class UserServiceImpl implements UserService {

    @Override
    public void saveUser(String name) {
        System.out.println("    [saveUser] 正在保存用户: " + name);
    }
```

源码：[`UserService.java`](<../课程/9/code/springaop/src/main/java/com/Spring/Aop/Annotation/UserService.java#L1-L12>)　**L1–L12**

```java
package com.Spring.Aop.Annotation;

public interface UserService {

    void saveUser(String name);

    int deleteUser(String name);

    String findUser(String name);

    void riskyOperation();
}
```

**易错点**

- JDK 代理下 `ctx.getBean(UserServiceImpl.class)` 会失败，必须 `ctx.getBean(UserService.class)`。
- 切点写错包名，通知**一个都不执行**，且不报错——先看 `execution` 全限定名。
- `@Aspect` 不加 `@Component` 是“哑切面”：不报错，也不生效。

### 🧩 6.1 填空：切点声明（照模板写）

**注解式**（课程 `LogAspect.java` L20–L22）：

```java
@Pointcut("execution(* com.Spring.Aop.Annotation.UserService.*(..))")
public void servicePointcut() {
}
```

**XML 式**（课程 `aop-xml.xml` L18–L19）：

```xml
<aop:pointcut id="servicePointcut"
              expression="execution(* com.Spring.Aop.xml.UserService.*(..))"/>
```

拆开看 `execution(* com.xxx.UserService.*(..))`：

| 部分 | 含义 |
|---|---|
| 第一个 `*` | 任意返回值 |
| `com.xxx.UserService` | 目标类的全限定名 |
| `.*` | 类中任意方法 |
| `(..)` | 任意个数、任意类型参数 |

- `@Pointcut` 方法必须 `public void`、无参数、方法体为空；其他通知用 `@Before("servicePointcut()")` 引用。
- 其他写法：`@annotation(com.xxx.Log)` 按注解匹配；`within(com.xxx.service..*)` 按包匹配。

## 7. 声明式事务（类上 / 方法上、隔离、回滚）

**题型**：选择题“声明式事务”；多选题“事务：类上、方法上（隔离行为、回滚）”

**定义**

- **声明式事务**：不写 `commit/rollback`，用配置或注解声明事务边界，由 Spring 通过 AOP 代理在方法前后开启/提交/回滚。
  - **注解式**：`@Transactional` + `<tx:annotation-driven/>` 或 `@EnableTransactionManagement`。
  - **XML 式**：`<tx:advice>` + `<aop:config>` 把事务通知织入切点（**课件只提到，未给源码**）。
- **类上 vs 方法上**：
  - 标在**类**上：对该类所有 `public` 方法生效，作为默认值。
  - 标在**方法**上：覆盖类上的设置（方法级优先）。
- **代理机制**：事务代理包住目标对象；方法正常返回 → `commit`；抛异常 → 按规则 `rollback`。
- **回滚规则**：默认只回滚 `RuntimeException` 与 `Error`；**受检异常不回滚**，要 `rollbackFor = Exception.class`。
- **隔离级别**（`isolation`）：`DEFAULT`（跟数据库）、`READ_UNCOMMITTED`、`READ_COMMITTED`、`REPEATABLE_READ`、`SERIALIZABLE`。越高越安全、并发越低。
- **传播行为**（`propagation`）：默认 `REQUIRED`（有事务就加入，没有就新建）；另有 `REQUIRES_NEW`、`NESTED`、`SUPPORTS`、`NOT_SUPPORTED`、`MANDATORY`、`NEVER`。
- `readOnly = true`：只读优化，不能写。

**传播行为常用四个 + 默认（新录音重点）**：

| 传播行为 | 含义 | 场景 |
|---|---|---|
| `REQUIRED`（**默认**） | 有事务就加入，没有就新建 | 绝大多数增删改 |
| `REQUIRES_NEW` | 挂起当前事务，另开一个独立事务 | 日志/审计，主事务回滚不影响它 |
| `NESTED` | 嵌套事务（保存点），外层回滚会带上它 | 部分失败可单独回滚 |
| `SUPPORTS` | 有事务就加入，没有就非事务执行 | 查询 |
| `NEVER` | **永远不要事务**；当前有事务就抛异常 | 明确不允许事务的场景 |

- 回答“默认是哪个”写 `REQUIRED`；回答“永远没有事务”写 `NEVER`。

**代码落点 1：事务管理器 + 开启注解事务（XML）**

源码：[`applicationContext.xml`](<../课程/11/code/ssm/src/main/resources/ssm/applicationContext.xml#L58-L65>)　**L58–L65**

```xml
    <!-- ④ 事务：Spring 事务管理器接管 MyBatis（本质是接管 SqlSession 的提交/回滚） -->
    <bean id="transactionManager"
          class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
        <property name="dataSource" ref="dataSource"/>
    </bean>

    <!-- 开启 @Transactional 注解事务（对比 Spring/dao 模块的 XML 式 tx:advice） -->
    <tx:annotation-driven transaction-manager="transactionManager"/>
```

**代码落点 2：`@Transactional` 标在方法上（提交与回滚的对照）**

源码：[`StudentServiceImpl.java`](<../课程/11/code/ssm/src/main/java/com/ssm/service/StudentServiceImpl.java#L22-L55>)　**L22–L55**

```java
@Service
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;

    /** 构造器注入（推荐）：字段可 final，依赖一目了然，便于单测 */
    @Autowired
    public StudentServiceImpl(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    @Override
    public List<Student> findAll() {
        return studentMapper.selectAll();
    }

    @Override
    public Student findById(Integer id) {
        return studentMapper.selectById(id);
    }

    @Override
    @Transactional
    public void addStudent(Student student) {
        studentMapper.insert(student);
    }

    @Override
    @Transactional
    public void addThenFail(Student student) {
        studentMapper.insert(student);          // ① SQL 已执行（日志可见 INSERT）
        throw new RuntimeException("故意抛出异常 → 事务回滚，上面的 INSERT 不会提交到数据库");
        // ② 异常穿过 @Transactional 代理 → 代理捕获并 rollback
    }
```

**代码落点 3：注解配置类开启事务（`@EnableTransactionManagement`）**

源码：[`DaoAnnotationConfig.java`](<../课程/8/code/Spring/src/main/java/com/Spring/dao/annotation/DaoAnnotationConfig.java#L19-L23>)　**L19–L23**

```java
@Configuration
@ComponentScan(basePackages = "com.Spring.dao.annotation")
@PropertySource("classpath:common/db.properties")
@EnableTransactionManagement
public class DaoAnnotationConfig {
```

源码：[`DaoAnnotationConfig.java`](<../课程/8/code/Spring/src/main/java/com/Spring/dao/annotation/DaoAnnotationConfig.java#L61-L64>)　**L61–L64**

```java
    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
```

**代码落点 4：隔离级别 + 回滚规则 + 传播行为写在注解上**

源码：[`UserServiceImpl.java`](<../课程/8/code/Spring/src/main/java/com/Spring/dao/annotation/UserServiceImpl.java#L29-L37>)　**L29–L37**

```java
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void registerUser(User user) {
        userMapper.insertAndGetId(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void transferPoints(Integer fromUserId, Integer toUserId, int points) {
```

**得分点**

- 多选“事务：类上、方法上”要答出：**类级默认 + 方法级覆盖**；**默认回滚 RuntimeException/Error**；**受检异常需 rollbackFor**；**隔离级别解决脏读/不可重复读/幻读**。
- 事务失效高频原因：**同类内部自调用**（没走代理）、**异常被 catch 没抛**、**方法不是 public**、**子容器重复扫描导致注入的不是事务代理**（见第 25 节）。

---

## 8. 转账事务案例（accountService 的等价代码）

**题型**：简答题“spring 事务：账户转账、accountService”

**答题模板（4 步）**

1. `AccountService` 的 `transfer(fromId, toId, money)` 标 `@Transactional`。
2. 先查两个账户（余额校验），再 `update` 扣款、`update` 入账。
3. 任一步失败/余额不足抛 `RuntimeException` → 代理捕获 → **整个方法回滚**，扣款与入账都不生效。
4. 受检异常要回滚必须写 `rollbackFor = Exception.class`；查询方法可加 `readOnly = true`。

> **材料说明**：老师完整工程 `SpringSpringMVCMybatis` 的 `com.chapter07` 里就有 `AccountService` / `AccountServiceImpl`，已抽到 `../课程/11/code/transaction-demo/`。它用 `Map` 模拟账户（不是数据库），考试按“落库版”答，但代码结构可以直接引用。第 8 章 dao 模块还有一份**积分转账** `transferPoints`（转出 `_sub`、转入 `_add`，金额 >1000 故意抛异常验证回滚），可作为数据库版等价代码。

**代码落点 0：老师完整工程里的 `AccountService.transfer`（真实源码）**

源码：[`AccountServiceImpl.java`](<../课程/11/code/transaction-demo/src/main/java/com/chapter07/service/impl/AccountServiceImpl.java#L44-L82>)　**L44–L82**

```java
    @Override
    @Transactional(timeout = 30, rollbackFor = Exception.class)
    public void transfer(Long fromUserId, Long toUserId, BigDecimal amount) {
        logger.info("[转账] 开始转账: from={}, to={}, amount={}", fromUserId, toUserId, amount);

        BigDecimal fromBalance = accountStore.get(fromUserId);
        if (fromBalance == null) {
            throw new IllegalArgumentException("转出账户不存在: " + fromUserId);
        }

        BigDecimal toBalance = accountStore.get(toUserId);
        if (toBalance == null) {
            throw new IllegalArgumentException("转入账户不存在: " + toUserId);
        }

        if (fromBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("余额不足，当前余额: " + fromBalance + ", 需要: " + amount);
        }

        accountStore.put(fromUserId, fromBalance.subtract(amount));

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        accountStore.put(toUserId, toBalance.add(amount));
    }
```

源码：[`TransactionConfig.java`](<../课程/11/code/transaction-demo/src/main/java/com/chapter07/config/TransactionConfig.java#L26-L43>)　**L26–L43**（`@EnableTransactionManagement` + `DataSourceTransactionManager`）

```java
@Configuration
@EnableTransactionManagement(order = 5) // 事务优先级设置为5，低于AOP切面
@ComponentScan(basePackages = "com.chapter07")
public class TransactionConfig {

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager();
        transactionManager.setDataSource(dataSource);
        transactionManager.setDefaultTimeout(30); // 默认超时时间30秒
        return transactionManager;
    }
```

**代码落点 1：注解式转账（带隔离级别与 rollbackFor）**

源码：[`UserServiceImpl.java`](<../课程/8/code/Spring/src/main/java/com/Spring/dao/annotation/UserServiceImpl.java#L35-L60>)　**L35–L60**

```java
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void transferPoints(Integer fromUserId, Integer toUserId, int points) {
        User from = userMapper.selectById(fromUserId);
        if (from == null) {
            throw new RuntimeException("转出账户不存在: " + fromUserId);
        }
        User to = userMapper.selectById(toUserId);
        if (to == null) {
            throw new RuntimeException("转入账户不存在: " + toUserId);
        }

        User fromUpdate = new User();
        fromUpdate.setId(fromUserId);
        fromUpdate.setPassword(from.getPassword() + "_sub");
        userMapper.updateById(fromUpdate);

        if (points > 1000) {
            throw new RuntimeException("转账金额过大触发异常 → 事务回滚!");
        }

        User toUpdate = new User();
        toUpdate.setId(toUserId);
        toUpdate.setPassword(to.getPassword() + "_add");
        userMapper.updateById(toUpdate);
    }
```

**代码落点 2：XML 式转账（类上无事务注解，事务应在 XML 中声明；该 XML 未随课件提供）**

源码：[`UserServiceImpl.java`](<../课程/8/code/Spring/src/main/java/com/Spring/dao/xml/UserServiceImpl.java#L29-L53>)　**L29–L53**

```java
    @Override
    public void transferPoints(Integer fromUserId, Integer toUserId, int points) {
        User from = userMapper.selectById(fromUserId);
        if (from == null) {
            throw new RuntimeException("转出账户不存在: " + fromUserId);
        }
        User to = userMapper.selectById(toUserId);
        if (to == null) {
            throw new RuntimeException("转入账户不存在: " + toUserId);
        }

        User fromUpdate = new User();
        fromUpdate.setId(fromUserId);
        fromUpdate.setPassword(from.getPassword() + "_sub");
        userMapper.updateById(fromUpdate);

        if (points > 1000) {
            throw new RuntimeException("转账金额过大触发异常 → 事务回滚!");
        }

        User toUpdate = new User();
        toUpdate.setId(toUserId);
        toUpdate.setPassword(to.getPassword() + "_add");
        userMapper.updateById(toUpdate);
    }
```

**易错点**

- 转账必须**同一个事务**：两个 `update` 都要在同一 `@Transactional` 方法内；不要在两个 Service 方法里分别提交。
- `try/catch` 吞掉异常 = 不回滚；要么继续抛，要么手动 `TransactionAspectSupport.currentTransactionStatus().setRollbackOnly()`。
- `@Transactional` 默认对 `public` 方法生效；同类自调用不走代理。

### 📝 8.3 简答：事务为什么回滚、怎么被触发

1. **入口**：`@Transactional` 标在 `public` 方法 `transfer` 上；`TransactionConfig` 的 `@EnableTransactionManagement` + `DataSourceTransactionManager` 让 Spring 为 `AccountService` 生成事务代理。
2. **开启**：调用方拿到的是代理对象；进入 `transfer` 前，事务拦截器通过 `PlatformTransactionManager.getTransaction()` 开启事务，把同一个 `Connection` 绑到 `ThreadLocal`。
3. **回滚**：方法内抛 `InsufficientBalanceException`（`extends RuntimeException`）或任何 `Exception`（`rollbackFor = Exception.class`）→ 异常穿出方法边界 → 代理捕获 → `rollback`；正常返回则 `commit`。
4. **触发条件**：异常必须抛出代理边界，不能被 `catch` 吞掉；方法必须 `public`；不能同类自调用（`this.transfer` 不走代理）；数据源/事务管理器必须是同一个。
5. **课件版注意**：`AccountServiceImpl` 用 `Map` 模拟账户，Spring 事务只能回滚数据库 `Connection`，**回滚不了已经 `put` 进 Map 的值**；考试问“为什么回滚”时按“落库版”回答，并指出 Map 版只演示流程。

---

> 上一篇：[Spring IoC / Bean](01-Spring-IoC与Bean.md) · 下一篇：[MyBatis](03-MyBatis.md) · [返回索引](README.md)
