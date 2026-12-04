# Java 框架技术（一）期末考点 · 索引

> 由 `Java考点-知识点整理.md` 按知识点拆分（2026-12-02）。**正文未改写**：只做了分文件、标题层级归一、相对路径修正（`课程/` → `../课程/`）。原文件已删除，历史版本仍在 git 里。
> 拆分粒度：8 个正文文件，MyBatis 与 SpringMVC 各自保持一个文件，AOP 与事务合并；不按小节拆。

## 文件索引

| 文件 | 范围 | 主题 | 行数 |
|---|---|---|---|
| [00-考试说明与材料缺口.md](00-考试说明与材料缺口.md) | §0 / 0.1 / 0.2 | 老师原话索引、材料缺口、题型分值、命题清单、转写纠错、代码补漏 | 149 |
| [01-Spring-IoC与Bean.md](01-Spring-IoC与Bean.md) | §1–4 | IoC 与 DI、Bean 构造与属性注入、自动装配 3 种 + 注解全集、Bean 生命周期 | 410 |
| [02-Spring-AOP与事务.md](02-Spring-AOP与事务.md) | §5–8 | AOP 概念与四类通知、切点表达式与代理、声明式事务、转账事务案例 | 532 |
| [03-MyBatis.md](03-MyBatis.md) | §9–14 | 核心对象与全局配置、Mapper 两种开发与 `#{}`/`${}`、resultType/resultMap、动态 SQL、关联映射、缓存 | 967 |
| [04-MyBatis-Plus.md](04-MyBatis-Plus.md) | §15–18 | MP 核心组件与实体注解、逻辑删除、乐观/悲观锁、分页与自动填充 | 391 |
| [05-SpringMVC.md](05-SpringMVC.md) | §19–24 | MVC 四大核心与执行流程、Controller/JSON、参数绑定、ModelAndView、拦截器、全局异常 | 699 |
| [06-SSM整合与调错.md](06-SSM整合与调错.md) | §25–26 | SSM 三层整合（父子容器 + 四件套）、简答调 bug 方法与高频错误 | 192 |
| [07-考试专项-AI规范与改错.md](07-考试专项-AI规范与改错.md) | §27–28 | AI 编程规范、resultMap 一对多 / SQL 注入 / 事务三套改错模板 | 141 |

## 拓展目录

> 非拆分产物，按需补写，不受「8 个正文文件」那套粒度约束。

| 文件 | 主题 |
|---|---|
| [拓展/SSM注解归属.md](拓展/SSM注解归属.md) | Spring / SpringMVC / MyBatis 的注解归属、落点、解析者、五组同名不同家，附课程代码行号 |

## 材料与路径口径

> **材料根目录**：本目录的上一级 `../课程/`（课件 HTML 与随课 `.rar` 原件仍保留在各章目录里）。
> **整理日期**：2026-11-18 初稿；2026-12-02 按《软件考试安排与课程设计提交说明》录音增补（题型、命题清单、AI 规范、AccountService 等）。
> **行号口径**：一律指仓库里**真实源文件**的物理行。每个「代码落点」下的文件名是链接：GitHub 上按 `#L起-L止` 高亮，本地编辑器按同一行号跳转。
>
> **路径口径**：
> - `../课程/N/code/…`：真实源文件，按章节存放。`8/9/10/11` 下是从课件 HTML「完整源码」抽出的标准 `src/` 工程树；`5/6` 下由随课 `.rar` 解出；`1/3/4/7` 是课程包原有文件。
> - 2026-12-02 已把老师完整工程 `SpringSpringMVCMybatis` 中缺失的实体、Mapper 接口、MP 测试与事务代码补进 `1–7` 各章；`../课程/11/code/transaction-demo/` 是从该工程 `com.chapter07` 抽出的转账事务最小树。
> - md 里的代码块只是**摘录**，全文以链接指向的文件为准；两者不一致时以文件为准。
> - `../课程/8/code/Spring` 的 `Ioc` 包是「课件完整源码 + 课堂批注」合并版：课堂版把 `@Autowired + @Qualifier` 换成了 `@Resource(name = …)`，此处保留课件写法为有效代码，课堂写法以注释保留。
>
> **合并口径**：同一个知识点的选择题、填空题、简答题已经合并到同一节，节内用「题型」标注老师原话。
> **重要**：老师两次录音里与课程材料对不上（或材料根本没讲）的点，集中在 00 文件的第 0.1 节；2026-12-02 新录音的题型、命题清单与转写纠错见第 0.2 节。

