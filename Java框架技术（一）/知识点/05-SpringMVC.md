# SpringMVC

> 篇目 6/7 · 上一篇：[MyBatis-Plus](04-MyBatis-Plus.md) · 下一篇：[SSM 整合与简答改错](06-SSM整合与简答改错.md) · [返回索引](README.md)
> 范围：§19–24（四大核心与流程、Controller/JSON、参数绑定、ModelAndView、拦截器、全局异常）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 19. MVC 四大核心组件与执行流程

**题型**：选择题“mvc 四大核心：如何定义”

**定义（背这段）**

| 组件 | 作用 | 注解方式怎么来 | XML 方式怎么定义 |
|---|---|---|---|
| **DispatcherServlet** | 前端控制器，所有请求的统一入口 | `web.xml` 注册 Servlet | 同左 |
| **HandlerMapping** | 按 URL 找 Handler（Controller 方法） | `<mvc:annotation-driven>` 自动注册 `RequestMappingHandlerMapping` | `<bean class="...BeanNameUrlHandlerMapping"/>`（bean 名即 URL） |
| **HandlerAdapter** | 调用 Handler，完成参数绑定/返回值处理 | 同上自动注册 `RequestMappingHandlerAdapter` | `DispatcherServlet` 默认注册 `SimpleControllerHandlerAdapter`（实现 `Controller` 接口时） |
| **ViewResolver** | 逻辑视图名 → 物理 JSP 路径 | `<bean class="InternalResourceViewResolver">` + prefix/suffix | 同左 |

**执行流程**：

```text
浏览器 → DispatcherServlet
      → HandlerMapping（找 Handler）
      → HandlerAdapter（调 Handler，做参数绑定）
      → Controller / 拦截器链
      → ModelAndView 或 @ResponseBody
      → ViewResolver（逻辑视图名 → JSP）
      → View 渲染 → 响应
```

**代码落点 1：DispatcherServlet 注册**

