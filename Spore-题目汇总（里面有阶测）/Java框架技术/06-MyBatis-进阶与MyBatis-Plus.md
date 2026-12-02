# MyBatis 进阶与 MyBatis-Plus（28 题）

> 篇目 6/6 · 上一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
> 范围：resultMap/association、主键回填、一级/二级缓存、MP 注解与 Wrapper、分页插件、逻辑删除、乐观锁。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 1. MyBatis-Plus的设

![题目](../images/20261010-102320.jpg)

**解答**：A

**解析**：MyBatis-Plus的核心设计理念是只做增强不做改变，完全兼容MyBatis的全部功能。

## 5. 第5题 BaseMapper的sel

![题目](../images/20261010-102438.jpg)

**解答**：正确（√）

**解析**：MyBatis-Plus的BaseMapper内置selectById方法，直接使用即可。

## 6. 第6题 @TableField ex

![题目](../images/20261010-102445.jpg)

**解答**：错

**解析**：@TableField(exist = false) 表示该属性不是数据库表中的字段，但并非不映射任何字段，说法错误。

## 17. 第17题 MyBatis二级缓存是否默

![题目](../images/20261010-102704.jpg)

**解答**：×

**解析**：二级缓存默认开启但需配置<cache>标签才生效，且跨SqlSession需提交事务。

## 18. 第18题 MyBatis-Plus默认

![题目](../images/20261010-102716.jpg)

**解答**：C（IdType.ASSIGN_ID 雪花算法）

**解析**：MyBatis-Plus默认使用IdType.ASSIGN_ID，即雪花算法生成分布式唯一ID。

## 20. 第20题 @TableLogic注解的

![题目](../images/20261010-102757.jpg)

**解答**：C（标记逻辑删除字段，删除变为UPDATE）

**解析**：@TableLogic用于标记逻辑删除字段，执行删除操作时底层SQL会变为UPDATE语句。

## 21. 第21题 MP逻辑删除自动过滤

![题目](../images/20261010-102810.jpg)

**解答**：对

**解析**：MP开启逻辑删除后，查询操作会自动拼接逻辑删除字段条件以过滤已删除数据。

## 23. 第23题 MyBatis-Plus 主

![题目](../images/20261010-102911.jpg)

**解答**：对

**解析**：@TableId(type = IdType.AUTO) 确实表示主键由数据库自增生成，说法正确。

## 25. 第25题 MP 批量插入的 IServ

![题目](../images/20261010-102931.jpg)

**解答**：D（saveBatch()）

**解析**：MyBatis-Plus 的 IService 接口中批量插入集合的标准方法为 saveBatch()。

## 26. 第26题 MyBatis二级缓存作用域

![题目](../images/20261010-102958.jpg)

**解答**：C（namespace（mapper映射文件）级别）

**解析**：MyBatis二级缓存以namespace（mapper映射文件）为单位进行缓存，默认关闭。

## 27. 第27题 @Version注解配合哪个

![题目](../images/20261010-103018.jpg)

**解答**：A（OptimisticLockerInnerInterceptor）

**解析**：MyBatis-Plus中，@Version注解需配合OptimisticLockerInnerInterceptor插件才能生效。

## 29. 第29题 QueryWrapper l

![题目](../images/20261010-103109.jpg)

**解答**：A

**解析**：like方法默认进行全模糊匹配，会在参数两侧自动添加百分号。

## 31. 第31题 实体类中数据库不存在的字段注

![题目](../images/20261010-103152.jpg)

**解答**：C（@TableField(exist = false)）

**解析**：MyBatis-Plus中，@TableField(exist = false)用于标识实体类中非数据库表字段的属性。

## 33. 第34题 MyBatis一级缓存失效操

![题目](../images/20261010-103439.jpg)

**解答**：A（不会）

**解析**：相同参数再次执行同一 select 会命中一级缓存，不会使其失效。

## 35. 第36题 QueryWrapper的g

![题目](../images/20261010-103457.jpg)

**解答**：对

**解析**：在MyBatis-Plus中，gt是“greater than”的缩写，表示“大于”比较条件，说法正确。

## 36. 第37题 resultMap主键字段映

![题目](../images/20261010-103515.jpg)

**解答**：A

