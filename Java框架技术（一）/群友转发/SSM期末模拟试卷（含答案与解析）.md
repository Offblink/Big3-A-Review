> **来源声明**：本文档经朋友转发获得，仅供个人学习交流使用；如有侵权，请联系删除。

# Java EE 企业级应用开发（SSM 与 MyBatis-Plus）

## 期末考试全真模拟试卷

> （考试形式：闭卷笔试 考试时间：60 分钟 卷面满分：100 分）

班级：______________ 学号：__________________ 姓名：______________

| 题号 | 一、单选 | 二、多选 | 三、填空 | 四、判断 | 五、简答改错 | 总分 |
|---|---|---|---|---|---|---|
| 满分 | 20 | 20 | 20 | 20 | 20 | 100 |
| 得分 |  |  |  |  |  |  |

## 一、单项选择题（共 10 小题，每小题 2 分，共 20 分）

**1.** 在 Spring 框架的逻辑分层组件扫描注解中，用于标识业务逻辑层（Service 层）组件的注解是（ ）。

- **A.** @Repository

- **B.** @Service

- **C.** @Controller

- **D.** @Transactional

**2.** 关于 Spring 依赖注入（DI），下列说法错误的是（ ）。

- **A.** 依赖注入是控制反转（IoC）思想的具体实现方式

- **B.** 依赖注入可以降低组件之间的耦合度，提高代码的可测试性

- **C.** 依赖注入要求调用者必须在方法内部主动使用 new 关键字创建依赖对象

- **D.** 常见的依赖注入方式包括构造方法注入、Setter 方法注入和注解字段注入

**3.** 在 Spring AOP 的通知（Advice）类型中，无论目标方法是否抛出异常都会执行、类似于 try-catch-finally 中 finally 代码块的是（ ）。

- **A.** 前置通知（@Before）

- **B.** 返回通知（@AfterReturning）

- **C.** 异常通知（@AfterThrowing）

- **D.** 最终通知（@After）

**4.** 在 Spring 声明式事务中，若希望业务方法抛出检查型异常（如 IOException 或 Exception）时也能触发事务回滚，正确的注解配置是（ ）。

- **A.** @Transactional(readOnly = true)

- **B.** @Transactional(rollbackFor = Exception.class)

- **C.** @Transactional(noRollbackFor = Exception.class)

- **D.** @Transactional(propagation = Propagation.SUPPORTS)

**5.** 在 MyBatis 映射文件中，关于 #{} 和 ${} 的区别，下列说法正确的是（ ）。

- **A.** #{} 是字符串直接拼接，容易引发 SQL 注入风险

- **B.** ${} 使用预编译占位符 ?，能够有效防止 SQL 注入

- **C.** #{} 使用预编译占位符 ? 并自动处理参数类型，可有效防止 SQL 注入

- **D.** #{} 和 ${} 在底层 SQL 执行方式上完全一致，可以任意互换

**6.** 在 MyBatis-Plus 中，既支持条件查询又能通过方法引用（如 User::getUsername）避免数据库字段名硬编码拼写错误的条件构造器是（ ）。

- **A.** QueryWrapper

- **B.** UpdateWrapper

- **C.** LambdaQueryWrapper

- **D.** BaseMapper

**7.** 在 MyBatis-Plus 中，用于在实体类字段上标识“逻辑删除”和“乐观锁版本号”的注解分别是（ ）。

- **A.** @TableId 和 @TableField

- **B.** @TableLogic 和 @Version

- **C.** @TableName 和 @Version

- **D.** @Version 和 @TableLogic

**8.** Spring MVC 处理一次 HTTP 请求的核心组件执行顺序正确的是（ ）。

- **A.** DispatcherServlet → HandlerMapping → HandlerAdapter → ViewResolver

- **B.** HandlerMapping → DispatcherServlet → ViewResolver → HandlerAdapter

- **C.** DispatcherServlet → ViewResolver → HandlerMapping → HandlerAdapter

- **D.** HandlerAdapter → HandlerMapping → DispatcherServlet → ViewResolver

**9.** 假设某请求依次经过拦截器 Interceptor1 和 Interceptor2，且两者的 preHandle() 方法均返回 true，则它们的完整执行顺序是（ ）。

- **A.** pre1 → pre2 → Controller → post1 → post2 → after1 → after2

- **B.** pre1 → pre2 → Controller → post2 → post1 → after2 → after1

- **C.** pre1 → post1 → after1 → pre2 → post2 → after2 → Controller

