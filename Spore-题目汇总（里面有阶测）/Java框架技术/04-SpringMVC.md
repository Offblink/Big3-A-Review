# SpringMVC（19 题）

> 篇目 4/6 · 上一篇：[声明式事务](03-事务.md) · 下一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · [返回索引](README.md)
> 范围：四大组件与流程、`@RequestMapping` 家族、参数绑定与路径变量、JSON/上传、重定向转发、拦截器、视图解析器、全局异常。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 60. 第3题 GET请求能否用Reques

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113400118.jpg)

**解答**：错

**解析**：GET请求通常没有请求体，虽然SpringMVC支持但不符合规范且常导致参数接收失败，说法错误。

## 61. 第4题 @PathVariable

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113422195.jpg)

**解答**：正确

**解析**：@PathVariable 是 Spring 框架中用于获取 URL 路径中占位符参数的注解。

## 68. 第13题 重定向与转发的返回写法 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113628639.jpg)

**解答**：C（"redirect:/list" 与 "forward:/list"）

**解析**：SpringMVC中重定向和转发对应的标准视图前缀写法。

- A ❌ `"send:/list"` 这个前缀 SpringMVC 不识别，不会产生任何跳转。
- B ❌ `"to:/list"` 与 `"go:/list"` 同样不是框架内置的视图前缀。
- C ✅ `"redirect:/list"` 与 `"forward:/list"` 正是重定向与转发对应的标准前缀写法。
- D ❌ SpringMVC 没有 `@Redirect` 与 `@Forward` 这两个注解，跳转只能靠返回字符串前缀实现。

## 71. 第16题 视图解析器的作用

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113711229.jpg)

**解答**：C（把逻辑视图名解析为具体视图对象）

**解析**：ViewResolver负责将控制器返回的逻辑视图名映射为具体的物理视图对象。

- A ❌ 解析切点表达式是 AOP 里 `@Pointcut` 的职责，与 ViewResolver 无关。
- B ❌ 解析请求参数由参数解析器（如 `@RequestParam`）完成，ViewResolver 不碰请求参数。
- C ✅ ViewResolver 把 `"list"` 这类逻辑视图名解析为 JSP/Thymeleaf 模板对应的具体 View 对象。
- D ❌ 解析 JSON 请求体是 `@RequestBody` 配合 HttpMessageConverter 做的事。

## 73. 第18题 获取URL查询参数的注解

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113742297.jpg)

**解答**：D（@RequestParam）

**解析**：@RequestParam用于获取请求URL中的查询参数，如?name=tom。

- A ❌ `@RequestHeader` 取的是请求头字段，拿不到 `?name=tom` 这类查询串。
- B ❌ `@CookieValue` 取的是 Cookie 里的值，与 URL 查询参数无关。
- C ❌ `@PathVariable` 取的是路径占位符 `{id}` 的值，不是 `?name=tom` 的查询参数。
- D ✅ `@RequestParam` 正是绑定 URL 查询参数 `name=tom` 的注解。

## 74. 第19题 SpringMVC接收上传文 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113758998.jpg)

**解答**：A（MultipartFile）

**解析**：SpringMVC中文件上传通常使用MultipartFile接口来接收上传的文件。

- A ✅ `MultipartFile` 是 SpringMVC 接收上传文件的标准参数类型，可直接拿到文件名与字节流。
- B ❌ SpringMVC 并不存在 `UploadFile` 这个类型，它是干扰项。
- C ❌ 直接声明 `java.io.File` 无法绑定 multipart 数据段，必须先经 `MultipartFile` 再转存。
- D ❌ `InputStream` 只是读取文件内容的可选方式，「必须」的说法不成立。

## 75. 第20题 SpringMVC接收JSO

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113817962.jpg)

**解答**：A

**解析**：POST请求提交JSON数据，后端应使用@RequestBody注解将请求体绑定到Controller方法参数。

- A ✅ `POST` 携带 JSON 请求体，`@RequestBody` 借助 HttpMessageConverter 把它反序列化为对象。
- B ❌ `@ResponseBody` 是把返回值写进响应体，方向相反；GET 本身也不带请求体。
- C ❌ `@PathVariable` 只能取 URL 路径上的占位符值，读不到 JSON 请求体。
- D ❌ 同为 `@PathVariable`，POST 下的 JSON 请求体依然绑定不进来。

## 79. 第25题 拦截器afterComple

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-113929731.jpg)

**解答**：对

**解析**：afterCompletion方法在请求处理完成后执行，无论是否发生异常。

## 82. 第28题 RequestMapping

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114002379.jpg)

**解答**：B（将请求URL映射到处理方法或类）

**解析**：@RequestMapping用于建立请求URL与处理器之间的映射关系。

- A ❌ 声明事务用的是 `@Transactional`，与 URL 映射无关。
- B ✅ `@RequestMapping` 把请求 URL 映射到处理方法（写在方法上）或整个类（写在类上）。
- C ❌ 返回 JSON 靠 `@ResponseBody`/`@RestController`，`@RequestMapping` 不负责序列化。
- D ❌ 注入请求参数靠 `@RequestParam`、`@ModelAttribute` 等，`@RequestMapping` 不做绑定。