**解析**：MyBatis的resultMap中，<id>元素专门用于映射数据库主键字段。

## 42. 第43题 MyBatis 一级缓存的作

![题目](../images/20261010-103622.jpg)

**解答**：D（SqlSession 级别）

**解析**：一级缓存基于 SqlSession 实现，随会话关闭而失效，不同 SqlSession 相互隔离。

## 43. 第44题 MP分页查询是否需配置插件

![题目](../images/20261010-103631.jpg)

**解答**：错

**解析**：MyBatis-Plus分页查询需配置分页插件，直接使用Page对象不生效

## 44. 第45题 MyBatis 一级缓存的作

![题目](../images/20261010-103639.jpg)

**解答**：对

**解析**：MyBatis 一级缓存确实是默认开启，且作用域严格限制在同一个 SqlSession 内。

## 46. 第47题 MyBatis 默认是否支持

![题目](../images/20261010-103706.jpg)

**解答**：错

**解析**：MyBatis 默认关闭该映射，需配置 mapUnderscoreToCamelCase 为 true 才生效。

## 48. 第49题 LambdaQueryWra

![题目](../images/20261010-103733.jpg)

**解答**：D

**解析**：使用Lambda语法引用实体方法替代字符串列名，实现编译期类型校验，避免字段名拼写错误。

## 50. 第51题 Page对象获取总记录数的方

![题目](../images/20261010-103754.jpg)

**解答**：C（getTotal()）

**解析**：Page对象的getTotal()方法用于获取总记录数，getRecords()获取当前页数据。

## 52. 第53题 MP的updateById默

![题目](../images/20261010-103827.jpg)

**解答**：对（√）

**解析**：MyBatis-Plus的updateById方法默认策略是仅更新实体中非null的字段。

## 53. 第54题 继承MP的ServiceIm

![题目](../images/20261010-103841.jpg)

**解答**：错

**解析**：继承ServiceImpl后，通过注入Mapper可获得通用Service方法，但方法调用需符合其定义。

## 54. 第55题 resultMap中处理一对 ⭐

![题目](../images/20261010-103856.jpg)

**解答**：D（<association>）

**解析**：resultMap中，`<association>`用于处理一对一关联映射，`<collection>`处理一对多。

**追问 1**：`<one>` 在 MyBatis 里**不存在**，是个纯干扰项 —— 出题人故意用它来碰瓷注解版的 `@One`。

依据：

- resultMap 的合法子元素（由 mybatis-3-mapper.dtd 定义）只有这些：`<constructor>`、`<id>`、`<result>`、`<association>`、`<collection>`、`<discriminator>`（discriminator 内部才有 `<case>`）。没有 `<one>`，也没有 `<join>`。
- 一对一的两种写法：
  - XML：`<association property="..." column="..." javaType="...">`
  - 注解：`@Result(property="...", column="...", one=@One(select="..."))` —— 是 `@One`，不是 `<one>`。
- 一对多对应：XML `<collection>`，注解 `@Many`。

所以 A `<one>`、C `<join>` 都是编出来的标签，唯一正确答案仍是 D `<association>`。（说明：我本想抓 MyBatis 官方 DTD 原文核实，`mybatis.org/dtd` 与 GitHub raw 均被拦截，以上为凭既有知识作答，我有把握。）

## 55. 第56题 @TableName注解的作

![题目](../images/20261010-103923.jpg)

**解答**：B（将实体类与数据库表名建立映射）

**解析**：@TableName用于将实体类与数据库表名建立映射关系。

## 57. 第58题 查询列名与实体属性一致时的映

![题目](../images/20261010-104007.jpg)

**解答**：A（使用 resultType 自动映射）

**解析**：结果列名与实体类属性名完全一致时，MyBatis 使用 resultType 即可自动映射，无需手动配置。

## 58. 第59题 MP分页查询需注入的拦截器配

![题目](../images/20261010-104017.jpg)

**解答**：A（PaginationInnerInterceptor）

**解析**：MyBatis-Plus分页查询必须配置PaginationInnerInterceptor拦截器并注册为Bean，否则分页失效。

---

> 上一篇：[MyBatis 基础与动态 SQL](05-MyBatis-基础与动态SQL.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
