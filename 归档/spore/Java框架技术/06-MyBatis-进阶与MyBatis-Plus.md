# MyBatis 进阶与 MyBatis-Plus（28 题）

> 篇目 6/6 · 上一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
> 范围：resultMap/association、主键回填、一级/二级缓存、MP 注解与 Wrapper、分页插件、逻辑删除、乐观锁。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 1. MyBatis-Plus的设

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102320.jpg)

**解答**：A

**解析**：MyBatis-Plus的核心设计理念是只做增强不做改变，完全兼容MyBatis的全部功能。

- A ✅ 只做增强不做改变，兼容 MyBatis 全部功能——这正是 MP 的定位，在 MyBatis 之上叠加能力而不改其用法。
- B ❌ MP 保留并支持自定义 SQL（Mapper XML/注解），"不再支持"与事实相反。
- C ❌ 代码生成器只是 MP 附带的一个模块，MP 还提供 BaseMapper、Wrapper、分页插件等大量能力。
- D ❌ MP 不重写 ORM，底层仍是 MyBatis，"彻底替换、重写全部 ORM"是过度描述。

## 5. 第5题 BaseMapper的sel

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102438.jpg)

**解答**：正确（√）

**解析**：MyBatis-Plus的BaseMapper内置selectById方法，直接使用即可。

## 6. 第6题 @TableField ex

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102445.jpg)

**解答**：对（√）

**解析**：`@TableField(exist = false)` 的语义就是「该属性在表里不存在」——MyBatis-Plus 生成 SQL 时跳过它（不进 select 列、不进 insert/update），常见用途是临时字段或关联对象。题干与之一致，判对。（原记录判「错」，理由是「并非不映射任何字段」，把注解语义说反了；2026-12-05 更正。）

## 17. 第17题 MyBatis二级缓存是否默

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102704.jpg)

**解答**：错（×）

**解析**：`cacheEnabled` 默认 `true` 只是**总开关**，二级缓存还必须在对应 mapper 里声明 `<cache/>` 才生效；否则每个 `SqlSession` 各查各的（那是默认开启的一级缓存）。另外写入后要 `commit` / `close` 才会把结果放进二级缓存。题干「默认开启、无需任何配置即可跨 SqlSession 生效」为假。

## 18. 第18题 MyBatis-Plus默认

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102716.jpg)

**解答**：C（IdType.ASSIGN_ID 雪花算法）

**解析**：MyBatis-Plus默认使用IdType.ASSIGN_ID，即雪花算法生成分布式唯一ID。

- A ❌ IdType.INPUT 表示主键由用户手动赋值，不是 MP 的默认策略。
- B ❌ IdType.AUTO 依赖数据库自增，需要显式声明，非默认。
- C ✅ 默认 IdType.ASSIGN_ID，由雪花算法生成 19 位分布式唯一 ID。
- D ❌ IdType.UUID 生成 32 位 UUID 字符串，可用但不是默认。

## 20. 第20题 @TableLogic注解的

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102757.jpg)

**解答**：C（标记逻辑删除字段，删除变为UPDATE）

**解析**：@TableLogic用于标记逻辑删除字段，执行删除操作时底层SQL会变为UPDATE语句。

- A ❌ 字段加密靠 TypeHandler 等实现，@TableLogic 与加密无关。
- B ❌ 自动填充创建时间由 @TableField(fill = FieldFill.INSERT) 配合 MetaObjectHandler 完成。
- C ✅ @TableLogic 标记逻辑删除字段，delete 被改写为 UPDATE 置删除标记。
- D ❌ 乐观锁版本控制由 @Version + OptimisticLockerInnerInterceptor 实现。

## 21. 第21题 MP逻辑删除自动过滤

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102810.jpg)

**解答**：对

**解析**：MP开启逻辑删除后，查询操作会自动拼接逻辑删除字段条件以过滤已删除数据。

