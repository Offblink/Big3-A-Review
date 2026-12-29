# IoC 与 DI（20 题）

> 篇目 1/6 · 上一篇：（已是第一篇） · 下一篇：[AOP](02-AOP.md) · [返回索引](README.md)
> 范围：Bean 定义与注解、DI 三种方式、`@Autowired`/`@Qualifier`/`@Resource`、作用域、容器、`@Configuration`/组件扫描。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 63. 第7题 解决@Autowired同类 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113458201.jpg)

**解答**：C（配合@Qualifier("beanName")指定名称）

**解析**：当同一类型存在多个Bean时，可配合@Qualifier注解按名称指定要注入的具体Bean。

- A ❌ 删除多余的 Bean 会直接毁掉多实现并存的设计，Spring 并未要求用删除来消除注入歧义
- B ❌ @Transactional 只负责声明事务边界，与"同类型多 Bean 该注入哪一个"无关
- C ✅ 用 @Qualifier("beanName") 按 Bean 名称收窄候选，正好消解按类型注入的歧义
- D ❌ @Scope 设定 singleton/prototype 等作用域，不参与在多个候选 Bean 之间做选择

## 64. 标注持久层DAO的注解 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113520890.jpg)

**解答**：B（@Repository）

**解析**：@Repository用于将数据访问层（DAO）类识别为Bean。

- A ❌ @Service 的语义是业务逻辑层服务，并不专门对应 DAO
- B ✅ @Repository 专门标识持久层（DAO）组件，还会把底层异常转译为 DataAccessException
- C ❌ @Controller 标注 Web 控制层，负责接收请求并转发
- D ❌ @Component 是通用组件注解，不带持久层的专门语义

## 65. 第9题 Spring主流依赖注入方式 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113536039.jpg)

**解答**：A（构造器注入、Setter 注入、字段注入）

**解析**：Spring官方和主流认知中的三种注入方式是构造器注入、Setter注入和字段注入。

- A ✅ 构造器注入、Setter 注入、字段注入正是 Spring 主流的三种依赖注入方式
- B ❌ "静态注入/动态注入/反射注入"不是 Spring 的注入方式划分，静态字段也无法被容器常规注入
- C ❌ singleton/prototype/session 是 Bean 作用域，不是注入方式
- D ❌ XML、JSON、YAML 只是配置文件的载体格式，不是注入方式的分类

## 66. 第10题 XML中bean标签属性含义

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113554916.jpg)

**解答**：C（Bean 的唯一标识与 Bean 的全限定类名）

**解析**：id用于唯一标识Bean，class用于指定Bean的全限定类名。

- A ❌ 文件名与路径属于资源定位概念，<bean> 的 id/class 都不是路径
- B ❌ class 要写全限定类名而不是类名，且与方法名无关
- C ✅ id 是 Bean 的唯一标识，class 指定其全限定类名
- D ❌ 表名与列名是数据库概念，与 <bean> 的属性无关

## 67. 第12题 不是Spring声明Bean

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113610571.jpg)

**解答**：B（-1）

**解析**：在类中直接new对象是手动实例化，不受Spring容器管理，不属于声明Bean的方式。

- A ❌ 这恰恰是声明 Bean 的方式：@Configuration 类中 @Bean 方法的返回值会注册为容器 Bean
- B ✅ 在类中直接 new 属于手动实例化，对象完全绕开容器，算不上声明 Bean
- C ❌ @Component 等注解被组件扫描到后即注册为 Bean，属于声明方式
- D ❌ XML 中 <bean> 定义是最经典的声明 Bean 方式

## 69. 第14题 IoC本质判断

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113652852.jpg)

**解答**：正确

**解析**：IoC即控制反转，本质是将对象创建与依赖装配的控制权交由Spring容器。

## 70. 第15题 构造器注入的特点判断

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113702064.jpg)

**解答**：正确

**解析**：构造器注入通过构造方法传参，能确保依赖对象在实例化时完成初始化，避免为 null，且属性可设为 final，有利于对象不可变性。

## 72. 第17题 Spring Bean的作用 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113726655.jpg)

**解答**：A（创建一个全新的实例）

**解析**：prototype作用域下，每次请求都会创建一个新的Bean实例。

- A ✅ prototype 下每次 getBean 都新建一个实例，容器不缓存
- B ❌ 不会返回 null，prototype 只是不复用实例
- C ❌ 返回同一实例是 singleton 的行为，与 prototype 相反
- D ❌ 获取 prototype Bean 不会抛异常，正常返回新对象

## 76. 第21题 依赖注入 DI 的定义

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113834424.jpg)

**解答**：B（容器在创建 Bean 时自动把它依赖的对象注入进来）

**解析**：依赖注入是指容器在创建Bean时，自动将其依赖的对象注入进来。

- A ❌ 编译期把依赖打进 jar 只是依赖打包，不涉及由容器装配对象
- B ✅ 容器创建 Bean 时自动把其依赖对象注入进来，这正是 DI 的定义
- C ❌ 前端传递参数属于请求参数绑定，与 DI 无关
- D ❌ 运行时从数据库加载数据是持久化行为，不是依赖注入