## 附：考前 10 分钟只看这些

| 主题 | 一句话 |
|---|---|
| IoC/DI | IoC 是目标（控制权给容器），DI 是手段（注入依赖） |
| 组件注解四分类 | `@Component` / `@Controller` / `@Service` / `@Repository`，本质都是 `@Component` |
| DI 三注解 | `@Autowired` 按类型；`@Qualifier` 按名字；`@Resource` 按名字（JSR-250） |
| 自动装配 3 种 | `byName` / `byType` / `constructor` |
| Bean 生命周期 | 构造 → setter 注入 → 初始化（`@PostConstruct`→`afterPropertiesSet`→`init-method`）→ 使用 → 销毁；7 段/11 步见 4.2 |
| AOP 四大概念 | 切面 / 切点 / 通知 / 织入（课件另算连接点） |
| AOP 通知 | Before / AfterReturning / AfterThrowing / After / Around；四类六表现见 5.2 |
| 事务 | 类上默认、方法上覆盖；默认回滚 `RuntimeException/Error`；受检异常 `rollbackFor`；默认传播 `REQUIRED` |
| `#{}` vs `${}` | 预编译防注入 vs 字符串拼接有注入风险 |
| resultType vs resultMap | 自动映射（列名要对）vs 手动映射（任意列/关联）；互斥 |
| 动态 SQL | `if/where/set/choose/foreach/trim/sql+include` |
| `selectKey` | insert 内查主键：`order=AFTER` + `LAST_INSERT_ID()`；或 `useGeneratedKeys` |
| 多对一 / 一对多 | `association javaType/@One` vs `collection ofType/@Many` |
| 缓存 | 一级绑 SqlSession；二级绑 Mapper namespace；二级要 `close/commit` 才提交；没有三级 |
| MP 四大组件 | `BaseMapper` / `IService`+`ServiceImpl` / `Wrapper` / `Page`+分页插件 |
| MP Lambda | `LambdaQueryWrapper` + `Student::getMajor`，类型安全；分页 `Page`+`selectPage` |
| MP 注解 | `@TableName/@TableId/@TableField/@TableLogic/@Version` |
| 逻辑删除 | 删改写 UPDATE，查自动加 `deleted=0` |
| 乐观锁 | `@Version` + `WHERE version=旧值`；悲观锁 `FOR UPDATE` |
| MVC 四核心 | `DispatcherServlet → HandlerMapping → HandlerAdapter → ViewResolver` |
| JSON | `@ResponseBody`/`@RestController` + `annotation-driven` + Jackson；Map 也能转 |
| 路径传参 | `@PathVariable`，`{}` 名 = 参数名 |
| ModelAndView | `prefix`（目录）+ 视图名 + `suffix`（扩展名） |
| 拦截器 | `preHandle/postHandle/afterCompletion`；pre 正序、post/after 逆序；同一 URL 见 23.1 |
| 全局异常 | `@ControllerAdvice` + `@ExceptionHandler`，具体优先 |
| AI 编程 | 编译成功 ≠ 能用；逐行审查、测试、保留记录、不上传密钥 |
| 简答改错 | 指出错误 → 说明原因 → 给改法 → 说验证（28） |
| SSM | 四件套 + 父子容器单向可见 |

## 拆分对照

| 原 `Java考点-知识点整理.md` | 现文件 |
|---|---|
| 顶部材料说明（路径/行号/合并口径） | 本 README |
| §0、§0.1、§0.2 | `00-考试说明与材料缺口.md` |
| 一、Spring IoC / Bean（§1–4） | `01-Spring-IoC与Bean.md` |
| 二、AOP（§5–6）+ 三、事务（§7–8） | `02-Spring-AOP与事务.md` |
| 四、MyBatis（§9–14） | `03-MyBatis.md` |
| 五、MyBatis-Plus（§15–18） | `04-MyBatis-Plus.md` |
| 六、SpringMVC（§19–24） | `05-SpringMVC.md` |
| 七、SSM 与调试（§25–26） | `06-SSM整合与调错.md` |
| 八、考试专项（§27–28） | `07-考试专项-AI规范与改错.md` |
| 附：考前 10 分钟 | 本 README |