## 23. 第23题 MyBatis-Plus 主

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102911.jpg)

**解答**：对

**解析**：@TableId(type = IdType.AUTO) 确实表示主键由数据库自增生成，说法正确。

## 25. 第25题 MP 批量插入的 IServ

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102931.jpg)

**解答**：D（saveBatch()）

**解析**：MyBatis-Plus 的 IService 接口中批量插入集合的标准方法为 saveBatch()。

- A ❌ IService 里没有 addAll() 方法，那是 List 等集合类的 API。
- B ❌ save(T) 只保存单个实体，传入集合用不上。
- C ❌ insertBatch() 不是 IService 提供的标准方法名。
- D ✅ saveBatch(Collection) 才是 IService 中集合批量插入的方法。

## 26. 第26题 MyBatis二级缓存作用域

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102958.jpg)

**解答**：C（namespace（mapper映射文件）级别）

**解析**：MyBatis二级缓存以namespace（mapper映射文件）为单位进行缓存，默认关闭。

- A ❌ SqlSession 级别是一级缓存的作用域，二级缓存跨 SqlSession 共享。
- B ❌ 二级缓存不是按单张表划分，缓存 key 由语句与参数构成。
- C ✅ 二级缓存以 namespace（同一个 mapper 映射文件）为单位共享。
- D ❌ 缓存不按单个方法划分，同一 namespace 下的语句共用缓存区域。

## 27. 第27题 @Version注解配合哪个

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103018.jpg)

**解答**：A（OptimisticLockerInnerInterceptor）

**解析**：MyBatis-Plus中，@Version注解需配合OptimisticLockerInnerInterceptor插件才能生效。

- A ✅ OptimisticLockerInnerInterceptor 解析 @Version 字段，UPDATE 时附加 version 条件并自增。
- B ❌ SqlExplainInterceptor 用于分析执行计划、拦截全表更新删除，与版本号无关。
- C ❌ BlockAttackInnerInterceptor 拦截无 where 的全表 update/delete。
- D ❌ PaginationInnerInterceptor 是分页插件，不处理乐观锁。

## 29. 第29题 QueryWrapper l

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103109.jpg)

**解答**：A

**解析**：like方法默认进行全模糊匹配，会在参数两侧自动添加百分号。

- A ✅ like() 默认两侧加 %，生成 ename LIKE '%张%' 全模糊匹配。
- B ❌ '张%' 是右模糊，要用 likeRight()，不是 like() 的默认行为。
- C ❌ like 生成的是 LIKE 而不是等值 =。
- D ❌ '%张' 是左模糊（likeLeft），不是 like() 的默认结果。

## 31. 第31题 实体类中数据库不存在的字段注

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103152.jpg)

**解答**：C（@TableField(exist = false)）

**解析**：MyBatis-Plus中，@TableField(exist = false)用于标识实体类中非数据库表字段的属性。

- A ❌ @Transient 是 JPA 的注解，MP 不识别，属性仍会被当作表字段。
- B ❌ @TableId(value="") 是主键映射注解，不能用来排除普通属性。
- C ✅ @TableField(exist = false) 告诉 MP 该属性表里不存在，增删改查时忽略。
- D ❌ @TableLogic 标记逻辑删除字段，与"表里没有该字段"无关。

## 33. 第34题 MyBatis一级缓存失效操

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103439.jpg)

**解答**：A（不会）

**解析**：相同参数再次执行同一 select 会命中一级缓存，不会使其失效。

- A ✅ 相同参数再次执行同一 select 直接命中一级缓存返回，正属于【不会】失效。
- B ❌ 同一 SqlSession 执行 insert 属于写操作，会清空一级缓存。
- C ❌ 同一 SqlSession 执行 update 同样触发缓存清空。
- D ❌ sqlSession.clearCache() 就是手动清空一级缓存，必然失效。

## 35. 第36题 QueryWrapper的g

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103457.jpg)

**解答**：对