## 78. 第24题 Spring IoC容器常用 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113913095.jpg)

**解答**：D（BeanFactory 与 ApplicationContext）

**解析**：BeanFactory是底层基础接口，ApplicationContext是其常用高级子接口。

- A ❌ FactoryBean 是创建复杂 Bean 的工厂扩展点，BeanPostProcessor 是初始化前后处理器，都不是容器实现
- B ❌ Session 与 SessionFactory 属于 Hibernate 等持久层 API，不是 IoC 容器
- C ❌ Context 与 Dispatcher 并非 Spring IoC 的容器接口对，DispatcherServlet 是 MVC 前端控制器
- D ✅ BeanFactory 是容器基础接口，ApplicationContext 是其最常用的高级子接口

## 80. 第26题 @Configuration

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113943088.jpg)

**解答**：C（声明配置类，@Bean 方法返回值注册为容器 Bean）

**解析**：@Configuration声明配置类，@Bean将方法返回值注册为Spring容器中的Bean。

- A ❌ 开启事务管理靠 @EnableTransactionManagement 或 <tx:annotation-driven/>，不是这对注解
- B ❌ 自动创建数据库连接是 DataSource 的职责，@Bean 只负责注册返回值
- C ✅ @Configuration 声明配置类，@Bean 把方法返回值注册为容器中的 Bean
- D ❌ 声明切面用 @Aspect，与 @Configuration/@Bean 组合无关

## 84. 第30题 Autowired注解装配方

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114026148.jpg)

**解答**：错

**解析**：@Autowired默认按类型装配，名称仅作辅助，并非只能按名称。

## 92. 第39题 ApplicationContext

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114304644.jpg)

**解答**：B

**解析**：BeanFactory是延迟加载，ApplicationContext启动时创建所有单例Bean。

- A ❌ ApplicationContext 同样支持依赖注入，这是容器本身的基本能力
- B ✅ ApplicationContext 启动时预实例化所有单例 Bean，BeanFactory 延迟到 getBean 才创建
- C ❌ 功能更丰富的是 ApplicationContext，这里说反了
- D ❌ 两者并不等价，ApplicationContext 继承并扩展了 BeanFactory

## 93. 第40题 Spring框架最核心特性

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114313529.jpg)

**解答**：D（正确）

**解析**：Spring框架最核心的特性是IoC（控制反转）和AOP（面向切面编程）。

- A ❌ 前端模板引擎（如 Thymeleaf）只是可选集成，不是核心特性
- B ❌ MVC 分层与视图渲染由 Spring MVC 模块提供，属上层应用
- C ❌ 数据库连接池管理是数据访问层的配套能力，并非核心特性
- D ✅ IoC 与 AOP 是 Spring 最核心的两大特性

## 95. 第42题 Spring默认作用域判断 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114328583.jpg)

**解答**：正确

**解析**：Spring中Bean默认作用域确实是singleton，容器中每个Bean只有一个实例，说法正确。

## 96. 第43题 启用注解组件扫描配置标签

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114346420.jpg)

**解答**：C（<context:component-scan base-package="..."/>）

**解析**：context:component-scan 标签用于开启组件扫描，base-package 指定扫描包。

- A ❌ <mvc:annotation-driven/> 开启的是 Spring MVC 注解（如 @RequestMapping）支持
- B ❌ 手写 <bean class="Scanner"/> 只是注册一个普通 Bean，不能完成包扫描
- C ✅ <context:component-scan base-package="..."/> 开启组件扫描并指定扫描包
- D ❌ <tx:annotation-driven/> 开启的是注解式事务管理

## 99. 第47题 @Value注解的作用 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114435615.jpg)

**解答**：A（将配置文件中的属性值注入到字段）

**解析**：@Value("${jdbc.url}")用于读取配置文件中的属性值并注入到对应字段。

- A ✅ @Value("${jdbc.url}") 读取配置文件里的属性值并注入到字段
- B ❌ 它不做属性扫描，${} 占位符的解析靠 PropertySourcesPlaceholderConfigurer
- C ❌ 它只是取出 JDBC URL 的值，并不声明数据库 URL
- D ❌ 注入另一个 Bean 要用 @Autowired/@Resource，而不是 @Value

## 100. 第49题 Spring注解派生与组件扫 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114454783.jpg)

**解答**：正确

**解析**：@Service、@Repository、@Controller均组合了@Component，可被组件扫描识别。

## 104. 第53题 Spring Bean 默认

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114556870.jpg)

**解答**：A（singleton）

**解析**：Spring 框架中 Bean 默认的作用域是 singleton（单例）。

- A ✅ 默认作用域是 singleton，容器内每个 Bean 只有一个共享实例
- B ❌ prototype 需显式声明，并非默认值
- C ❌ request 只适用于 Web 请求范围，无法作为全局默认
- D ❌ session 只适用于 Web 会话范围，同样不是默认

## 105. 第54题 @Resource注解匹配顺

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114602986.jpg)

**解答**：对

**解析**：@Resource是JDK提供，默认先按名称匹配，名称找不到再按类型匹配。

---

> 上一篇：（已是第一篇） · 下一篇：[AOP](02-AOP.md) · [返回索引](README.md)