## 85. 第32题 SpringMVC处理请求组

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114102448.jpg)

**解答**：D

**解析**：SpringMVC核心执行流程依次经过前端控制器、映射器、适配器、处理器和视图解析器。

- A ❌ 顺序颠倒：`DispatcherServlet` 是最先接触请求的入口，不可能排在 Controller 之后。
- B ❌ `HandlerMapping` 是被 `DispatcherServlet` 调用的，不能排在它前面。
- C ❌ 整体倒序，`ViewResolver` 在流程末端（渲染视图），却排到了最前。
- D ✅ `DispatcherServlet → HandlerMapping → HandlerAdapter → Controller → ViewResolver` 与真实执行顺序一致。

## 87. 第34题 SpringMVC默认集成J ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114146962.jpg)

**解答**：对

**解析**：SpringMVC默认已内置Jackson集成，只要类路径存在Jackson依赖即可自动将对象转换为JSON返回。

## 90. 第38题 RestController

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114238938.jpg)

**解答**：对

**解析**：该注解是@ResponseBody和@Controller的结合，默认将返回对象转为JSON写入响应体。

## 94. 第41题 视图解析器能否整合Thyme

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114321851.jpg)

**解答**：×

**解析**：Spring MVC的视图解析器可配置支持JSP、Thymeleaf等多种模板引擎，说法错误。

## 97. 第45题 DispatcherServ

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114403055.jpg)

**解答**：正确（√）

**解析**：DispatcherServlet需在web.xml或配置类中注册，这是SpringMVC正常启动的必要条件。

## 98. 第46题 @Controller方法返 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114416712.jpg)

**解答**：A（视图名称）

**解析**：在@Controller类中，方法返回字符串默认被当作视图名称，交给视图解析器处理。

- A ✅ `@Controller` 下返回 `"list"` 这类字符串，默认就是这个逻辑视图名，交由 ViewResolver 解析。
- B ❌ 返回纯文本响应体要加 `@ResponseBody` 或改用 `@RestController`。
- C ❌ 返回 JSON 需要 `@ResponseBody` 配合 Jackson，`@Controller` 默认不转 JSON。
- D ❌ 只有带 `"redirect:"` 前缀时才是重定向地址，普通字符串不是。

## 101. 第51题 SpringMVC拦截器pr

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114517823.jpg)

**解答**：D（请求被终止，不再执行控制器）

**解析**：preHandle返回false时请求被中断，不会执行控制器方法，但已执行的拦截器afterCompletion仍会调用（选项A表述不完整）

- A ❌ 「进入 afterCompletion」表述不完整：该拦截器自身未通过 preHandle，其 afterCompletion 不会执行，请求也不是正常进入后续流程。
- B ❌ 返回 false 不会抛出 404 异常，只是不再往下派发，响应由开发者自行输出。
- C ❌ 与事实相反，preHandle 返回 false 后控制器方法压根不会被调用。
- D ✅ 请求被终止，不再执行控制器，这正是 preHandle 返回 false 的直接效果。

## 103. 第52题 获取URL路径变量的写法

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114548299.jpg)

**解答**：A（@RequestMapping("/emp/{id}") 配合 @PathVariable Integer id）

**解析**：@PathVariable配合@RequestMapping中的{id}占位符可获取路径上的值。

- A ✅ `@RequestMapping("/emp/{id}")` 声明占位符，`@PathVariable Integer id` 取出其中的 5。
- B ❌ `@PathParam` 是 JAX-RS（Jersey）的注解，SpringMVC 不会据此绑定路径值。
- C ❌ `@RequestParam("id")` 找的是 `?id=5` 查询参数，`/emp/5` 里没有这个参数。
- D ❌ `@RequestBody` 绑定请求体，而 `/emp/5` 的 5 在 URL 路径上，不在请求体里。

## 108. 第57题 全局异常处理的注解组合

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114640919.jpg)

**解答**：A（@ControllerAdvice + @ExceptionHandler）

**解析**：@ControllerAdvice 配合 @ExceptionHandler 可实现全局异常处理。

- A ✅ `@ControllerAdvice` 把处理范围提升到全局，`@ExceptionHandler` 指定要捕获的异常类型。
- B ❌ SpringMVC 没有 `@Error` 注解，`@RestController` 只是 `@Controller`+`@ResponseBody`，不含异常处理语义。
- C ❌ 没有 `@Catch` 这个注解，`@Controller` 单独也无法跨类捕获异常。
- D ❌ `@Advice`、`@Throw` 都不存在，正确写法是 `@ControllerAdvice` + `@ExceptionHandler`。

## 110. 第58题 注解能否同方法使用 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261117-114702297.jpg)

**解答**：正确

**解析**：@RequestBody 用于接收请求体，@ResponseBody 用于返回数据体，两者作用不同，可同时用于同一方法。

---

> 上一篇：[声明式事务](03-事务.md) · 下一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · [返回索引](README.md)
