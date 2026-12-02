# Spring IoC / Bean

> 篇目 2/8 · 上一篇：[考试说明与材料缺口（老师原话 · 命题清单 · 代码补漏）](00-考试说明与材料缺口.md) · 下一篇：[Spring AOP 与事务](02-Spring-AOP与事务.md) · [返回索引](README.md)
> 范围：§1–4（IoC/DI、Bean 构造与属性注入、自动装配与注解、生命周期）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 1. IoC 与 DI（依赖注入 + 控制反转）

**题型**：选择题“依赖注入 + 控制反转 -> IOC：注解”

**定义（背这段）**

- **IoC（Inversion of Control，控制反转）**：对象的**创建权、依赖装配权**从业务代码转移给 Spring 容器。它是**目标**。
- **DI（Dependency Injection，依赖注入）**：容器把依赖对象“送进”目标对象。它是实现 IoC 的**手段**。
- 一句话：**IoC 是思想，DI 是实现；注解是声明方式。**
- 注解实现三件套：`@Component`（把类注册成 Bean）→ `@Autowired`（按类型注入）→ `@Qualifier`（同类型多个时按名字）。
- 容器接口：`BeanFactory`（顶层、懒加载）→ `ApplicationContext`（子接口、启动即创建单例，实际使用）。实现类 `ClassPathXmlApplicationContext`（XML）/ `AnnotationConfigApplicationContext`（注解配置类）。

**代码落点 1：注解声明 Bean + Setter 注入**

