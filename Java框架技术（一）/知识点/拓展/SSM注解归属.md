# SSM 三者的注解归属

> 判据一句话：**注解的归属 = 谁解析它 = 谁扫描到它**。
> Spring 的组件注解由 `component-scan` 注册成 Bean；SpringMVC 的映射注解由 `RequestMappingHandlerMapping` 读取；MyBatis 的 SQL 注解由 `MapperAnnotationBuilder` 解析。写错层多半不报错，只在运行时静默失效——这份文档就是给「这个注解到底是谁的、该写在哪」准备的。

## 1. 两个容器、三个框架

| 层 | 框架 | 配置文件 | 扫描谁 | 典型注解 |
|---|---|---|---|---|
| Web 层（DispatcherServlet **子**容器） | SpringMVC | `spring-mvc.xml` | `com.ssm.controller` | `@Controller` `@RequestMapping` `@GetMapping` `@PathVariable` `@RequestBody` `@ExceptionHandler` |
| 业务层（ContextLoaderListener **父**容器） | Spring | `applicationContext.xml` | `com.ssm.service` | `@Service` `@Autowired` `@Transactional` `@Value` |
| 持久层（Mapper 代理） | MyBatis + mybatis-spring | 同父容器 | `com.ssm.mapper` | `@Mapper` `@Select` `@Param` `@Options` `@Results` |

课程 SSM 工程实证：