- **D.** pre2 → pre1 → Controller → post1 → post2 → after1 → after2

**10.** 在软件开发过程中使用 AI 辅助编写代码时，下列做法符合工程规范的是（ ）。

- **A.** 将公司数据库生产环境密码和私钥直接粘贴给 AI 协助调试

- **B.** 对 AI 生成的代码不加阅读，只要不报红就直接合并到主分支

- **C.** 对 AI 生成的代码进行人工审查、逻辑核对与单元测试验证后再提交

- **D.** 隐瞒代码中的安全隐患，完全将代码质量责任推给 AI 工具

## 二、多项选择题（共 10 小题，每小题 2 分，共 20 分。每题有 2～4 个正确选项，全选对得分，错选、少选均不得分）

**1.** 关于 Spring 容器中 Bean 的创建与生命周期流程，下列说法正确的有（ ）。

- **A.** 容器首先通过构造方法实例化 Bean 对象

- **B.** 依赖注入（属性赋值 / Setter 方法调用）发生在构造方法实例化之后

- **C.** @PostConstruct 标注的初始化方法在属性注入完成后执行

- **D.** 销毁方法（@PreDestroy）在容器正常关闭时被调用

**2.** 关于 Spring 依赖注入常用注解 @Autowired、@Qualifier 和 @Resource，下列说法正确的有（ ）。

- **A.** @Autowired 由 Spring 框架提供，默认按类型（byType）进行装配

- **B.** @Qualifier 常与 @Autowired 配合使用，按名称（byName）指定要注入的 Bean

- **C.** @Resource 属于 JSR-250 规范，默认优先按名称（byName）装配，找不到时再按类型（byType）装配

- **D.** @Autowired 默认按名称（byName）装配，且不能与 @Qualifier 同时使用

**3.** 关于 Spring AOP 注解方式的开发书写，下列说法正确的有（ ）。

- **A.** @Aspect 注解标注在切面类上，通常需要配合 @Component 让 Spring 容器管理

- **B.** @Pointcut 注解标注在方法上，用于抽取可复用的切点表达式

- **C.** @Before、@Around 等通知注解标注在切面类的方法上，用于绑定切点与增强逻辑

- **D.** @Aspect 注解必须标注在目标业务方法上才能生效

**4.** 关于 @Transactional 注解标注在类上与标注在方法上的区别，下列说法正确的有（ ）。

- **A.** 标注在类上时，对该类中所有 public 修饰的业务方法均生效

- **B.** 标注在方法上时，仅对当前标注的方法生效

- **C.** 当类上和方法上同时标注 @Transactional 时，方法上的事务配置会覆盖类上的配置

- **D.** 标注在 private 私有方法上时，Spring 默认动态代理也能自动开启事务

**5.** 在 Spring MVC 中，关于请求参数绑定与数据传递，下列说法正确的有（ ）。

- **A.** 使用 @PathVariable 可以获取 URL 路径模板中的占位符参数

- **B.** 使用 @RequestParam 可以将查询参数绑定到方法形参，并可设置默认值或是否必填

- **C.** 使用 @RequestBody 可以将 HTTP 请求体中的 JSON 数据反序列化为 Java 对象

- **D.** 当请求参数名与 POJO 实体类属性名一致时，Spring MVC 支持自动封装为实体对象

**6.** MyBatis 动态 SQL 中，下列标签及其功能描述正确的有（ ）。

- **A.** `<if>` 标签用于根据条件判断是否拼接 SQL 片段

- **B.** `<where>` 标签会自动添加 WHERE 关键字，并智能去除开头多余的 AND 或 OR

- **C.** `<set>` 标签用于 UPDATE 语句，可自动去除末尾多余的逗号

- **D.** `<choose>` 配合 `<when>`、`<otherwise>` 可实现多分支条件选择

**7.** 关于 Spring MVC 中静态资源放行与视图解析渲染的配置，下列说法正确的有（ ）。

- **A.** 当 DispatcherServlet 拦截路径配置为 / 时，需要配置静态资源放行才能正常访问 CSS/JS/图片

- **B.** 视图解析器（如 InternalResourceViewResolver）通过配置 prefix（前缀）和 suffix（后缀）定位物理视图

- **C.** `<mvc:resources>` 或重写 addResourceHandlers() 方法可用于映射和放行静态资源

- **D.** 配置了视图解析器的 prefix 和 suffix 后，所有静态图片资源就会自动放行，无需额外配置

