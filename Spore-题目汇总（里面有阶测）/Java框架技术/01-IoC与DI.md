# IoC 与 DI（20 题）

> 篇目 1/6 · 上一篇：（已是第一篇） · 下一篇：[AOP](02-AOP.md) · [返回索引](README.md)
> 范围：Bean 定义与注解、DI 三种方式、`@Autowired`/`@Qualifier`/`@Resource`、作用域、容器、`@Configuration`/组件扫描。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 63. 第7题 解决@Autowired同类 ⭐

![题目](../images/20261117-113458201.jpg)

**解答**：C（配合@Qualifier("beanName")指定名称）

**解析**：当同一类型存在多个Bean时，可配合@Qualifier注解按名称指定要注入的具体Bean。

## 64. 标注持久层DAO的注解 ⭐

![题目](../images/20261117-113520890.jpg)

**解答**：B（@Repository）

**解析**：@Repository用于将数据访问层（DAO）类识别为Bean。

## 65. 第9题 Spring主流依赖注入方式 ⭐

![题目](../images/20261117-113536039.jpg)

**解答**：A（构造器注入、Setter 注入、字段注入）

**解析**：Spring官方和主流认知中的三种注入方式是构造器注入、Setter注入和字段注入。

## 66. 第10题 XML中bean标签属性含义

![题目](../images/20261117-113554916.jpg)

**解答**：C（Bean 的唯一标识与 Bean 的全限定类名）

**解析**：id用于唯一标识Bean，class用于指定Bean的全限定类名。

## 67. 第12题 不是Spring声明Bean

![题目](../images/20261117-113610571.jpg)

**解答**：B（-1）

**解析**：在类中直接new对象是手动实例化，不受Spring容器管理，不属于声明Bean的方式。

## 69. 第14题 IoC本质判断

![题目](../images/20261117-113652852.jpg)

**解答**：正确

**解析**：IoC即控制反转，本质是将对象创建与依赖装配的控制权交由Spring容器。

## 70. 第15题 构造器注入的特点判断

![题目](../images/20261117-113702064.jpg)

**解答**：正确

**解析**：构造器注入通过构造方法传参，能确保依赖对象在实例化时完成初始化，避免为 null，且属性可设为 final，有利于对象不可变性。

## 72. 第17题 Spring Bean的作用 ⭐

![题目](../images/20261117-113726655.jpg)

**解答**：A（创建一个全新的实例）

**解析**：prototype作用域下，每次请求都会创建一个新的Bean实例。

## 76. 第21题 依赖注入 DI 的定义

![题目](../images/20261117-113834424.jpg)

**解答**：B（容器在创建 Bean 时自动把它依赖的对象注入进来）

**解析**：依赖注入是指容器在创建Bean时，自动将其依赖的对象注入进来。

## 78. 第24题 Spring IoC容器常用 ⭐

![题目](../images/20261117-113913095.jpg)

**解答**：D（BeanFactory 与 ApplicationContext）

**解析**：BeanFactory是底层基础接口，ApplicationContext是其常用高级子接口。

## 80. 第26题 @Configuration

![题目](../images/20261117-113943088.jpg)

**解答**：C（声明配置类，@Bean 方法返回值注册为容器 Bean）

**解析**：@Configuration声明配置类，@Bean将方法返回值注册为Spring容器中的Bean。

## 84. 第30题 Autowired注解装配方

![题目](../images/20261117-114026148.jpg)

**解答**：错

**解析**：@Autowired默认按类型装配，名称仅作辅助，并非只能按名称。

## 92. 第39题 ApplicationCon

![题目](../images/20261117-114304644.jpg)

**解答**：B

**解析**：BeanFactory是延迟加载，ApplicationContext启动时创建所有单例Bean。

## 93. 第40题 Spring框架最核心特性

![题目](../images/20261117-114313529.jpg)

**解答**：D（正确）

**解析**：Spring框架最核心的特性是IoC（控制反转）和AOP（面向切面编程）。

## 95. 第42题 Spring默认作用域判断 ⭐

![题目](../images/20261117-114328583.jpg)

**解答**：正确

**解析**：Spring中Bean默认作用域确实是singleton，容器中每个Bean只有一个实例，说法正确。

## 96. 第43题 启用注解组件扫描配置标签

![题目](../images/20261117-114346420.jpg)

**解答**：C（<context:component-scan base-package="..."/>）

**解析**：context:component-scan 标签用于开启组件扫描，base-package 指定扫描包。

## 99. 第47题 @Value注解的作用 ⭐

![题目](../images/20261117-114435615.jpg)

**解答**：A（将配置文件中的属性值注入到字段）

**解析**：@Value("${jdbc.url}")用于读取配置文件中的属性值并注入到对应字段。

## 100. 第49题 Spring注解派生与组件扫 ⭐

![题目](../images/20261117-114454783.jpg)

**解答**：正确

**解析**：@Service、@Repository、@Controller均组合了@Component，可被组件扫描识别。

## 104. 第53题 Spring Bean 默认

![题目](../images/20261117-114556870.jpg)

**解答**：A（singleton）

**解析**：Spring 框架中 Bean 默认的作用域是 singleton（单例）。

## 105. 第54题 @Resource注解匹配顺

![题目](../images/20261117-114602986.jpg)

**解答**：对

**解析**：@Resource是JDK提供，默认先按名称匹配，名称找不到再按类型匹配。

---

> 上一篇：（已是第一篇） · 下一篇：[AOP](02-AOP.md) · [返回索引](README.md)