- [`applicationContext.xml:32`](../../课程/11/code/ssm/src/main/resources/ssm/applicationContext.xml#L32) `<context:component-scan base-package="com.ssm.service"/>`
- [`applicationContext.xml:53`](../../课程/11/code/ssm/src/main/resources/ssm/applicationContext.xml#L53) `<bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">`
- [`applicationContext.xml:65`](../../课程/11/code/ssm/src/main/resources/ssm/applicationContext.xml#L65) `<tx:annotation-driven transaction-manager="transactionManager"/>`
- [`spring-mvc.xml:30`](../../课程/11/code/ssm/src/main/resources/ssm/spring-mvc.xml#L30) `<context:component-scan base-package="com.ssm.controller"/>`

**父子可见性**：子容器（SpringMVC）能拿到父容器（Spring）的 Bean，父容器看不见子容器。所以 Controller 能 `@Autowired` Service，Service 注入 Controller 会失败——`@Autowired` 按类型找不到，启动报 `NoSuchBeanDefinitionException`。

## 2. Spring 核心注解（父容器，Spring Framework / spring-tx）

| 注解 | 写在哪 | 谁解析 / 作用 |
|---|---|---|
| `@Component` | 类 | `ClassPathBeanDefinitionScanner` 注册 Bean；下面三个都是它的特化 |
| `@Controller` `@Service` `@Repository` | 类 | 同上；语义分层 + `@Repository` 额外做 DAO 异常转译 |
| `@Configuration` | 类 | 标记配置类，CGLIB 增强保证 `@Bean` 单例 |
| `@Bean` | 方法 | 方法返回值注册为 Bean |
| `@ComponentScan` | 类 | 递归扫描包（等同 XML 的 `component-scan`） |
| `@Autowired` | 字段 / 构造器 / setter / 方法参数 | `AutowiredAnnotationBeanPostProcessor`，按类型注入 |
| `@Qualifier` | 同上 | 在同类型多个时按名字收窄 |
| `@Resource` | 字段 / setter | `CommonAnnotationBeanPostProcessor`，JSR-250，按名字 |
| `@Value` | 字段 / 构造器形参 / setter 形参 | 注入 `${配置项}` 或 SpEL `#{表达式}` |
| `@Transactional` | 类 / 方法 | `<tx:annotation-driven>` 生成代理，`TransactionInterceptor` 开/提交/回滚 |
| `@Scope` | 类 / `@Bean` 方法 | singleton / prototype / request / session |
| `@PostConstruct` `@PreDestroy` | 方法 | JSR-250，初始化 / 销毁回调 |

## 3. SpringMVC 注解（子容器，spring-webmvc）

| 注解 | 写在哪 | 谁解析 / 作用 |
|---|---|---|
| `@Controller` | 类 | 处理器 Bean（同时是 `@Component`），被 `component-scan` 扫到 |
| `@RestController` | 类 | `@Controller` + `@ResponseBody`，返回值直接写响应体 |
| `@RequestMapping` | 类 / 方法 | `RequestMappingHandlerMapping` 建 URL 前缀 + URL→方法映射 |
| `@GetMapping` `@PostMapping` `@PutMapping` `@DeleteMapping` | 方法 | `@RequestMapping` 的 method 简写 |
| `@PathVariable` | 形参 | `PathVariableMethodArgumentResolver`，取 `{}` 模板变量 |
| `@RequestParam` | 形参 | `RequestParamMethodArgumentResolver`，取 query / form |
| `@RequestBody` | 形参 | `RequestResponseBodyMethodProcessor` + `HttpMessageConverter`（Jackson） |
| `@ResponseBody` | 方法 / 类 | 返回值交 `HttpMessageConverter` 写出去 |
| `@ModelAttribute` | 形参 / 方法 | 表单或 URL 参数绑定成对象 |
| `@ControllerAdvice` | 类 | 全局增强（异常、数据绑定、模型） |
| `@ExceptionHandler` | 方法 | `ExceptionHandlerExceptionResolver`，具体异常类型优先 |
| `@ResponseStatus` | 方法 / 类 | 指定状态码 |
| `@CrossOrigin` | 类 / 方法 | 加 CORS 响应头 |

课程实证：[`StudentController.java:32`](../../课程/10/code/springmvc/src/main/java/com/springmvc/controller/StudentController.java#L32) `@RestController`；[`ParameterController.java:98`](../../课程/10/code/springmvc/src/main/java/com/springmvc/controller/ParameterController.java#L98) `@RequestBody`。

## 4. MyBatis 注解（持久层，Mapper 代理）

| 注解 | 写在哪 | 谁解析 / 作用 |
|---|---|---|
| `@Mapper` | 接口 | 标记为 Mapper，由 `MapperScannerConfigurer`（XML）或 `@MapperScan`（注解）生成代理 Bean |
| `@MapperScan` | 配置类 | 批量扫描 Mapper 包（Spring Boot 常用） |
| `@Select` `@Insert` `@Update` `@Delete` | 接口方法 | `MapperAnnotationBuilder` 把注解 SQL 转成 `MappedStatement` |
| `@Param` | 接口方法形参 | `ParamNameResolver` 给参数命名，供 `#{}` / `test` / `collection` 引用 |
| `@Results` `@Result` | 方法 | 结果映射，等价 XML 的 `<resultMap>` |
| `@One` `@Many` | `@Result` 内 | 嵌套一对一 / 一对多查询 |
| `@Options` | 方法 | `useGeneratedKeys` / `keyProperty` / `timeout` 等单条语句配置 |
| `@SelectKey` | 方法 | 主键获取（序列、`LAST_INSERT_ID()`） |
| `@Alias` | 类 | 类型别名，等价 `<typeAlias>` |
| `@CacheNamespace` | 接口 | 二级缓存 |
| `@MapKey` | 方法 | 多行结果按某列转 `Map` |

本工程的 `StudentMapper` **没有** `@Mapper`：[`StudentMapper.java:22`](../../课程/11/code/ssm/src/main/java/com/ssm/mapper/StudentMapper.java#L22) 只写了 `@Param("id")`，接口是靠 `MapperScannerConfigurer` 整包扫出来的；[`UserMapper.java:7`](../../课程/8/code/Spring/src/main/java/com/Spring/dao/annotation/UserMapper.java#L7) 那版才显式标了 `@Mapper`。两种写法都能跑，区别是「谁负责注册」。

MyBatis-Plus 是第三家（叠在 MyBatis 之上，语句注解仍归 MyBatis），它的映射注解全在**实体类 / 字段**上，见 §5。

## 5. MyBatis-Plus 注解（第三家：实体 ↔ 表）

MP 不是另一套 MyBatis，而是在它上面叠了一层：**`@Select` 那些语句注解仍归 MyBatis**，MP 只认**实体类上的映射注解**。`TableInfoHelper` 在构建 `MybatisSqlSessionFactoryBean` 时把实体解析成 `TableInfo`（列名、主键策略、逻辑删除、自动填充、乐观锁、结果映射），之后 `BaseMapper` / `IService` / `Wrapper` 的所有 SQL 都按这份 `TableInfo` 生成。

| 注解 | 写在哪 | 谁解析 / 作用 |
|---|---|---|
| `@TableName` | 实体类 | 绑定表名；`autoResultMap = true` 让 JSON / TypeHandler 字段能自动映射 |
| `@TableId` | 主键字段 | 主键列 + 策略：`AUTO`（数据库自增）、`INPUT`（手填）、`ASSIGN_ID`（雪花，**默认**）、`ASSIGN_UUID`、`NONE`（跟随全局 `id-type`） |
| `@TableField` | 普通字段 | 列名、`exist = false`（不是列）、`select = false`（列在但默认不查）、`fill`（自动填充时机）、`updateStrategy` / `insertStrategy`（null 是否进 SQL）、`typeHandler`、`jdbcType` |
| `@TableLogic` | 逻辑删除字段 | 删除改写 UPDATE、查询自动加 `deleted = 0`；可配 `value` / `delval` |
| `@Version` | 整型版本字段 | 乐观锁：UPDATE 带 `WHERE version = 旧值` 并自增；**必须**注册 `OptimisticLockerInnerInterceptor` |
| `@OrderBy` | 字段 | 内置查询的默认排序，`sort` 定优先级 |
| `@KeySequence` | 主键字段 | Oracle / PG 序列，配合 `IdType.INPUT` |
| `@EnumValue` | 枚举成员 | 存库用该成员的值，而不是 `name()` / `ordinal()` |

`fill` 的取值不是注解而是枚举 `FieldFill`：`INSERT` / `UPDATE` / `INSERT_UPDATE`；真正干活的是你自己实现的 `MetaObjectHandler`——没有这个实现类，`fill` 静默不生效。

MP 还有一半配置根本不在注解上：

| 配置 | 位置 | 说明 |
|---|---|---|
| 主键默认策略 | `mybatis-plus.global-config.db-config.id-type` | 决定没写 `@TableId(type)` 时用哪种 |
| 表前缀 | 同上 `table-prefix` | 如 `t_`，可免写 `@TableName` |
| 逻辑删除字段名 | 同上 `logic-delete-field` | 全局指定后字段上可不写 `@TableLogic` |
| 分页 | `PaginationInnerInterceptor` | 不注册则 `Page` 查询不分页 |
| 乐观锁 | `OptimisticLockerInnerInterceptor` | 不注册则 `@Version` 不生效 |
| 全表更新拦截 | `BlockAttackInnerInterceptor` | 拦住没有 where 的 update / delete |

三个易混：

- `@TableField(exist = false)` 是「表里没这列」；`@Transient` 是 JPA 的，MP 不认，照旧当列 → `Unknown column`。
- `@TableField(select = false)` 是「列在、默认不查」；`exist = false` 是「列根本没有」。
- `@TableLogic` 只对 MP 内置方法生成的 SQL 生效；自己写 XML 的 select 要手动加 `deleted = 0`。

归属判定：MP 的映射注解写在**实体**上，写在 Mapper 接口上一律无效（`MapperAnnotationBuilder` 只读语句注解）；而 `@MapperScan` 属于 mybatis-spring，`@Select` 属于 MyBatis，三者别混。

## 6. 六组同名不同家

### 6.1 两套 `${}`

- 出现在 `@Value("${sms.key}")`、XML 配置里 → **Spring**，`PropertySourcesPlaceholderConfigurer` 在**创建 Bean 时**用配置值替换；
- 出现在 mapper XML 的 SQL 里（`${tableName}`）→ **MyBatis**，`TextSqlNode` 在**拼 SQL 时**做文本替换。

同一个记号，看它落在谁的解析上下文里；两层不会互抢。

### 6.2 两套 `#{}`

- MyBatis：参数占位符，产出 `?` + `ParameterMapping`；
- Spring SpEL：表达式，如 `@Value("#{2 * 3}")`。

### 6.3 `@Param` 与 `@Value`

都出现在「参数前面」这个位置，但一个是 MyBatis 的命名（`ParamNameResolver`），一个是 Spring 的注入（`AutowiredAnnotationBeanPostProcessor`）。写在 Mapper 接口参数上的 `@Value` 不生效——Mapper 是 JDK 动态代理，没有 Spring 注入点。详见自用笔记 5.7。

### 6.4 `@Mapper` 与 `@Repository`

- `@Repository` 是 Spring 的 stereotype：作用是让持久层抛出的异常转成 `DataAccessException`；
- 标在**接口**上没有实例化效果——组件扫描只挑具体类，接口不会被 new；
- Mapper 接口的实例来自 `MapperFactoryBean`（`MapperScannerConfigurer` 注册的 `FactoryBean`），与 `@Repository` 无关。「能跑」是因为另有代理，不是因为标了这个注解。

### 6.5 四个取参注解

| 注解 | 数据从哪来 | 典型请求 |
|---|---|---|
| `@PathVariable` | URL 模板 `{}` | `GET /emp/5` |
| `@RequestParam` | query string / form 表单 | `GET /emp?id=5` |
| `@RequestBody` | 请求体（JSON/XML），整个 body 交 `HttpMessageConverter` | `POST /emp` + JSON |
| `@ModelAttribute` | 表单 / URL 参数按属性名绑定成对象 | `POST /emp?name=a&age=1` |

### 6.6 `@Transactional` 与 MyBatis 事务管理器

`@Transactional` 是 Spring 的（spring-tx），靠代理生效；MyBatis 自己的 `<transactionManager type="JDBC|MANAGED">` 在 Spring 集成后被 `SpringManagedTransaction` 顶掉——`MANAGED` 的 `commit()/rollback()` 是空实现，真正的提交由 `DataSourceTransactionManager` 做。所以 SSM 里查事务问题，先看 `@Transactional` 和 `<tx:annotation-driven/>`，而不是 `mybatis-config.xml`。

## 7. 一次请求：注解依次在哪一层生效

```java
@RestController                                    // SpringMVC：@Controller + @ResponseBody
@RequestMapping("/emp")                            // SpringMVC：URL 前缀
public class EmpController {

    @Autowired                                     // Spring：按类型注入
    private EmpService service;

    @GetMapping("/{id}")                           // SpringMVC：GET /emp/{id}
    public Emp get(@PathVariable Integer id) {     // SpringMVC：取路径变量
        return service.get(id);                    // 返回对象 → Jackson 写 JSON
    }
}
```

```java
@Service                                           // Spring：component-scan 注册
public class EmpServiceImpl implements EmpService {

    @Autowired                                     // Spring：注入 Mapper 代理
    private EmpMapper mapper;

    @Override
    @Transactional(rollbackFor = Exception.class)  // Spring：代理开启事务
    public Emp get(Integer id) {
        return mapper.findById(id);
    }
}
```

```java
public interface EmpMapper {                       // MyBatis：代理由 MapperScannerConfigurer 生成
    @Select("SELECT * FROM emp WHERE id = #{id}")   // MyBatis：注解 SQL → MappedStatement
    Emp findById(@Param("id") Integer id);          // MyBatis：参数命名
}
```

链路顺序：

| 时刻 | 谁在干活 | 读的是哪个注解 |
|---|---|---|
| 容器启动 | `ClassPathBeanDefinitionScanner` | `@Service` `@Repository` `@Component` |
| 容器启动 | `MapperScannerConfigurer` | 扫描 mapper 包（`@Mapper` 可选） |
| 容器启动 | `RequestMappingHandlerMapping` | `@Controller` `@RequestMapping` `@GetMapping` |
| 容器启动 | `tx:annotation-driven` | 为 `@Transactional` 建代理 |
| 请求到达 | `DispatcherServlet` → `HandlerMapping` | 匹配 URL，选出方法 |
| 参数绑定 | `HandlerAdapter` 里的各 `ArgumentResolver` | `@PathVariable` `@RequestParam` `@RequestBody` |
| 方法执行 | `MapperProxy` → `MapperMethod` | `@Select` + `#{}` + `@Param` |
| 返回 | `HttpMessageConverter` | `@ResponseBody` / `@RestController` |
| 出异常 | `ExceptionHandlerExceptionResolver` | `@ControllerAdvice` `@ExceptionHandler` |

## 8. 静默失效的几种写法

| 写法 | 结果 |
|---|---|
| `@Value` 标在 Mapper 接口形参上 | 不注入，参数为 `null` |
| `@Repository` 标在 Mapper 接口上 | 不报错，但也不产生 Bean（实例来自 `MapperFactoryBean`） |
| `@RequestMapping` 标在 `@Service` 上 | 不报错，永不匹配（没有 `@Controller`，不会被 `HandlerMapping` 收录） |
| `@Transient`（JPA）标在 MP 实体字段上 | MP 不认，照旧当列 → `Unknown column 'xxx' in 'field list'` |
| `@Version` 但没注册 `OptimisticLockerInnerInterceptor` | 注解在、SQL 不带 `WHERE version = 旧值`，乐观锁形同虚设 |
| `@TableField(fill = …)` 但没实现 `MetaObjectHandler` | 字段一直是 `null`，静默不填 |
| `@TableLogic` + 自己写的 XML select | 自动加 `deleted = 0` 只发生在 MP 内置方法上，手写 SQL 要自己带条件 |

另外两个「看起来像注解问题」的坑：

- **包扫错**：`component-scan` 写成 `com.ssm.service`，Controller 在 `com.ssm.controller` → 404 或 `NoSuchBeanDefinitionException`；
- **Mapper 没扫**：漏了 `MapperScannerConfigurer` / `@MapperScan` → 首次调用抛 `BindingException: Invalid bound statement (not found)`。

## 9. 考前速查

| 问题 | 一句话 |
|---|---|
| 注解归谁 | 谁解析它归谁；谁扫描到它，它就在哪个容器 |
| `@Service` / `@Controller` 的区别 | 都是 `@Component` 的特化，只有 `@Controller` 会被 `RequestMappingHandlerMapping` 收录 |
| `@RestController` | `@Controller` + `@ResponseBody`，返回值直接写 body |
| `@Autowired` vs `@Resource` | 按类型 + 可 `@Qualifier` vs 按名字（JSR-250） |
| `@Param` 写哪 | Mapper 接口形参前，一个参数一个 |
| `@Value` 写哪 | Bean 的字段 / 构造器形参 / setter 形参 |
| `@Mapper` 可以省吗 | 可以，只要 `MapperScannerConfigurer` / `@MapperScan` 扫到了接口 |
| `@Transactional` 靠什么 | 代理 + `<tx:annotation-driven/>`；MyBatis 的事务管理器不再主导 |
| 父子容器 | 子能见父、父不能见子 |
| 两套 `${}` | 配置里归 Spring，SQL 里归 MyBatis |
| `@TableField(exist = false)` | 表里没这列，MP 生成 SQL 完全不带上它；`@Transient` 是 JPA 的，MP 不认 |
| `@TableId(type)` 默认 | `ASSIGN_ID`（雪花）；要用数据库自增得显式写 `AUTO` |
| MP 三个插件 | 分页 `PaginationInnerInterceptor`、乐观锁 `OptimisticLockerInnerInterceptor`、防全表 `BlockAttackInnerInterceptor` |

---

> 相关：`../01-Spring-IoC与Bean.md`（组件注解与三类 DI）、`../03-MyBatis.md`（Mapper 两种开发与 `#{}`/`${}`）、`../05-SpringMVC.md`（参数绑定与全局异常）、`../06-SSM整合与简答改错.md`（父子容器 + 四件套）；逐题口径见 `../../自用笔记.md` 第 5 章。