**解析**：在MyBatis-Plus中，gt是“greater than”的缩写，表示“大于”比较条件，说法正确。

## 36. 第37题 resultMap主键字段映

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103515.jpg)

**解答**：A

**解析**：MyBatis的resultMap中，<id>元素专门用于映射数据库主键字段。

- A ✅ `<id>` 的唯一职责就是映射主键列，MyBatis 用它识别行标识，一级缓存与嵌套映射都依赖它
- B ❌ `<key>` 不是 resultMap 的子元素；与主键取值相关的是 insert 里的 `<selectKey>`
- C ❌ `<primary>` 不存在，resultMap 的合法子元素只有 constructor / id / result / association / collection / discriminator
- D ❌ `<result>` 映射普通列；主键若用 `<result>` 写，MyBatis 认不到主键，缓存与关联会出问题

## 42. 第43题 MyBatis 一级缓存的作

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103622.jpg)

**解答**：D（SqlSession 级别）

**解析**：一级缓存基于 SqlSession 实现，随会话关闭而失效，不同 SqlSession 相互隔离。

- A ❌ "应用全局"更接近二级缓存跨会话共享的效果，不是一级缓存。
- B ❌ namespace（mapper）级别是二级缓存的作用域。
- C ❌ "数据库会话"说法含糊，一级缓存绑定的是 SqlSession 对象而非物理连接。
- D ✅ 一级缓存随 SqlSession 创建、随其 close/commit 失效，作用域即 SqlSession 级别。

## 43. 第44题 MP分页查询是否需配置插件

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103631.jpg)

**解答**：错

**解析**：MyBatis-Plus分页查询需配置分页插件，直接使用Page对象不生效

## 44. 第45题 MyBatis 一级缓存的作

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103639.jpg)

**解答**：对

**解析**：MyBatis 一级缓存确实是默认开启，且作用域严格限制在同一个 SqlSession 内。

## 46. 第47题 MyBatis 默认是否支持

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103706.jpg)

**解答**：错

**解析**：`mapUnderscoreToCamelCase` 在原生 MyBatis 里默认 `false`，列 `user_name` 映射不到 `userName`，必须显式开 `<setting name="mapUnderscoreToCamelCase" value="true"/>`——本课四份 `mybatis-config.xml` 都手写了这一行，正说明默认没开。课上说的「MyBatis 支持驼峰」指的是**它有这个开关**，与本题的「**默认**就支持」不是一回事；另注意 MyBatis-Plus 的默认值是 `true`，MP 项目里不写也生效，但题干问的是 MyBatis。（答案维持「错」，2026-12-05 口径说明）

## 48. 第49题 LambdaQueryWra

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103733.jpg)

**解答**：D

**解析**：使用Lambda语法引用实体方法替代字符串列名，实现编译期类型校验，避免字段名拼写错误。

- A ❌ 两者最终拼出的 SQL 相同，执行速度没有优势。
- B ❌ 两者都走同一套 MP 方言机制，支持数据库范围一致。
- C ❌ Lambda 形式反而依赖实体类（方法引用取自实体 getter），不是不需要。
- D ✅ 用方法引用替代列名字符串，编译期即可校验、避免列名写错。

## 50. 第51题 Page对象获取总记录数的方

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103754.jpg)

**解答**：C（getTotal()）

**解析**：Page对象的getTotal()方法用于获取总记录数，getRecords()获取当前页数据。

- A ❌ getSize() 返回每页条数 pageSize。
- B ❌ getPages() 返回总页数。
- C ✅ getTotal() 返回满足条件的总记录数。
- D ❌ getRecords() 返回当前页的实体列表。

## 52. 第53题 MP的updateById默

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103827.jpg)

**解答**：对（√）

**解析**：MyBatis-Plus的updateById方法默认策略是仅更新实体中非null的字段。

## 53. 第54题 继承MP的ServiceIm

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103841.jpg)

**解答**：对（√）