源码：[`Car.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/Car.java#L10-L19>)　**L10–L19、L36–L67**

```java
@Component("carBySetter")
public class Car {
```

```java
    @Value("比亚迪")
    public void setBrand(String brand) {
        this.brand = brand;
    }

    @Value("秦PLUS")
    public void setModel(String model) {
        this.model = model;
    }

    @Value("128000")
    public void setPrice(int price) {
        this.price = price;
    }

    @Autowired
    @Qualifier("wheelSingleton")
    public void setWheel(Wheel wheel) {
        this.wheel = wheel;
        System.out.println("  [Car] @Autowired + @Qualifier 注入 Wheel -> " + wheel.getType());
    }
```

**代码落点 2：`@Primary`、`@Scope`、`@Value` 字段注入**

源码：[`Wheel.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/Wheel.java#L8-L17>)　**L8–L17**

```java
@Component("wheelSingleton")
@Primary
@Scope("singleton")
public class Wheel {

    @Value("米其林")
    private String type;

    @Value("17")
    private int size;
```

**代码落点 3：注解配置类（替代 XML 根标签与 component-scan）**

源码：[`SpringAnnotationConfig.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/SpringAnnotationConfig.java#L17-L34>)　**L17–L34**

```java
@Configuration
@ComponentScan(basePackages = "com.Spring.Ioc.Annotation")
public class SpringAnnotationConfig {

    public SpringAnnotationConfig() {
        System.out.println("  [SpringAnnotationConfig] 构造器被调用");
    }

    @Bean(name = "wheelPrototype")
    @Scope("prototype")
    public Wheel wheelPrototype() {
        return new Wheel("固特异", 18);
    }

    @Bean(name = "carLifecycle")
    public Car carLifecycle() {
        return new Car("保时捷", "911", 1500000);
    }
```

**易错点**

- `@Autowired` 默认**按类型**；同类型多个会报 `NoUniqueBeanDefinitionException`，必须 `@Qualifier("id")` 或 `@Primary`。
- `@Value` 只能注入**值类型**；集合/对象要靠 `@Bean` 方法或 `@Autowired`。
- 只写 `@Component` 不写扫描（`@ComponentScan` 或 `<context:component-scan>`），Bean 不会进容器。

---

## 2. Bean 的构造与属性注入（XML / 注解两套写法）

**题型**：选择题“Java bean 构造 注解”；填空题“构造器、getter/setter、xml 与注解的写法”

**定义（背这段）**

- Spring 创建 Bean 的两条路：
  1. **无参构造 + Setter 注入**：容器先 `new`（必须有无参构造器），再逐个调 `setXxx()`。XML 用 `<property name value/ref>`；注解用 `@Value` / `@Autowired` 标在 setter 上。
  2. **构造器注入**：容器直接调有参构造。XML 用 `<constructor-arg>`（可加 `index` 指定位置）；注解可把 `@Autowired` 标在构造器上（Spring 4.3 起单构造器可省略）。
- `value` 注入**值类型**；`ref` 注入**另一个 Bean**（按 id）。
- 注解方式下，字段注入、setter 注入、构造器注入都算 DI；**构造器注入最推荐**（字段可 `final`、便于单测）。
- **getter/setter 不是 Spring 必需**：只有当你要用 setter 注入、或要让框架/EL 读属性时才需要。

**代码落点 1：XML 的 setter 注入与构造器注入**

源码：[`ioc-beans.xml`](<../课程/8/code/Spring/src/main/resources/springioc/ioc-beans.xml#L20-L43>)　**L20–L43**

```xml
    <!-- ============ 1. 无参构造 + Setter 注入值类型 ============ -->

    <bean id="carBySetter" class="com.Spring.Ioc.xml.Car">
        <property name="brand" value="比亚迪"/>
        <property name="model" value="秦PLUS"/>
        <property name="price" value="128000"/>
    </bean>

    <!-- ============ 2. 构造器注入值类型 ============ -->

    <bean id="carByConstructor" class="com.Spring.Ioc.xml.Car">
        <constructor-arg value="特斯拉"/>
        <constructor-arg value="Model 3"/>
        <constructor-arg value="259900"/>
    </bean>

    <!-- ============ 3. Setter + ref 注入引用类型 ============ -->

    <bean id="carWithWheelRef" class="com.Spring.Ioc.xml.Car">
        <property name="brand" value="宝马"/>
        <property name="model" value="3系"/>
        <property name="price" value="320000"/>
        <property name="wheel" ref="wheelSingleton"/>
    </bean>
```

**代码落点 2：Car 的三个构造器与 setter（被上面的 XML 调用）**

源码：[`Car.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/xml/Car.java#L11-L28>)　**L11–L28**

```java
    public Car() {
        System.out.println("  [Car] 无参构造器");
    }

    public Car(String brand, String model, int price) {
        this.brand = brand;
        this.model = model;
        this.price = price;
        System.out.println("  [Car] 三参构造器 -> " + brand + " " + model);
    }

    public Car(String brand, String model, int price, Wheel wheel) {
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.wheel = wheel;
        System.out.println("  [Car] 四参构造器 -> " + brand + " " + model);
    }
```

源码：[`Car.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/xml/Car.java#L30-L44>)　**L30–L44**

```java
    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public void setWheel(Wheel wheel) {
        this.wheel = wheel;
    }
```

**代码落点 3：注解版对应写法（`@Value` 标 setter）**

见第 1 节 `Car.java` L26–L46。**同一个 `Car` 类，XML 版在 `Ioc.xml` 包（无注解），注解版在 `Ioc.Annotation` 包（有注解）**，两套代码并存、包名不同，是课件刻意做的左右对照。

**易错点**

- 用 `<property>` 做 setter 注入时，类**必须有无参构造器**；否则容器实例化就失败。
- `<constructor-arg>` 不写 `index` 时按**声明顺序**匹配；参数类型有歧义时容易选错构造器。课件用 3 个 `<constructor-arg>` 命中三参构造器、4 个 + `index` 命中四参构造器。
- `resultType` 与本题无关，别混。

---

## 3. 自动装配 3 种 + Spring 注解全集

**题型**：多选题“自动装配：3 种”；填空题“spring 注解（all）”

### 3.1 自动装配 3 种（材料缺口，按标准答案）

| 方式 | XML 写法 | 规则 | 注解等价物 |
|---|---|---|---|
| **byName** | `<bean autowire="byName">` | 按属性名找同 id 的 Bean | `@Autowired` + `@Qualifier("id")` |
| **byType** | `<bean autowire="byType">` | 按属性类型找唯一 Bean；多个则报错 | `@Autowired`（默认按类型） |
| **constructor** | `<bean autowire="constructor">` | 按构造器参数类型装配 | 构造器上的 `@Autowired` |

> 课件第 8 章**没有** XML `autowire` 示例（见 0.1）。考试若问“3 种”，写 `byName / byType / constructor`；若问“注解怎么自动装配”，写 `@Autowired` 按类型 + `@Qualifier` 按名字 + `@Resource` 按名字（JSR-250）。

### 3.2 注解全集（课件第 8 章速查表 + 第 9/10/11 章补充）

| 注解 | 位置 | 作用 | 课件证据 |
|---|---|---|---|
| `@Configuration` | 类 | 声明配置类（本身也是 Bean） | `SpringAnnotationConfig.java` L17 |
| `@ComponentScan(basePackages=…)` | 类 | 扫描 `@Component` 家族 | 同文件 L18 |
| `@Component` / `@Controller` / `@Service` / `@Repository` | 类 | 注册 Bean（后三者是 `@Component` 派生） | `Car.java` L8；`StudentServiceImpl.java` L22 |
| `@Bean(name=…)` | 方法 | 方法返回值注册为 Bean | `SpringAnnotationConfig.java` L25–L29 |
| `@Scope("prototype")` | 类/方法 | 作用域 | `Wheel.java` L10；配置类 L26 |
| `@Value("…")` | 字段/Setter | 注入值、`${}` 占位符、SpEL | `Car.java` L26–L39 |
| `@Autowired(required=false)` | 字段/Setter/构造器 | 按类型注入 | `Car.java` L41 |
| `@Qualifier("id")` | 字段/Setter 参数 | 同类型多个时按名字 | `Car.java` L42；`Person.java` L85 |
| `@Primary` | 类 | 同类型多个时的首选 | `Wheel.java` L9 |
| `@PostConstruct` / `@PreDestroy` | 方法 | 初始化/销毁回调（需 JSR-250 依赖） | `Person.java` L89–L97 |
| `@Lazy` | 类/方法 | 延迟初始化 | 速查表（无示例代码） |
| `@PropertySource` | 类 | 加载 properties | `DaoAnnotationConfig.java` L21 |
| `@EnableTransactionManagement` | 类 | 开启注解事务 | `DaoAnnotationConfig.java` L22 |
| `@Transactional` | 类/方法 | 声明式事务 | `StudentServiceImpl.java` L44 |
| `@Aspect` / `@Pointcut` / `@Before` / `@Around` 等 | 类/方法 | AOP | `LogAspect.java` L16–L52 |
| `@EnableAspectJAutoProxy` | 类 | 开启 AOP 自动代理 | `AopAnnotationConfig.java` L9 |
| `@RestController` | 类 | `@Controller` + `@ResponseBody` | `StudentController.java` L32 |
| `@RequestMapping` / `@GetMapping` / `@PostMapping` | 类/方法 | URL 映射 | 同文件 L33/L39 |
| `@RequestParam` / `@PathVariable` / `@RequestBody` / `@RequestHeader` / `@CookieValue` | 参数 | 参数绑定 | `ParameterController.java` L52–L129 |
| `@ControllerAdvice` / `@ExceptionHandler` | 类/方法 | 全局异常 | `GlobalExceptionHandler.java` L27/L31 |

**代码落点：`@Autowired` + `@Qualifier` 按名字注入**

源码：[`Person.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/Person.java#L84-L87>)　**L84–L87**

```java
    @Autowired
    public void setHealthInfo(@Qualifier("healthInfo") Properties healthInfo) {
        this.healthInfo = healthInfo;
    }
```

**得分点**

- 多选“自动装配 3 种”只写 3 个英文单词，别写“字段注入/setter 注入/构造器注入”（那是 DI 的 3 种方式，不是 autowire 的 3 种）。
- 问“Spring 常用注解”，按“注册 Bean / 注入 / 配置 / 事务 / AOP / MVC / 异常”分组写，比流水账好得分。

### 3.3 组件注解四大分类 + 依赖注入三注解（新录音明确）

**组件注解四大分类**（本质都是 `@Component`，只是语义分层，单选第 1 题）：

| 注解 | 所在层 | 作用 | 课程证据 |
|---|---|---|---|
| `@Component` | 通用 | 把任意类注册成 Bean | `Car.java` L10 |
| `@Controller` | 表现层 | 标注 Controller；配合视图解析器 | `StudentController.java` L32（`@RestController` 内含） |
| `@Service` | 业务层 | 标注 Service，语义清晰 | `StudentServiceImpl.java` L22 |
| `@Repository` | 持久层 | 标注 DAO/Mapper；额外把持久层异常转换成 Spring 的 `DataAccessException` | 课件速查表（无独立示例） |

- 四者本质相同：后三个都是 `@Component` 的派生注解，只用于分层和 AOP 切点匹配。
- 别把 `@RestController` 混进“四大组件注解”：它是 `@Controller + @ResponseBody` 的组合注解，属于 MVC。

**依赖注入三注解**（多选第 2 题）：

| 注解 | 来源 | 默认匹配 | 是否带名称 | 说明 |
|---|---|---|---|---|
| `@Autowired` | Spring | **byType** | 不带；可配 `@Qualifier("id")` | 同类型多个会报 `NoUniqueBeanDefinitionException`；`required=false` 可空 |
| `@Qualifier` | Spring | **byName** | **带** `value` | 不能单独完成注入，必须和 `@Autowired`/构造器参数配合 |
| `@Resource` | JSR-250（`javax.annotation`） | 默认 **byName**（字段名/`name`），找不到再 byType | **带** `name` | 第三方标准注解，不依赖 Spring；课堂批注用过 `@Resource(name = "wheelSingleton")` |
| `@Inject` | JSR-330（`javax.inject`） | **byType** | 配 `@Named("id")` | 需要额外依赖；考试见到知道是按类型即可 |

**答“哪个带名称”**：`@Resource(name=…)` 和 `@Qualifier("id")` 带名称；`@Autowired` 本身不带名称（默认按类型），`@Inject` 要配 `@Named`。

**代码落点：`@Autowired` + `@Qualifier` 按名字注入**

源码：[`Person.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/Person.java#L84-L87>)　**L84–L87**

```java
    @Autowired
    public void setHealthInfo(@Qualifier("healthInfo") Properties healthInfo) {
        this.healthInfo = healthInfo;
    }
```

---

## 4. Bean 生命周期

**题型**：多选题“bean 生命周期：构造器、初始化和 getter/setter、xml 与注解的写法”

**定义（老师要的简化版 + 课件完整版）**

老师口径（4 段）：

1. **实例化**：调构造器（反射 `new`）。
2. **属性注入**：调 setter / `@Value` / `@Autowired`（这就是“getter/setter”里的 setter）。
3. **初始化**：`@PostConstruct` → `InitializingBean.afterPropertiesSet()` → `init-method`。
4. **销毁**：`@PreDestroy` → `DisposableBean.destroy()` → `destroy-method`；容器 `close()` 触发。

课件完整 11 步（选择/填空按这个写更稳）：

```text
① 实例化（构造器）
② 属性注入（setter / @Value / @Autowired）
③ BeanNameAware.setBeanName()
④ BeanFactoryAware.setBeanFactory()
⑤ ApplicationContextAware.setApplicationContext()
⑥ BeanPostProcessor.postProcessBeforeInitialization()
⑦ 初始化：@PostConstruct → afterPropertiesSet() → init-method
⑧ BeanPostProcessor.postProcessAfterInitialization()   ← AOP 代理在这里生成
⑨ Bean 就绪，被使用
⑩ 销毁：@PreDestroy → destroy() → destroy-method
⑪ 容器关闭 ctx.close()
```

**代码落点 1：XML 写法（`init-method` / `destroy-method`）**

源码：[`ioc-beans.xml`](<../课程/8/code/Spring/src/main/resources/springioc/ioc-beans.xml#L105-L113>)　**L105–L113**

```xml
    <!-- ============ 7. Bean 生命周期 ============ -->

    <bean id="carLifecycle" class="com.Spring.Ioc.xml.Car"
          init-method="customInit"
          destroy-method="customDestroy">
        <constructor-arg value="保时捷"/>
        <constructor-arg value="911"/>
        <constructor-arg value="1500000"/>
    </bean>
```

**代码落点 2：XML 里被调用的初始化/销毁方法**

源码：[`Car.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/xml/Car.java#L46-L52>)　**L46–L52**

```java
    public void customInit() {
        System.out.println("  [Car] ★ init-method -> " + brand + " " + model);
    }

    public void customDestroy() {
        System.out.println("  [Car] ★ destroy-method -> " + brand + " " + model);
    }
```

**代码落点 3：注解写法（`@PostConstruct` / `@PreDestroy`）**

源码：[`Person.java`](<../课程/8/code/Spring/src/main/java/com/Spring/Ioc/Annotation/Person.java#L89-L97>)　**L89–L97**

```java
    @PostConstruct
    public void init() {
        System.out.println("  [Person] ★ @PostConstruct 初始化 -> " + name);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("  [Person] ★ @PreDestroy 销毁 -> " + name);
    }
```

**代码落点 4：销毁必须 `close()`**

源码：[`SpringXmlIoCTest.java`](<../课程/8/code/Spring/src/test/java/com/Spring/Ioc/xml/SpringXmlIoCTest.java#L101-L105>)　**L101–L105**

```java
        System.out.println("\n===== 8. Bean 生命周期 (init-method / destroy-method) =====");
        System.out.println("  -> " + ctx.getBean("carLifecycle"));

        ctx.close();
    }
```

**易错点**

- `prototype` 作用域的 Bean，容器**只负责创建，不负责销毁**；`close()` 不会调它的 `destroy-method`。
- `@PostConstruct` / `@PreDestroy` 属 JSR-250，缺 `javax.annotation-api` 时**静默不执行**，不报错。
- 生命周期顺序题：初始化内部是 `@PostConstruct` → `afterPropertiesSet()` → `init-method`，别写反。

### 4.2 新录音“七个阶段”与构造/注入/初始化顺序

老师口述“生命周期一共有七个”；课件第 8 章拆成 11 步。**考试按 7 段合并记，细节仍按 11 步展开**：

| 阶段 | 做什么 | 对应课件步骤 |
|---|---|---|
| 1. 实例化 | 调构造器（反射 `new`） | ① |
| 2. 属性注入 | setter / `@Value` / `@Autowired` / 构造器参数 | ② |
| 3. Aware 回调 | `BeanNameAware` → `BeanFactoryAware` → `ApplicationContextAware` | ③④⑤ |
| 4. 初始化前 | `BeanPostProcessor.postProcessBeforeInitialization()` | ⑥ |
| 5. 初始化 | `@PostConstruct` → `afterPropertiesSet()` → `init-method` | ⑦ |
| 6. 初始化后 | `postProcessAfterInitialization()`，AOP 代理在这里生成 | ⑧ |
| 7. 使用 / 销毁 | 使用 → `@PreDestroy` → `destroy()` → `destroy-method` → `ctx.close()` | ⑨⑩⑪ |

**填空必背顺序**：`构造方法 → 属性/参数注入（setter）→ 初始化方法`。不是“构造 → 初始化 → setter”；setter 注入发生在初始化之前。

**代码落点**：见本节 `ioc-beans.xml` L105–L113、`Car.java` L46–L52、`Person.java` L89–L97、`SpringXmlIoCTest.java` L101–L105。

---

> 上一篇：[考试说明与材料缺口（老师原话 · 命题清单 · 代码补漏）](00-考试说明与材料缺口.md) · 下一篇：[Spring AOP 与事务](02-Spring-AOP与事务.md) · [返回索引](README.md)