**8.** 关于 Spring Bean 的作用域（Scope）取值与生命周期特点，下列说法正确的有（ ）。

- **A.** singleton 是默认作用域，容器中只创建一个共享实例

- **B.** prototype 作用域表示每次从容器获取 Bean 时都会创建一个新实例

- **C.** 在 Web 应用中还支持 request 和 session 等作用域取值

- **D.** 对于 prototype 作用域的 Bean，Spring 容器在容器关闭时会自动调用其销毁方法

**9.** 关于 MyBatis 一级缓存与二级缓存，下列说法正确的有（ ）。

- **A.** 一级缓存是 SqlSession 级别的，默认开启

- **B.** 执行 insert、update、delete 操作或调用 clearCache()、commit() 会清空一级缓存

- **C.** 二级缓存是 Mapper（namespace）级别的，跨 SqlSession 共享，默认关闭

- **D.** 开启二级缓存后，同一 namespace 下执行增删改并提交事务会刷新（清空）该二级缓存

**10.** 关于 Spring MVC 拦截器（HandlerInterceptor）的方法参数与常用数据传递对象，下列说法正确的有（ ）。

- **A.** preHandle()、postHandle()、afterCompletion() 三个方法均包含 Object handler 参数

- **B.** Object handler 参数表示当前请求映射到的目标处理器（通常为 HandlerMethod），可用于获取目标类和方法信息

- **C.** ModelAndView 既可以封装模型数据，也可以指定逻辑视图名称

- **D.** 控制器方法中向 Map 或 Model 存入的数据，底层默认会被放入 HttpServletRequest 域中供视图渲染使用

## 三、填空题（共 10 小题，每小题 2 分，共 20 分）

**1.** Spring 提供的 @Autowired 注解默认是按照 ________________（填 byType 或 byName）的方式进行依赖注入的。

**2.** 请写出 Spring AOP 中以下四种通知对应的注解拼写：前置通知 ________________、环绕通知 ________________、返回通知 ________________、异常通知 ________________。

**3.** 在 MyBatis 映射文件中，用于自定义返回结果映射的标签是 ________________；处理一对多关联查询使用 ________________ 标签，处理多对一（或一对一）关联查询使用 ________________ 标签。

**4.** 在 MyBatis 动态 SQL 中，`<foreach>` 标签最常见的两个使用方向分别是：________________________（如 WHERE id IN (...)）和 ________________________（如一次性写入多条记录）。

**5.** 在 Spring MVC 中，若要实现 URL 路径传参（例如访问 /users/1001），控制器映射路径应写作 "/users/________"，并在方法参数前添加注解 ________________ 获取该路径值。

**6.** 在 Spring MVC 中定义全局异常处理类时，类上通常标注 ________________（或 @RestControllerAdvice），处理特定异常的方法上标注 ________________ 注解。

**7.** 配置 InternalResourceViewResolver 视图解析器时，用于指定视图路径前缀的属性名是 ________________，用于指定视图文件扩展名后缀的属性名是 ________________。

**8.** 在 Spring MVC 中，@GetMapping 和 @PostMapping 是 @RequestMapping 限定请求方式后的 REST 风格组合注解；若希望控制器方法返回值直接以 JSON 等格式写入 HTTP 响应体而不经过视图解析器，应在方法或类上添加 ________________ 注解。

**9.** 在 Spring MVC Java 配置类（实现 WebMvcConfigurer）中，为同一个请求路径配置两个拦截器时，需要重写 ________________ 方法，并通过参数 registry 依次调用两次 ________________________ 注册两个拦截器。

**10.** 使用 MyBatis-Plus 乐观锁时，需在实体类版本字段上标注 @Version 并注册乐观锁插件，更新时必须先查询出带版本号的实体再调用 updateById(entity)，并通过判断 ________________（如返回值 > 0）校验更新是否成功；若使用数据库悲观锁，则可在查询构造器末尾拼接 SQL 语句 ________________（如 queryWrapper.last("________")）。

## 四、判断题（共 10 小题，每小题 2 分，共 20 分。正确的打“√”，错误的打“×”）

**1.** （ ）只要 AI 生成的代码能够通过编译并正常运行，就可以不做人工审查，直接发布上线。

**2.** （ ）Spring 中的 @Component、@Service、@Repository 和 @Controller 四个注解在底层将 Bean 注册到容器的机制是相同的，只是在逻辑架构上用于区分不同层次。