源码：[`web.xml`](<../课程/11/code/ssm/src/main/webapp/WEB-INF/web.xml#L65-L77>)　**L65–L77**

```xml
    <servlet>
        <servlet-name>springmvc-annotation</servlet-name>
        <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
        <init-param>
            <param-name>contextConfigLocation</param-name>
            <param-value>classpath:springmvc/annotation/springmvc-servlet.xml</param-value>
        </init-param>
        <load-on-startup>1</load-on-startup>
    </servlet>
    <servlet-mapping>
        <servlet-name>springmvc-annotation</servlet-name>
        <url-pattern>/annotation/*</url-pattern>
    </servlet-mapping>
```

**代码落点 2：XML 方式的三要素（HandlerMapping + Controller + ViewResolver）**

源码：[`springmvc-servlet.xml`](<../课程/10/code/springmvc/src/main/resources/springmvc/xml/springmvc-servlet.xml#L18-L29>)　**L18–L29**

```xml
    <bean class="org.springframework.web.servlet.handler.BeanNameUrlHandlerMapping"/>

    <!-- ② 控制器：XML 方式的控制器不写任何注解，
            URL 完全由这里的 name 决定 → /xml/student/list -->
    <bean name="/student/list" class="com.springmvc.xml.StudentXmlController"/>

    <!-- ③ 视图解析器：把 ModelAndView 里的逻辑视图名拼成 JSP 路径
            studentList → prefix + "studentList" + suffix → /WEB-INF/views/studentList.jsp -->
    <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix" value="/WEB-INF/views/"/>
        <property name="suffix" value=".jsp"/>
    </bean>
```

**代码落点 3：注解方式由 `annotation-driven` 自动注册前两个组件**

源码：[`springmvc-servlet.xml`](<../课程/10/code/springmvc/src/main/resources/springmvc/annotation/springmvc-servlet.xml#L14-L21>)　**L14–L21**

```xml
    <!--
      SpringMVC 注解方式配置
      =====================================================
      ① <mvc:annotation-driven>：开启注解驱动
         - 注册 RequestMappingHandlerMapping（处理 @RequestMapping）
         - 注册 RequestMappingHandlerAdapter（参数绑定、@ResponseBody 转 JSON 等）
      ② <context:component-scan>：扫描 @RestController 所在包
    -->
```

**得分点**

- 四大核心按顺序写：`DispatcherServlet → HandlerMapping → HandlerAdapter → ViewResolver`。
- “如何定义”：`DispatcherServlet` 在 `web.xml` 注册；注解方式由 `<mvc:annotation-driven>` 自动注册 `RequestMappingHandlerMapping`/`RequestMappingHandlerAdapter`，XML 方式显式配 `BeanNameUrlHandlerMapping`，`HandlerAdapter` 由 `DispatcherServlet` 默认注册；`ViewResolver` 显式配 `prefix/suffix`。

### 19.1 多选：SpringMVC 注解控制类 + 核心配置文件

**注解控制类**：

- `@Controller`：普通控制器，返回逻辑视图名。
- `@RestController`：`@Controller + @ResponseBody`，返回 JSON/字符串。
- `@RequestMapping` / `@GetMapping` / `@PostMapping`：URL 映射。
- `@RequestParam` / `@PathVariable` / `@RequestBody`：参数绑定。
- `@ControllerAdvice` + `@ExceptionHandler`：全局异常。

**核心配置文件（两个）**：

| 文件 | 关键配置 |
|---|---|
| `web.xml` | `ContextLoaderListener`（父容器）、`DispatcherServlet`（子容器 + `contextConfigLocation`）、`CharacterEncodingFilter`、`<url-pattern>` |
| `springmvc-servlet.xml` | `<mvc:annotation-driven>`、`<context:component-scan>`、`InternalResourceViewResolver`、`<mvc:interceptors>`、`MultipartResolver`、`<mvc:resources>` |

- 注解方式：`web.xml` 注册 `DispatcherServlet` → `springmvc-servlet.xml` 开 `annotation-driven` + 扫包 + 视图解析器。
- XML 方式：`BeanNameUrlHandlerMapping` + `<bean name="/url">` + `InternalResourceViewResolver`。

---

## 20. Controller 两种写法与返回 JSON

**题型**：填空题“返回结果为 json，如何实现？”

**定义**

- 两种 Controller：
  1. **注解方式**：普通类 + `@Controller` / `@RestController` + `@RequestMapping`。
  2. **XML 方式**：类实现 `org.springframework.web.servlet.mvc.Controller`，返回 `ModelAndView`；`<bean name="/url">` 注册，`BeanNameUrlHandlerMapping` 把 bean 名当 URL。
- **返回 JSON 的 3 个条件**：
  1. 方法/类上有 `@ResponseBody`（或直接用 `@RestController` = `@Controller` + `@ResponseBody`）。
  2. `<mvc:annotation-driven>` 注册了 `MappingJackson2HttpMessageConverter`（需要 Jackson 依赖）。
  3. 对象由 Jackson 序列化；通常配合 `Accept: application/json` 或 `produces = "application/json"` 明确内容类型。
- `@RestController` 的方法返回值**直接写响应体**，不走 ViewResolver；返回 `String` 时也不是视图名。
- 中文乱码：`StringHttpMessageConverter` 默认 ISO-8859-1，需在 `annotation-driven` 里注册 UTF-8 的转换器（课件已配）。

**代码落点 1：`@RestController` + `@RequestMapping` + 返回 List/String**

源码：[`StudentController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/StudentController.java#L32-L72>)　**L32–L72**

```java
@RestController
@RequestMapping("/student")
public class StudentController {

    /**
     * GET /student/hello —— 最简单的入门接口
     */
    @GetMapping("/hello")
    public String hello() {
        return "SpringMVC Controller is running";
    }

    /**
     * GET /student/list?major=CS —— @RequestParam 查询参数绑定
     * major 可不传（required=false，默认 null 返回全部）
     */
    @GetMapping("/list")
    public List<String> list(@RequestParam(required = false) String major) {
        List<String> all = new ArrayList<>();
        all.add("zhangsan / CS / 90.0");
        all.add("lisi / Math / 85.5");
        all.add("wangwu / CS / 78.0");
        if (major == null || major.isEmpty()) {
            return all;
        }
        List<String> filtered = new ArrayList<>();
        for (String s : all) {
            if (s.contains(major)) {
                filtered.add(s);
            }
        }
        return filtered;
    }

    /**
     * GET /student/detail/{id} —— @PathVariable 路径变量绑定
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Integer id) {
        return "student id = " + id + "（Service 层重建后返回完整学生信息）";
    }
```

**代码落点 2：JSON 消息转换器（含 UTF-8）**

源码：[`springmvc-servlet.xml`](<../课程/10/code/springmvc/src/main/resources/springmvc/annotation/springmvc-servlet.xml#L22-L40>)　**L22–L40**

```xml
    <!--
      【@ResponseBody/@RestController 中文乱码】
      StringHttpMessageConverter 默认 charset=ISO-8859-1，
      CharacterEncodingFilter 管不到它（转换器自己编码写出字节）→ 中文变 ?
      解决：在 annotation-driven 里注册 UTF-8 的 StringHttpMessageConverter
    -->
    <mvc:annotation-driven>
        <mvc:message-converters>
            <bean class="org.springframework.http.converter.StringHttpMessageConverter">
                <property name="supportedMediaTypes">
                    <list>
                        <value>text/plain;charset=UTF-8</value>
                        <value>text/html;charset=UTF-8</value>
                        <value>application/json;charset=UTF-8</value>
                    </list>
                </property>
            </bean>
        </mvc:message-converters>
    </mvc:annotation-driven>
```

**得分点**

- 填空写：`@ResponseBody`（或 `@RestController`）+ `<mvc:annotation-driven>` + Jackson。
- 追问“为什么返回字符串不是跳页面”：因为 `@ResponseBody` 把返回值交给 `HttpMessageConverter` 写响应体，不经过 `ViewResolver`。

### 🧩 20.1 填空：SpringMVC 返回值/映射注解

| 注解 | 作用 | 备注 |
|---|---|---|
| `@RequestMapping` | 通用 URL 映射，可写 `method = RequestMethod.GET/POST` | 默认常用 |
| `@GetMapping` | 只接受 GET | `@RequestMapping(method=GET)` 的简写 |
| `@PostMapping` | 只接受 POST | 表单/JSON 提交 |
| `@PutMapping` / `@DeleteMapping` / `@PatchMapping` | 对应 REST 方法 | 了解 |
| `@ResponseBody` | 返回值写入响应体（JSON/字符串），不走视图 | 标方法/类 |
| `@RestController` | `@Controller + @ResponseBody` | 标类，所有方法都返回响应体 |

- 只要方法返回值要当 JSON/字符串直接返回，就必须有 `@ResponseBody`（或类上有 `@RestController`）。
- 要跳 JSP，就不能加 `@ResponseBody`，返回逻辑视图名交给 `ViewResolver`。

### 🧩 20.2 填空：返回 `Map` 能转 JSON 吗？

**能。** 条件：

1. 方法/类上有 `@ResponseBody` 或 `@RestController`（否则 `Map` 会被当成 Model，不会序列化）。
2. `<mvc:annotation-driven>` 注册了 Jackson 的 `MappingJackson2HttpMessageConverter`，且项目有 Jackson 依赖。
3. 返回类型不是 `String`；`String` 会走 `StringHttpMessageConverter`，返回原字符串。

- `Map<String,Object>` 的 key 会变成 JSON 的字段名；`List<Map<...>>` 变成 JSON 数组。
- 这和 DAO 层 `resultType="map"` 不是一回事：后者是 MyBatis 把查询结果装进 Map，前者是 SpringMVC 把 Map 序列化成 JSON。

---

## 21. 参数绑定与路径传参（4 种核心 + 10 种全表）

**题型**：多选题“mvc 参数绑定与数据传递：4 种方式”；填空题“路径传参”

**4 种核心（考试口径）**

| 方式 | 典型 URL/请求 | 代码 |
|---|---|---|
| `@RequestParam` | `?name=x&age=18` | `query(@RequestParam String name, ...)` |
| `@PathVariable` | `/path/1/zhangsan` | `path(@PathVariable Integer id, ...)` |
| 实体自动绑定 | POST 表单，字段名 = 属性名 | `form(Student student)` |
| `@RequestBody` | POST JSON | `json(@RequestBody Student student)` |

**课件完整 10 种**：`@RequestParam`、`@PathVariable`、数组、List、实体绑定、`@RequestBody`、`@RequestHeader`、`@CookieValue`、原生 `HttpServletRequest/HttpSession`、`@RequestParam Map`。

**绑定总规则**：参数名 == 属性名 → 自动注入；String → Integer/Double/Date 自动转换；日期要 `@DateTimeFormat`。

**代码落点 1：`@RequestParam` 与 `@PathVariable`（路径传参）**

源码：[`ParameterController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/ParameterController.java#L51-L65>)　**L51–L65**

```java
    @GetMapping("/query")
    public String query(@RequestParam String name,
                        @RequestParam(defaultValue = "18") Integer age,
                        @RequestParam(required = false) String major) {
        return "1) @RequestParam -> name=" + name + ", age=" + age + ", major=" + major;
    }

    /**
     * 2. @PathVariable —— 路径变量（REST 风格 URL）
     * {} 占位符名字必须和方法参数名一致
     */
    @GetMapping("/path/{id}/{name}")
    public String path(@PathVariable Integer id, @PathVariable String name) {
        return "2) @PathVariable -> id=" + id + ", name=" + name;
    }
```

**代码落点 2：实体绑定与 `@RequestBody`（JSON）**

源码：[`ParameterController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/ParameterController.java#L83-L100>)　**L83–L100**

```java
    /**
     * 5. 实体自动绑定 —— 不写任何注解
     * POST 表单（application/x-www-form-urlencoded）字段名与属性同名 → setter 注入
     */
    @PostMapping("/form")
    public String form(Student student) {
        return "5) 实体绑定 -> " + student;
    }

    /**
     * 6. @RequestBody —— 请求体 JSON → 实体
     * 需要 Jackson 依赖（mvc:annotation-driven 自动注册 MappingJackson2HttpMessageConverter）
     * Content-Type 必须是 application/json
     */
    @PostMapping("/json")
    public String json(@RequestBody Student student) {
        return "6) @RequestBody -> " + student;
    }
```

**代码落点 3：原生 API 与 Map 接收**

源码：[`ParameterController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/ParameterController.java#L116-L131>)　**L116–L131**

```java
    @GetMapping("/servlet")
    public String servlet(HttpServletRequest request, HttpSession session) {
        String name = request.getParameter("name");
        session.setAttribute("lastUser", name);
        return "9) 原生 API -> name=" + name
                + ", session.lastUser=" + session.getAttribute("lastUser");
    }

    /**
     * 10. Map 接收 —— 一次性拿到所有请求参数（适合参数不确定的场景）
     * 注意：Map 前必须加 @RequestParam，否则会被当作 Model（数据模型）
     */
    @PostMapping("/map")
    public String map(@RequestParam Map<String, String> params) {
        return "10) Map 参数 -> " + params;
    }
```

**易错点**

- `@PathVariable` 的 `{}` 名字必须与方法参数名一致；不一致要 `@PathVariable("id")`。
- `@RequestParam` 默认必传，缺了报 400；可空要 `required = false` 或 `defaultValue`。
- `Map` 参数前**必须**加 `@RequestParam`，否则被当成 Model。
- `@RequestBody` 只适用于 `application/json`，表单用实体绑定。

### 21.1 新录音口径：路径 / 单值 / 对象 / 嵌套对象

老师把 10 种收窄成 4 种，多选按这四类写：

| 口径 | 对应写法 | 例子 |
|---|---|---|
| **路径** | `@PathVariable` | `/student/detail/1` |
| **单值** | `@RequestParam` / `@RequestHeader` / `@CookieValue` | `?name=x&age=18` |
| **对象** | 实体自动绑定（不写注解） | POST 表单字段名 = 属性名 |
| **嵌套对象** | 实体里再含对象/集合，用 `属性名.字段` 传 | `student.address.city=北京` |

- 嵌套对象要求嵌套属性有 getter/setter，且表单字段名写成 `address.city`；不是 `@RequestBody` 的 JSON 嵌套。
- 多选若给 10 种，按完整表选；若问“常用 4 种”，按上表。

### 🧩 21.2 填空：路径传参的声明与获取

**声明 URL**（`{}` 占位）：

```java
@GetMapping("/path/{id}/{name}")
public String path(@PathVariable Integer id, @PathVariable String name) {
    return "id=" + id + ", name=" + name;
}
```

**获取**：

- `{}` 名字与参数名一致时，`@PathVariable` 可不写 value。
- 不一致时必须写 `@PathVariable("id") Integer userId`。
- 路径变量默认必传；类型自动转换（String → Integer），转换失败报 400。
- 课程代码：[`ParameterController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/ParameterController.java#L58-L65>) L58–L65。

---

## 22. 数据传递与 ModelAndView 前后缀

**题型**：填空题“modelandview：前后缀”

**定义**

- **ModelAndView**：`new ModelAndView("逻辑视图名")` + `addObject(key, value)`；返回值同时带“视图 + 数据”。
- **ViewResolver 前后缀**：`InternalResourceViewResolver` 的 `prefix` + 逻辑视图名 + `suffix` = 物理路径。
  - 例：`prefix=/WEB-INF/views/`、`suffix=.jsp`，视图名 `page/show` → `/WEB-INF/views/page/show.jsp`。
- **7 种携带数据**：`ModelAndView`、`Model`、`ModelMap`、`Map`、`@ModelAttribute`（方法级公共参数）、`HttpSession`、`RedirectAttributes`（`addAttribute` 拼 URL / `addFlashAttribute` 跨重定向）。
- **跳转 3 种**：返回逻辑视图名（转发，1 次请求）、`forward:/path`（转发）、`redirect:/path`（重定向，2 次请求，request 数据丢失）。

**代码落点 1：ModelAndView 与 Model**

源码：[`PageController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/PageController.java#L56-L77>)　**L56–L77**

```java
    @GetMapping("/modelAndView")
    public ModelAndView modelAndView() {
        ModelAndView mv = new ModelAndView("page/show");
        mv.addObject("message", "方式① ModelAndView");
        mv.addObject("name", "zhangsan");
        mv.addObject("age", 20);
        return mv;
    }

    /**
     * ② Model —— 方法参数方式（最常用），返回逻辑视图名
     * via/nm 可选参数：用于演示 forward/redirect 后 URL 参数的存活情况
     */
    @GetMapping("/model")
    public String model(Model model,
                        @RequestParam(required = false) String nm,
                        @RequestParam(required = false) String via) {
        model.addAttribute("message", "方式② Model（跳转来源: " + via + "）");
        model.addAttribute("name", nm);
        model.addAttribute("age", 22);
        return "page/show";
    }
```

**代码落点 2：Flash 属性跨重定向**

源码：[`PageController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/PageController.java#L144-L151>)　**L144–L151**

```java
    @GetMapping("/flash")
    public String flash(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("message", "方式⑦ Flash 属性：跨重定向存活");
        redirectAttributes.addFlashAttribute("student",
                new Student(1, "flashStu", 20, "CS", 95.0));
        redirectAttributes.addAttribute("nm", "urlParam");
        return "redirect:/annotation/page/show";
    }
```

**代码落点 3：前后缀配置**

源码：[`springmvc-servlet.xml`](<../课程/10/code/springmvc/src/main/resources/springmvc/annotation/springmvc-servlet.xml#L95-L100>)　**L95–L100**

```xml
    <!-- 视图解析器：@Controller 返回的逻辑视图名 → JSP 路径
         page/show → /WEB-INF/views/page/show.jsp（与 XML 方式配置原理相同） -->
    <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
        <property name="prefix" value="/WEB-INF/views/"/>
        <property name="suffix" value=".jsp"/>
    </bean>
```

**得分点**

- 填空：`InternalResourceViewResolver`，`prefix` + 视图名 + `suffix`；例子写 `page/show → /WEB-INF/views/page/show.jsp`。
- 重定向带数据：URL 参数（`addAttribute`）或 Flash 属性（`addFlashAttribute`，存 session，到达后取出即删）。

### 🧩 22.1 填空：前缀/后缀一般声明什么

- **prefix**：视图文件所在的**目录**，通常以 `/` 结尾，如 `/WEB-INF/views/`。
- **suffix**：视图文件的**扩展名**，如 `.jsp`、`.html`。
- 组合规则：`prefix + 逻辑视图名 + suffix`；逻辑视图名不带扩展名、不带目录前缀。
- 例：`page/show` + `prefix=/WEB-INF/views/` + `suffix=.jsp` → `/WEB-INF/views/page/show.jsp`。
- 为什么放 `/WEB-INF/`：浏览器不能直接访问，必须经过 Controller 转发，保证权限/数据装配。

---

## 23. 拦截器：三个方法、工作顺序、与过滤器的区别

**题型**：选择题“拦截器：方法名称”；多选题“工作顺序，与过滤器的区别”

**定义**

- 实现 `HandlerInterceptor`（Spring 5 起三方法都有默认实现，按需覆盖）：
  1. `preHandle(request, response, handler)`：Handler 执行**前**；返回 `true` 放行，`false` 中断（后续拦截器与 Handler 都不执行）。
  2. `postHandle(request, response, handler, modelAndView)`：Handler 执行**后**、视图渲染**前**；可修改 `ModelAndView`。
  3. `afterCompletion(request, response, handler, ex)`：渲染**完成后**；无论是否异常都执行（类似 finally），适合清理/记日志。

**三个方法的参数（填空就写这一行）**：

| 方法 | 参数 | 返回值 |
|---|---|---|
| `preHandle` | `HttpServletRequest request, HttpServletResponse response, Object handler` | `boolean`（true 放行 / false 中断） |
| `postHandle` | `request, response, Object handler, ModelAndView modelAndView` | `void` |
| `afterCompletion` | `request, response, Object handler, Exception ex` | `void` |

- `handler` 是实际处理请求的 Controller 方法（`HandlerMethod`），可从中取方法名/注解。
- `ex` 为 `null` 表示没有异常；有异常时可用于记录。

- **多拦截器顺序（洋葱模型）**：`pre1 → pre2 → Handler → post2 → post1 → 渲染 → after2 → after1`。
- **注册**：`<mvc:interceptors>` + `<mvc:mapping path>` + `<mvc:exclude-mapping path>`；按声明顺序执行。
- **拦截器 vs 过滤器**：

| | 拦截器 | 过滤器 |
|---|---|---|
| 规范 | SpringMVC 机制 | Servlet 规范 |
| 位置 | `DispatcherServlet` **之后** | 最外层，`DispatcherServlet` **之前** |
| 能拿到 | Handler 信息、Spring Bean | 只有 `ServletRequest/Response` |
| 范围 | 只拦 Controller 请求 | 所有请求（含静态资源） |

**代码落点 1：三个方法的完整实现**

源码：[`TimeInterceptor.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/interceptor/TimeInterceptor.java#L34-L64>)　**L34–L64**

```java
public class TimeInterceptor implements HandlerInterceptor {

    private static final String START_TIME = "TimeInterceptor.startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        long start = System.currentTimeMillis();
        request.setAttribute(START_TIME, start);
        System.out.println("[TimeInterceptor] 1.preHandle  → Handler 执行前: "
                + request.getRequestURI());
        // 返回 false 的效果见 LoginInterceptor；这里返回 true 放行
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        System.out.println("[TimeInterceptor] 2.postHandle → Handler 后、渲染前，"
                + "逻辑视图名=" + (modelAndView != null ? modelAndView.getViewName() : "无(REST)"));
        // 此处可以修改/补充模型数据，页面渲染前最后一次机会
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        long cost = System.currentTimeMillis() - (Long) request.getAttribute(START_TIME);
        System.out.println("[TimeInterceptor] 3.afterCompletion → 渲染完成，本次请求耗时 "
                + cost + " ms" + (ex != null ? "，发生异常: " + ex.getMessage() : "，无异常"));
        // ex 非空时可记录日志；本方法无论如何都会执行（类似 finally）
    }
```

**代码落点 2：`preHandle` 返回 false 中断**

源码：[`LoginInterceptor.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/interceptor/LoginInterceptor.java#L24-L42>)　**L24–L42**

```java
public class LoginInterceptor extends HandlerInterceptorAdapter {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object loginUser = session.getAttribute("loginUser");

        if (loginUser != null) {
            System.out.println("[LoginInterceptor] 已登录(user=" + loginUser + ")，放行");
            return true;
        }

        System.out.println("[LoginInterceptor] 未登录，拦截请求: "
                + request.getRequestURI() + " → 重定向到登录演示页");
        // contextPath = 部署上下文（如 /spring_springmvc_mybatis）
        response.sendRedirect(request.getContextPath() + "/annotation/page/session");
        return false; // 中断：Handler 不会执行
    }
```

**代码落点 3：注册（mapping / exclude-mapping / 顺序）**

源码：[`springmvc-servlet.xml`](<../课程/10/code/springmvc/src/main/resources/springmvc/annotation/springmvc-servlet.xml#L63-L78>)　**L63–L78**

```xml
    <mvc:interceptors>

        <!-- 拦截器①：耗时统计 —— 拦截 /page/** 下所有页面跳转（放行演示） -->
        <mvc:interceptor>
            <mvc:mapping path="/page/**"/>
            <bean class="com.springmvc.interceptor.TimeInterceptor"/>
        </mvc:interceptor>

        <!-- 拦截器②：登录检查 —— 只拦 /student/**，
             preHandle 返回 false 中断请求（未登录重定向到 /annotation/page/session） -->
        <mvc:interceptor>
            <mvc:mapping path="/student/**"/>
            <bean class="com.springmvc.interceptor.LoginInterceptor"/>
        </mvc:interceptor>

    </mvc:interceptors>
```

**代码落点 4：过滤器的对照写法（`CharacterEncodingFilter`）**

源码：[`web.xml`](<../课程/11/code/ssm/src/main/webapp/WEB-INF/web.xml#L35-L54>)　**L35–L54**

```xml
    <filter>
        <filter-name>encodingFilter</filter-name>
        <filter-class>org.springframework.web.filter.CharacterEncodingFilter</filter-class>
        <init-param>
            <param-name>encoding</param-name>
            <param-value>UTF-8</param-value>
        </init-param>
        <init-param>
            <param-name>forceEncoding</param-name>
            <param-value>true</param-value>
        </init-param>
    </filter>
    <filter-mapping>
        <filter-name>encodingFilter</filter-name>
        <url-pattern>/annotation/*</url-pattern>
    </filter-mapping>
    <filter-mapping>
        <filter-name>encodingFilter</filter-name>
        <url-pattern>/ssm/*</url-pattern>
    </filter-mapping>
```

**易错点**

- `postHandle` 在异常时**不执行**；`afterCompletion` 在请求进入 Handler 后一定执行（`preHandle=false` 的分支见下一条）。
- `preHandle` 返回 `false` 后，**返回过 `true` 的那几层**的 `afterCompletion` 会执行；返回 `false` 的这个拦截器自己的 `afterCompletion` **不会**执行。
- 拦截器拿不到静态资源请求（取决于 mapping）；过滤器能。

### 🧩 23.1 填空：同一 URL 被两个拦截器拦截的顺序

按注册顺序 A、B（`<mvc:interceptors>` 里先声明的先执行）：

```text
preHandle A → preHandle B → Handler → postHandle B → postHandle A
→ 视图渲染 → afterCompletion B → afterCompletion A
```

- **pre 正序、post/after 逆序**（洋葱模型）。
- 若 B 的 `preHandle` 返回 `false`：Handler 不执行，`postHandle` 都不执行；A 的 `afterCompletion` 执行（A 返回过 `true`），B 的 `afterCompletion` 不执行（B 没放行）。
- 若 A 的 `preHandle` 返回 `false`：B 根本不执行，A 的 `afterCompletion` 也不执行（A 自己没放行）。
- 结论口诀：**谁放行，谁收尾；后放行，先收尾。**

---

## 🧩 24. 全局异常处理

**题型**：填空题“全局异常（异常类）”

**定义**

- `@ControllerAdvice`：全局增强，对所有 Controller 生效；**必须被组件扫描到**。
- `@ExceptionHandler(XxxException.class)`：按异常类型精确匹配；**越具体越优先**（`ArithmeticException` 先于 `Exception`）。
- 可以返回 `ModelAndView`（错误页）或 `@ResponseBody` 的 JSON；Controller 内也能写 `@ExceptionHandler`，但只对本类生效。
- 好处：业务代码只管抛，不用每个方法 `try-catch`；统一友好提示，不再 500 白页。

**代码落点 1：全局异常处理器**

源码：[`GlobalExceptionHandler.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/exception/GlobalExceptionHandler.java#L26-L63>)　**L26–L63**

```java
@Controller
@ControllerAdvice
public class GlobalExceptionHandler {

    /** 算术异常演示：/extra/arith/10/0（见 AdvanceController 统一演示类） */
    @ExceptionHandler(ArithmeticException.class)
    public ModelAndView arithmeticException(ArithmeticException ex) {
        return errorPage("算术异常", ex);
    }

    /** 空指针异常演示：/extra/null */
    @ExceptionHandler(NullPointerException.class)
    public ModelAndView nullPointerException(NullPointerException ex) {
        return errorPage("空指针异常", ex);
    }

    /** 上传文件超限（见 multipartResolver.maxUploadSize=10MB）→ 友好提示而不是报错页 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView maxUploadException(MaxUploadSizeExceededException ex) {
        ModelAndView mv = new ModelAndView("error/error");
        mv.addObject("exClass", "上传文件过大");
        mv.addObject("exMessage", "单个文件不能超过 10MB（multipartResolver.maxUploadSize）");
        return mv;
    }

    /** 兜底：其余所有异常 */
    @ExceptionHandler(Exception.class)
    public ModelAndView allException(Exception ex) {
        return errorPage("其他异常", ex);
    }

    /** 统一的错误页视图 */
    private ModelAndView errorPage(String title, Exception ex) {
        ModelAndView mv = new ModelAndView("error/error");
        mv.addObject("exClass", title);
        mv.addObject("exMessage", ex.getMessage());
        return mv;
    }
```

**代码落点 2：被捕获的异常从哪来（除零 / 空指针）**

源码：[`AdvanceController.java`](<../课程/10/code/springmvc/src/main/java/com/springmvc/controller/AdvanceController.java#L56-L66>)　**L56–L66**

```java
    @GetMapping("/arith/{a}/{b}")
    public String arith(@PathVariable Integer a, @PathVariable Integer b) {
        return "二) " + a + " / " + b + " = " + (a / b);
    }

    /** 空指针异常 → 被 @ExceptionHandler(NullPointerException.class) 精确捕获 */
    @GetMapping("/null")
    public String nullPointer() {
        String s = null;
        return "二) " + s.length();
    }
```

**得分点**

- 两个注解：`@ControllerAdvice` + `@ExceptionHandler`。
- 异常类举例：`ArithmeticException`、`NullPointerException`、`MaxUploadSizeExceededException`、`Exception`（兜底）。
- 匹配规则：**具体优先**，兜底最后。

---

> 上一篇：[MyBatis-Plus](04-MyBatis-Plus.md) · 下一篇：[SSM 整合与简答改错](06-SSM整合与简答改错.md) · [返回索引](README.md)