**解析**：`ServiceImpl<M, T>` 实现了 `IService<T>`，`saveOrUpdate`、`getOne`、`saveBatch`、`updateById` 等通用方法都在 `IService` 里，自定义 Service 继承 `ServiceImpl` 后可直接调用，不需要自己写实现。（原记录判「错」，理由「方法调用需符合其定义」不构成否认；2026-12-05 更正。）

## 54. 第55题 resultMap中处理一对 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103856.jpg)

**解答**：D（<association>）

**解析**：resultMap中，`<association>`用于处理一对一关联映射，`<collection>`处理一对多。

- A ❌ `<one>` 不是 resultMap 的合法子元素，DTD 里没有（注解版才是 @One）。
- B ❌ `<collection>` 处理一对多，不是一对一。
- C ❌ `<join>` 同样是编造的标签，DTD 中没有。
- D ✅ `<association>` 专门用于一对一关联映射。

**追问 1**：`<one>` 在 MyBatis 里**不存在**，是个纯干扰项 —— 出题人故意用它来碰瓷注解版的 `@One`。

依据：

- resultMap 的合法子元素（由 mybatis-3-mapper.dtd 定义）只有这些：`<constructor>`、`<id>`、`<result>`、`<association>`、`<collection>`、`<discriminator>`（discriminator 内部才有 `<case>`）。没有 `<one>`，也没有 `<join>`。
- 一对一的两种写法：
  - XML：`<association property="..." column="..." javaType="...">`
  - 注解：`@Result(property="...", column="...", one=@One(select="..."))` —— 是 `@One`，不是 `<one>`。
- 一对多对应：XML `<collection>`，注解 `@Many`。

所以 A `<one>`、C `<join>` 都是编出来的标签，唯一正确答案仍是 D `<association>`。（说明：我本想抓 MyBatis 官方 DTD 原文核实，`mybatis.org/dtd` 与 GitHub raw 均被拦截，以上为凭既有知识作答，我有把握。）

## 55. 第56题 @TableName注解的作

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103923.jpg)

**解答**：B（将实体类与数据库表名建立映射）

**解析**：@TableName用于将实体类与数据库表名建立映射关系。

- A ❌ 声明主键生成策略是 @TableId(type = IdType.XXX) 的职责。
- B ✅ @TableName 把实体类与数据库表名绑定，如 @TableName("t_user")。
- C ❌ 字段驼峰映射由 @TableField 或全局 mapUnderscoreToCamelCase 控制。
- D ❌ 数据源由 Spring 的 DataSource 配置声明，与这个注解无关。

## 57. 第58题 查询列名与实体属性一致时的映

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-104007.jpg)

**解答**：A（使用 resultType 自动映射）

**解析**：结果列名与实体类属性名完全一致时，MyBatis 使用 resultType 即可自动映射，无需手动配置。

- A ✅ 列名与属性名完全一致时 resultType 自动映射就能完成，最简洁。
- B ❌ association 用于嵌套对象关联映射，这里没有关联对象。
- C ❌ 自动映射靠反射调用 setter，不需要"必须手写 setter"。
- D ❌ 逐列写 resultMap 是列名与属性名不一致才需要的笨办法。

## 58. 第59题 MP分页查询需注入的拦截器配

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-104017.jpg)

**解答**：A（PaginationInnerInterceptor）

**解析**：MyBatis-Plus分页查询必须配置PaginationInnerInterceptor拦截器并注册为Bean，否则分页失效。

- A ✅ 必须把 PaginationInnerInterceptor 加进 MybatisPlusInterceptor 并注册为 Bean，分页才生效。
- B ❌ DataSourceProxy 是分布式事务代理数据源，与分页无关。
- C ❌ 不做任何配置时 Page 查询不会自动分页，分页失效。
- D ❌ MP 没有 @EnablePagination 注解，分页靠拦截器而非开关注解。

---

> 上一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