**3.** （ ）在 Spring 声明式事务中，@Transactional 默认会对所有 Exception（包括检查型异常 IOException）自动执行回滚。

**4.** （ ）在 Spring AOP 环绕通知（@Around）中，如果不调用 ProceedingJoinPoint.proceed() 方法，目标业务方法将不会被执行。

**5.** （ ）MyBatis 中使用 ${} 拼接用户输入参数可以有效防止 SQL 注入攻击。

**6.** （ ）MyBatis 的一级缓存默认关闭，需要开发者在映射文件中手动添加 `<cache/>` 标签才能开启。

**7.** （ ）在 MyBatis-Plus 中，实体类字段标注 @TableLogic 后，调用 deleteById() 执行的底层 SQL 实际上是一条 UPDATE 更新语句，而非物理 DELETE。

**8.** （ ）在 Spring MVC 拦截器栈中，如果拦截器 1 的 preHandle() 返回 true，而拦截器 2 的 preHandle() 返回 false，则目标 Controller 不会执行，但拦截器 1 的 afterCompletion() 仍会被执行。

**9.** （ ）@RestController 注解相当于 @Controller 与 @ResponseBody 两个注解的组合。

**10.** （ ）在同一个 Service 类中，没有标注事务的方法 A 通过 this.methodB() 直接调用本类中标注了 @Transactional 的方法 B 时，Spring 声明式事务能够正常生效。

## 五、简答与代码改错题（共 2 小题，每小题 10 分，共 20 分）

说明：以下题目代码均改编自课堂业务代码。请仔细阅读代码及错误提示，指出错误所在行/位置，简述错误原因，并写出修改后的正确代码。

### 1. 【MyBatis SQL 注入安全漏洞改错】（10 分）

下面是一段用户登录校验与按用户名模糊查询的 UserMapper.xml 片段。经安全测试发现，这两条 SQL 均存在严重的 SQL 注入漏洞。请指出错误之处、说明引发 SQL 注入的原因，并写出修改后的正确 XML 代码。

```xml
<mapper namespace="com.example.mapper.UserMapper">
    <!-- 功能1：根据用户名和密码校验登录 -->
    <select id="login" resultType="com.example.entity.User">
        SELECT id, username, password, status
        FROM t_user
        WHERE username = '${username}' AND password = '${password}'
    </select>

    <!-- 功能2：根据关键字模糊查询用户列表 -->
    <select id="searchByName" resultType="com.example.entity.User">
        SELECT id, username, status
        FROM t_user
        WHERE username LIKE '%${keyword}%'
    </select>
</mapper>
```

**【第 1 题作答区】**

### 2. 【Spring 声明式事务转账业务改错】（10 分）

下面是课堂讲过的账户转账业务类 AccountService。要求：当转出扣款成功、但中间发生检查型异常（IOException）或运行时异常时，整个转账操作必须完整回滚，保证两个账户余额数据一致。但当前代码存在多处事务失效漏洞，导致扣款后异常无法回滚。请指出所有错误及原因，并写出修改后的正确代码。

```java
@Service
public class AccountService {
    @Autowired
    private AccountMapper accountMapper;

    @Transactional
    public void transfer(Long fromId, Long toId, Double money) throws IOException {
        try {
            // 1. 转出账户扣款
            accountMapper.decreaseBalance(fromId, money);

            // 模拟业务过程中抛出检查型异常（如写对账文件失败）
            if (money > 1000) {
                throw new IOException("写入对账日志失败");
            }

            // 2. 转入账户加款
            accountMapper.increaseBalance(toId, money);
        } catch (Exception e) {
            // 仅打印异常日志
            e.printStackTrace();
        }
    }
}
```

**【第 2 题作答区】**

### 【备考押题加练（不计入本卷总分，考前必练！3 选 2 第三类原型：MyBatis 返回值为 null 改错）】

数据库表 t_order 的列名为 order_id、order_no、user_name、create_time，对应的 Java 实体类 Order 属性名为 orderId、orderNo、userName、createTime。在未开启全局驼峰自动映射（mapUnderscoreToCamelCase=false）的情况下，执行下面查询后返回的 Order 对象中所有属性均为 null。请说明原因，并用 `<resultMap>` 写出修改后的正确 XML 代码。

```xml
<mapper namespace="com.example.mapper.OrderMapper">
    <select id="selectById" resultType="com.example.entity.Order">
        SELECT order_id, order_no, user_name, create_time
        FROM t_order
        WHERE order_id = #{orderId}
    </select>
</mapper>
```

