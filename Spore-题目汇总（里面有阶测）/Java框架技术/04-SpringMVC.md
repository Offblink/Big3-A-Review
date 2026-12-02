# SpringMVC（19 题）

> 篇目 4/6 · 上一篇：[声明式事务](03-事务.md) · 下一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · [返回索引](README.md)
> 范围：四大组件与流程、`@RequestMapping` 家族、参数绑定与路径变量、JSON/上传、重定向转发、拦截器、视图解析器、全局异常。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 60. 第3题 GET请求能否用Reques

![题目](../images/20261117-113400118.jpg)

**解答**：错

**解析**：GET请求通常没有请求体，虽然SpringMVC支持但不符合规范且常导致参数接收失败，说法错误。

## 61. 第4题 @PathVariable

![题目](../images/20261117-113422195.jpg)

**解答**：正确

**解析**：@PathVariable 是 Spring 框架中用于获取 URL 路径中占位符参数的注解。

## 68. 第13题 重定向与转发的返回写法 ⭐

![题目](../images/20261117-113628639.jpg)

**解答**：C（"redirect:/list" 与 "forward:/list"）

**解析**：SpringMVC中重定向和转发对应的标准视图前缀写法。

## 71. 第16题 视图解析器的作用

![题目](../images/20261117-113711229.jpg)

**解答**：C（把逻辑视图名解析为具体视图对象）

**解析**：ViewResolver负责将控制器返回的逻辑视图名映射为具体的物理视图对象。

## 73. 第18题 获取URL查询参数的注解

![题目](../images/20261117-113742297.jpg)

**解答**：D（@RequestParam）

**解析**：@RequestParam用于获取请求URL中的查询参数，如?name=tom。

## 74. 第19题 SpringMVC接收上传文 ⭐

![题目](../images/20261117-113758998.jpg)

**解答**：A（MultipartFile）

**解析**：SpringMVC中文件上传通常使用MultipartFile接口来接收上传的文件。

## 75. 第20题 SpringMVC接收JSO

![题目](../images/20261117-113817962.jpg)

**解答**：A

**解析**：POST请求提交JSON数据，后端应使用@RequestBody注解将请求体绑定到Controller方法参数。

## 79. 第25题 拦截器afterComple

![题目](../images/20261117-113929731.jpg)

**解答**：对

**解析**：afterCompletion方法在请求处理完成后执行，无论是否发生异常。

## 82. 第28题 RequestMapping

![题目](../images/20261117-114002379.jpg)

**解答**：B（将请求URL映射到处理方法或类）

**解析**：@RequestMapping用于建立请求URL与处理器之间的映射关系。

## 85. 第32题 SpringMVC处理请求组

![题目](../images/20261117-114102448.jpg)

**解答**：D

**解析**：SpringMVC核心执行流程依次经过前端控制器、映射器、适配器、处理器和视图解析器。

## 87. 第34题 SpringMVC默认集成J ⭐

![题目](../images/20261117-114146962.jpg)

**解答**：对

**解析**：SpringMVC默认已内置Jackson集成，只要类路径存在Jackson依赖即可自动将对象转换为JSON返回。

## 90. 第38题 RestController

![题目](../images/20261117-114238938.jpg)

**解答**：对

**解析**：该注解是@ResponseBody和@Controller的结合，默认将返回对象转为JSON写入响应体。

## 94. 第41题 视图解析器能否整合Thyme

![题目](../images/20261117-114321851.jpg)

**解答**：×

**解析**：Spring MVC的视图解析器可配置支持JSP、Thymeleaf等多种模板引擎，说法错误。

## 97. 第45题 DispatcherServ

![题目](../images/20261117-114403055.jpg)

**解答**：正确（√）

**解析**：DispatcherServlet需在web.xml或配置类中注册，这是SpringMVC正常启动的必要条件。

## 98. 第46题 @Controller方法返 ⭐

![题目](../images/20261117-114416712.jpg)

**解答**：A（视图名称）

**解析**：在@Controller类中，方法返回字符串默认被当作视图名称，交给视图解析器处理。

## 101. 第51题 SpringMVC拦截器pr

![题目](../images/20261117-114517823.jpg)

**解答**：D（请求被终止，不再执行控制器）

**解析**：preHandle返回false时请求被中断，不会执行控制器方法，但已执行的拦截器afterCompletion仍会调用（选项A表述不完整）

## 103. 第52题 获取URL路径变量的写法

![题目](../images/20261117-114548299.jpg)

**解答**：A（@RequestMapping("/emp/{id}") 配合 @PathVariable Integer id）

**解析**：@PathVariable配合@RequestMapping中的{id}占位符可获取路径上的值。

## 108. 第57题 全局异常处理的注解组合

![题目](../images/20261117-114640919.jpg)

**解答**：A（@ControllerAdvice + @ExceptionHandler）

**解析**：@ControllerAdvice 配合 @ExceptionHandler 可实现全局异常处理。

## 110. 第58题 注解能否同方法使用 ⭐

![题目](../images/20261117-114702297.jpg)

**解答**：正确

**解析**：@RequestBody 用于接收请求体，@ResponseBody 用于返回数据体，两者作用不同，可同时用于同一方法。

---

> 上一篇：[声明式事务](03-事务.md) · 下一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · [返回索引](README.md)