## 期末考试全真模拟试卷 —— 参考答案与详细解析

## 一、单项选择题答案与解析（每题 2 分，共 20 分）

**1. B** 【解析】@Service 标识业务逻辑层；@Repository 标识持久层；@Controller 标识控制层；@Transactional 用于事务管理。

**2. C** 【解析】DI 的核心思想就是由 Spring 容器注入依赖，而不是由调用者主动 new 对象。

**3. D** 【解析】@After（最终通知）无论是否抛异常都会执行；@AfterReturning 仅正常返回执行；@AfterThrowing 仅异常时执行。

**4. B** 【解析】@Transactional 默认仅对 RuntimeException 和 Error 回滚，要对检查型异常回滚需配 rollbackFor = Exception.class。

**5. C** 【解析】#{} 使用 PreparedStatement 预编译占位符 ?，防 SQL 注入；${} 是字符串直接拼接，存在注入风险。

**6. C** 【解析】LambdaQueryWrapper 支持实体类方法引用（如 User::getUsername），兼顾类型安全与防字段拼写错误。

**7. B** 【解析】@TableLogic 标识逻辑删除字段，@Version 标识乐观锁版本号字段。

**8. A** 【解析】Spring MVC 标准流程：DispatcherServlet → HandlerMapping → HandlerAdapter → Controller → ViewResolver。

**9. B** 【解析】多拦截器呈“栈”结构（先进后出）：preHandle 顺序执行，postHandle 和 afterCompletion 均逆序执行。

**10. C** 【解析】AI 辅助开发必须经过人工审查、安全检查与测试验证，且禁止泄露生产密钥与敏感数据。

## 二、多项选择题答案与解析（每题 2 分，共 20 分）

**1. ABCD** 【解析】Bean 生命周期顺序：构造方法实例化 → 属性依赖注入 → Aware 回调 → 初始化前处理 → @PostConstruct/初始化 → 初始化后处理 → 使用 → 容器关闭时 @PreDestroy 销毁。

**2. ABC** 【解析】D 错，@Autowired 默认按 byType 装配，且正是常与 @Qualifier 联用实现按名称装配。

**3. ABC** 【解析】D 错，@Aspect 标注在切面类上，而非目标业务方法上。

**4. ABC** 【解析】D 错，Spring 默认基于动态代理（JDK/CGLIB）实现事务，private 方法无法被代理增强，事务不生效。

**5. ABCD** 【解析】四种均为 Spring MVC 常用参数绑定方式。

**6. ABCD** 【解析】均准确描述了 MyBatis 动态 SQL 核心标签的功能。

**7. ABC** 【解析】D 错，视图解析器的前后缀仅负责逻辑视图到物理视图的解析，与静态资源放行是两套独立配置。

**8. ABC** 【解析】D 错，Spring 容器不负责管理 prototype（多例）Bean 的完整销毁生命周期，不会在关闭时自动调用其销毁方法。

**9. ABCD** 【解析】牢记一级缓存（SqlSession 级，默认开）与二级缓存（namespace 级，默认关）的作用范围与清空条件。

**10. ABCD** 【解析】拦截器三方法均带 Object handler（用于获取目标 HandlerMethod 信息）；ModelAndView 含数据+视图；Map/Model 数据底层存入 Request 域。

## 三、填空题参考答案（每题 2 分，共 20 分）

**1.** byType

**2.** @Before；@Around；@AfterReturning；@AfterThrowing

**3.** `<resultMap>`；`<collection>`；`<association>`

**4.** 批量查询 / 批量删除（IN 条件）；批量插入（一次性写入多条记录）

**5.** {id}；@PathVariable

**6.** @ControllerAdvice；@ExceptionHandler

**7.** prefix；suffix

**8.** @ResponseBody

**9.** addInterceptors；addInterceptor(...)（完整示例：registry.addInterceptor(new Interceptor1()).addPathPatterns("/**"); registry.addInterceptor(new Interceptor2()).addPathPatterns("/**");）

**10.** 返回影响行数 > 0（如 int rows = mapper.updateById(entity); rows > 0）；FOR UPDATE

## 四、判断题答案与解析（每题 2 分，共 20 分）

**1. ×** 【解析】老师课堂点名必考题：AI 生成代码必须经过人工审查与测试验证，绝不能仅凭能编译运行就直接上线。

**2. √** 【解析】四个注解底层均为 Bean 注册组件，按三层架构逻辑划分。

**3. ×** 【解析】默认仅对 RuntimeException 和 Error 回滚，检查型异常需显式配置 rollbackFor = Exception.class。

**4. √** 【解析】环绕通知完全控制目标方法的调用时机，不调用 proceed() 则目标方法不会执行。

**5. ×** 【解析】${} 是字符串直接拼接，会导致 SQL 注入；#{} 才能防 SQL 注入。

**6. ×** 【解析】一级缓存默认开启；默认关闭且需要配置 `<cache/>` 的是二级缓存。

**7. √** 【解析】逻辑删除底层将 DELETE 转换为 UPDATE 状态列（如 deleted = 1）。

**8. √** 【解析】拦截器 2 返回 false 中断请求后，Controller 和所有 postHandle 不执行，但已放行的拦截器 1 会逆序执行 afterCompletion()。

**9. √** 【解析】@RestController 是组合注解，等价于 @Controller + @ResponseBody。

**10. ×** 【解析】同类内部 this.methodB() 自调用绕过了 Spring 代理对象，导致声明式事务失效。

## 五、简答与代码改错题参考答案（每题 10 分，共 20 分）

### 第 1 题参考答案（10 分）

**（1）错误位置与原因（4 分）：**

两处 SQL 均错误地使用了 ${}（'${username}'、'${password}' 和 '%${keyword}%'）。${} 是直接进行字符串拼接，不会进行 SQL 预编译。若攻击者输入类似 admin' OR '1'='1 的恶意参数，会直接改变原有 SQL 语义，造成 SQL 注入漏洞。

**（2）修改后的正确代码（6 分）：**

```xml
<mapper namespace="com.example.mapper.UserMapper">
    <!-- 改正1：改用 #{} 预编译占位符，且无需手动加单引号 -->
    <select id="login" resultType="com.example.entity.User">
        SELECT id, username, password, status
        FROM t_user
        WHERE username = #{username} AND password = #{password}
    </select>

    <!-- 改正2：模糊查询使用 CONCAT 与 #{} 结合，防止 SQL 注入 -->
    <select id="searchByName" resultType="com.example.entity.User">
        SELECT id, username, status
        FROM t_user
        WHERE username LIKE CONCAT('%', #{keyword}, '%')
    </select>
</mapper>
```

### 第 2 题参考答案（10 分）

**（1）错误位置与原因（4 分）：**

**错误 1：** @Transactional 未指定 rollbackFor 属性。Spring 声明式事务默认只对 RuntimeException 和 Error 回滚，对检查型异常（IOException）默认不回滚。

**错误 2：** 方法内部使用 try-catch 捕获了 Exception 后仅调用 e.printStackTrace() 而未重新抛出，导致 Spring 事务切面无法感知异常，从而提交事务、不触发回滚。

**（2）修改后的正确代码（6 分）：**

```java
@Service
public class AccountService {
    @Autowired
    private AccountMapper accountMapper;

    // 改正1：显式配置 rollbackFor = Exception.class，使检查型异常也能回滚
    @Transactional(rollbackFor = Exception.class)
    public void transfer(Long fromId, Long toId, Double money) throws IOException {
        // 改正2：移除吞掉异常的 try-catch（或在 catch 中记录日志后重新抛出异常）
        accountMapper.decreaseBalance(fromId, money);

        if (money > 1000) {
            throw new IOException("写入对账日志失败");
        }

        accountMapper.increaseBalance(toId, money);
    }
}
```

### 【备考押题加练参考答案（MyBatis 返回 null 改错）】

**（1）原因：** 数据库表列名采用下划线命名（order_id、order_no 等），Java 实体类属性采用驼峰命名（orderId、orderNo 等）。未开启全局驼峰映射时，直接使用 resultType 无法自动匹配列名与属性名，导致返回对象属性全部为 null。

**（2）修改后的正确代码（定义 `<resultMap>` 并将 resultType 改为 resultMap）：**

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

## 校对说明

- **填空题第 4 题**：原答案「批量插入 / 批量更新」改为「批量插入」。题干第二个空举例是「一次性写入多条记录」，对应批量插入；`<foreach>` 也能用于批量更新，但不是本题所问的两个方向之一。
- **单选题第 8 题**：A 项按“四大核心组件”列出，没有写 Controller；完整调用链是 DispatcherServlet → HandlerMapping → HandlerAdapter → Controller → ViewResolver，答案仍为 A。
- 其余答案逐题核对无误。
