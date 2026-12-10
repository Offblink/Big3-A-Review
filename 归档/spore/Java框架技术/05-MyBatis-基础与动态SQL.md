# MyBatis 基础与动态 SQL（31 题）

> 篇目 5/6 · 上一篇：[SpringMVC](04-SpringMVC.md) · 下一篇：[MyBatis 进阶与 MyBatis-Plus](06-MyBatis-进阶与MyBatis-Plus.md) · [返回索引](README.md)
> 范围：框架定位与核心对象、核心配置标签、Mapper 接口绑定、`#{}`/`${}` 与注入、`@Param`、动态 SQL 各标签。
> 题号沿用原汇总的全局编号（1–111），标题与原导出文本一致；题目截图在 `../images/`。

---

## 2. 第2题 动态SQL中where元素的

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102417.jpg)

**解答**：A（正确）

**解析**：<where>标签能智能添加WHERE关键字，并剔除多余的AND/OR，防止语法错误。

- A ✅ 「仅在内容存在时输出 WHERE，并剔除开头多余的 AND/OR」：先看内部条件是否为空，再剥掉首个 AND/OR
- B ❌ 「用于 GROUP BY」：`<where>` 只管 WHERE 子句，分组得自己写 GROUP BY
- C ❌ 「替代 `<if>` 使用」：`<where>` 是条件容器，`<if>` 做单条判断，两者配合而非替代
- D ❌ 「无条件输出 WHERE 关键字」：条件全空时 `<where>` 整体不输出，连 WHERE 都没有

## 3. 第3题 foreach 指定迭代分隔

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102424.jpg)

**解答**：D

**解析**：foreach 标签的 separator 属性用于指定每次迭代之间的分隔符。

- A ❌ open：只在整段循环体最前面拼一次（如 `(`），不是元素之间的分隔
- B ❌ close：只在最末尾拼一次（如 `)`）
- C ❌ index：给当前迭代下标/序号起别名，与分隔无关
- D ✅ separator：`separator=","` 就是相邻元素之间插入的字符串，如 `?,?,?`

## 4. 第4题 MyBatis内置数据源默认

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102431.jpg)

**解答**：B（UNPOOLED）

**解析**：MyBatis内置数据源工厂中，UNPOOLED是默认类型，POOLED是常用类型但非默认。

- A ❌ DRUID：阿里第三方连接池，不属内置的 UNPOOLED/POOLED/JNDI 三种
- B ✅ UNPOOLED：`type` 不写时的默认值，每次请求新建连接、用完即关
- C ❌ JNDI：从容器 JNDI 取 DataSource，需要容器提供，不是默认
- D ❌ POOLED：内置连接池实现，常用，但默认仍取 UNPOOLED

## 7. set元素去除更新语句末尾逗

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102501.jpg)

**解答**：对

**解析**：`<set>` 元素能自动删除多余的逗号，避免SQL语法错误，说法正确。

## 8. 第8题 MyBatis内置事务管理器

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102510.jpg)

**解答**：A（JDBC与MANAGED）

**解析**：MyBatis内置事务管理器为JDBC和MANAGED，选项A正确。

- A ✅ JDBC 与 MANAGED：核心包就是 JdbcTransactionFactory 和 ManagedTransactionFactory
- B ❌ JTA 与 SPRING：「SPRING」由 mybatis-spring 单独提供，JTA 也要容器/额外依赖，都不算核心内置
- C ❌ BATCH 与 SIMPLE：这是 Executor 的执行器类型，不是事务管理器
- D ❌ POOLED 与 UNPOOLED：这是 DataSource 的工厂类型，混进了事务管理器

## 9. Mapper方法名与SQL标 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102521.jpg)

**解答**：对

**解析**：MyBatis 生成 Mapper 代理后，调用方法时按「接口全限定名 + 方法名」拼出 statement id 去 Configuration 查（MapperMethod.SqlCommand → resolveMappedStatement），查不到即抛 `BindingException: Invalid bound statement (not found)`，且发生在首次调用该方法时，属运行时异常；`@Param` 只给参数命名，`@Select` 等注解也只是按方法名注册语句，都不能把方法绑到另一个 id；只有绕开接口、用 `SqlSession.selectList("命名空间.id")` 直接调才不受方法名约束，那不属于 Mapper 绑定。故命题正确，原解析把「参数注解」误当成了改绑手段。

## 10. 第10题 下划线转驼峰配置项

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102530.jpg)

**解答**：A（mapUnderscoreToCamelCase=true）

**解析**：「哪个神人起的 A 名字？」——这串词是自解释的拼装：`map`（映射）+ `Underscore`（源：下划线列名 `user_name`）+ `To`（到）+ `CamelCase`（目标：驼峰属性 `userName`），连起来就是「把下划线式列名映射成驼峰式属性名」。XML 里写 `<setting name="mapUnderscoreToCamelCase" value="true"/>`，YAML 写 `map-underscore-to-camel-case: true`；它只作用于自动映射（resultMap 里显式写了 column/property 的用不着），原生 MyBatis 默认 false、MyBatis-Plus 默认 true。B 的 `autoMappingBehavior`（NONE/PARTIAL/FULL）管自动映射严格度，C `camelCaseMapping`、D `columnToProperty` 都是拼出来的假选项。

- A ✅ mapUnderscoreToCamelCase=true：把 `user_name` 自动映射到 `userName`，正是这个开关
- B ❌ autoMapping=upper：自动映射严格度叫 `autoMappingBehavior`，取值 NONE/PARTIAL/FULL，没有 upper
- C ❌ camelCaseMapping=true：MyBatis 没有这个配置项，名字是杜撰的
- D ❌ columnToProperty=true：无此配置，column/property 只是 resultMap 子元素里的属性

## 11. 第11题 MyBatis构建SqlSe

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102547.jpg)

**解答**：B

**解析**：在原生MyBatis中，SqlSessionFactoryBuilder负责解析配置并构建SqlSessionFactory。

- A ❌ Configuration：解析后保存 settings、mappers 元数据的容器对象，不产工厂
- B ✅ SqlSessionFactoryBuilder：`new SqlSessionFactoryBuilder().build(inputStream)` 读配置、建工厂
- C ❌ Executor：SimpleExecutor/ReuseExecutor/BatchExecutor，负责执行 SQL 和一级缓存
- D ❌ SqlSession：由工厂产出的一次会话，方向正好反了

## 12. 第12题 foreach 标签 ope

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102555.jpg)

**解答**：√

**解析**：`open` 在整个 `<foreach>` 输出的最前面拼接一次（`close` 在最末尾一次、`separator` 只在相邻元素之间），所以「整个循环体开始时拼接的字符串」就是它。例如 `<foreach collection="ids" item="id" open="(" close=")" separator=",">#{id}</foreach>` 生成 `( ? , ? , ? )`；集合为空时 `open`/`close` 也整体不输出。原解析把「开始前」和「开始时」强行区分，属过度抠字。

## 13. 第13题 MyBatis核心配置文件根

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102602.jpg)

**解答**：B（<configuration>）

**解析**：MyBatis核心配置文件的最外层根标签是<configuration>。

- A ❌ `<settings>`：configuration 下的子元素，放 mapUnderscoreToCamelCase 等全局开关
- B ✅ `<configuration>`：DTD 规定的根元素，其余标签都嵌在里面
- C ❌ `<mappers>`：注册映射文件的子元素
- D ❌ `<environments>`：配置数据源与事务的 environment 集合，仍是子元素

## 14. 第14题 $ 占位符适用场景

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102619.jpg)

**解答**：D（动态表名、列名、排序字段等无法参数化的部分）

**解析**：`#{}`能防注入并自动加引号，而动态表名等标识符非值，必须用`${}`拼接。

- A ❌ 「传递日期类型参数」：日期是值，`#{}` 走 setDate/Timestamp 即可
- B ❌ 「传递大文本参数」：长文本同样是值，`#{}` 传更安全
- C ❌ 「传递用户输入的查询条件值」：这恰是注入入口，必须 `#{}`
- D ✅ 动态表名、列名、排序字段：属标识符，`?` 占位符不接受，只能 `${}`（须白名单校验）

## 15. 第15题 MyBatis中# 能否防止 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102627.jpg)

**解答**：对

**解析**：MyBatis的#{}使用占位符进行预编译，能有效防止SQL注入。

**追问 1**：对，答案仍是「对」，但我上次说得太干脆了，补两点更准确的说明：

**为什么算对**
- `#{}` 在 MyBatis 中会被改写成 JDBC 的 `?` 占位符，参数值走 `PreparedStatement.setXxx()` 传进去，**值不会被拼进 SQL 文本**，因此不会被数据库解析成语法，SQL 注入不成立。
- 对比 `${}`：那是直接字符串替换拼接，`order by ${col}`、`like '%${x}%'` 这类才有注入风险。所以「用 `#{}` 能有效防注入」这个命题成立。

**需要打补丁的地方（严格抠字眼时）**
- 「预编译」这个词不严谨。MyBatis 只负责生成 `?`，**是否真在数据库端预编译取决于驱动**：MySQL Connector/J 默认 `useServerPrepStmts=false`，走的是客户端预编译，实质是**转义参数值**再拼接，并非服务端 prepare。
- 但即使如此，**防注入的结论不变**——关键是参数与 SQL 结构分离，不是靠「预编译」这四个字。
- 唯一失效场景：把 `#{}` 用在表名、列名、`order by` 字段上，会变成字符串常量导致语法错误或语义不对（不是注入，而是功能不正常），这种情况只能用 `${}` + 白名单校验。

结论：题库标准答案选 ✅。

## 16. 第16题 @Param注解的作用

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102654.jpg)

**解答**：A（将参数命名为 ename，供映射文件中 #{ename} 引用）

**解析**：@Param用于给Mapper接口方法参数命名，供XML映射文件通过#{ename}引用，与类型转换、默认值及结果映射无关。

- A ✅ 将参数命名为 ename：接口写 `@Param("ename") String name` 后，XML 就能用 `#{ename}`
- B ❌ 自动完成类型转换：Java 类型到 JDBC 类型的转换由 TypeHandler 负责
- C ❌ 为参数设置默认值：注解只有 value，没有默认值语义
- D ❌ 声明结果映射关系：列到属性的映射由 resultMap 或自动映射完成

## 19. 第19题 MyBatis中SQL标签i

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102731.jpg)

**解答**：A

**解析**：MyBatis映射文件中，SQL标签的id值必须与Mapper接口中的对应方法名完全一致。

- A ✅ id 必须与接口方法名一致：Mapper 代理按「接口全限定名 + 方法名」定位 statement
- B ❌ 可以随意命名：对不上就抛 `BindingException: Invalid bound statement (not found)`
- C ❌ 必须与返回类型名一致：返回类型由 resultType/resultMap 决定，与 id 无关
- D ❌ 必须大写：id 大小写敏感、要与方法名逐字相同，并非强制大写

## 22. 第22题 动态UPDATE消除末尾逗号 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102822.jpg)

**解答**：B

**解析**：`<set>`标签会自动添加SET关键字并剔除末尾多余逗号，`<trim>`需自定义prefix和suffixOverrides。

- A ❌ `<trim>` 且无 prefix：只有 suffixOverrides="," 会去逗号却不补 SET，还得手写 `update t set`，功能残缺
- B ✅ `<set>`：自动加 SET 并去掉最后一个多余逗号，专职包裹 UPDATE 的字段列表
- C ❌ `<if>`：只按条件决定某段 SQL 拼不拼，既不补 SET 也不去逗号
- D ❌ `<where>`：处理查询条件的 WHERE 前缀与首个 AND/OR，与更新字段无关

**追问 1**：**结论不变，选 B。** 但不是靠"自动"这个词来区分——是我上一条理由给偏了。

题眼的真正落点在"包裹更新字段"这半句：包裹的是一整段字段列表（含 SET 关键字），而不只是"去掉一个逗号"。四个选项里：

- `<where>`、`<if>` 根本不参与去逗号，直接排除。
- 能去末尾逗号的只有 `<trim>` 和 `<set>`。C、D 不用谈。
- A 是标准陷阱：`<trim>` **无 prefix** 时，只会执行 `suffixOverrides=","` 去逗号，不会补 SET。那你必须在外层手写 `update t set`，标签只完成一半工作，也就谈不上"包裹更新字段"。能等价于 `<set>` 的写法是 `<trim prefix="SET" suffixOverrides=",">`——注意它**必须有 prefix**，选项 A 偏偏写"且无 prefix"，就是冲这个来的。

顺带说个可以佐证的事实：MyBatis 的 `<set>` 本身就是用 `<trim prefix="SET" suffixOverrides=",">` 实现的，两者同源。所以出题人给的"正确 trim"必然是带 prefix 的那版；写成"无 prefix"，功能上就残缺了，自然判错。

一句话：这题挑的是"哪个元素专职包裹 UPDATE 的字段列表"，`<set>` 是唯一无争议的答案；A 不是错在"不自动"，是错在"只有半截功能"。

## 24. 第24题 MyBatis模糊查询推荐写

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-102923.jpg)

**解答**：D（正确）

**解析**：选项A语法错误，选项B有SQL注入风险，选项C需手动处理百分号，选项D是安全规范写法。

- A ❌ `LIKE %#{}%`：占位符里没有参数名、字符串也没加引号，语法就不成立
- B ❌ `LIKE '%${kw}%'`：`${}` 把 kw 原样拼进 SQL，可被注入
- C ❌ `LIKE #{kw}` 直接传入 %：`#{}` 只收值，百分号要靠调用方自己拼进参数
- D ✅ `LIKE CONCAT('%',#{kw},'%')`：百分号是 SQL 里的字面量，kw 走 `?` 传参，安全

## 28. 第28题 SqlSession使用方式

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103029.jpg)

**解答**：D（-1）

**解析**：SqlSession由SqlSessionFactory创建，非线程安全，用完必须关闭。

- A ❌ 由 JVM 自动回收：GC 只回收内存对象，不会归还数据库连接，池会被耗干
- B ❌ 应用启动时创建一个并永久使用：那是 SqlSessionFactory 的用法，SqlSession 有状态不能长存
- C ❌ 线程安全，可作为单例全局共享：SqlSession 非线程安全，共享会串事务和连接
- D ✅ 非线程安全，应在方法级获取、用完即关：通常 try-with-resources 或 finally 里 close

**追问 1**：没有意义，是我格式里的一个残留占位符，请忽略它——本题只看 `ANS: D`。

进一步说清楚这道题本身：

- **SqlSessionFactory** 才是线程安全、通常全局单例（应用启动时建一次，B 的正确对象是它，不是 SqlSession）。
- **SqlSession** 非线程安全，且持有 Connection/事务，必须用完即关，一般在方法级（try-with-resources 或 finally）获取和关闭。
- A 错在「JVM 自动回收」——GC 只回收内存对象，不会归还数据库连接，池化连接不关会耗尽；C 错在把它当单例共享。

所以答案 D。以后我输出的 `ANS` 行只取选项字母即可。

## 30. 第30题 MyBatis是自动ORM且

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103135.jpg)

**解答**：×

**解析**：MyBatis是半自动ORM框架，开发者需手动编写SQL。

## 32. 第33题 SQL注入风险判断 ⭐

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103208.jpg)

**解答**：C（正确）

**解析**：${}是直接拼接用户输入，会导致SQL注入；#{}是预编译参数化查询，能防止注入。

- A ❌ `LIKE CONCAT('%',#{kw},'%')`：kw 走 `#{}` 参数化，安全
- B ❌ `ename = #{ename}`：`?` 占位符传值，注入不成立
- C ✅ `ename = '${ename}'`：`${}` 原样拼接，传 `' OR '1'='1` 就能改写条件
- D ❌ `deptno = #{deptno}`：同样是参数化传值，安全

**追问 1**：确定，答案是 **C**。你记反了：MyBatis 里是 **`#{}` 预编译**，**`${}` 是字符串拼接**。

依据（MyBatis 的两种取值语法本质不同）：

| 写法 | 底层机制 | 安全性 |
|---|---|---|
| `#{}` | 生成 `?` 占位符 → `PreparedStatement`，用 `setXxx()` 传值，SQL 先编译后填参 | 参数永远被当「值」，**防注入** |
| `${}` | 纯文本替换，直接把值原样塞进 SQL 字符串，等价于手写字符串拼接 | 用户输入变成 SQL 语法的一部分，**可注入** |

所以：
- A `LIKE CONCAT('%',#{kw},'%')` → 用了 `#{}`，安全（`%` 是写在 SQL 里的字面量，不是用户输入）。
- B `ename = #{ename}`、D `deptno = #{deptno}` → 参数化，安全。
- C `ename = '${ename}'` → `${}` 直接拼用户输入，例如传 `' OR '1'='1`，SQL 就变成 `ename = '' OR '1'='1'`，直接绕过条件 → **注入风险**，题目问的就是它。

容易记混的点：`${}` 常被用来**动态拼接表名、列名、排序字段**（这些位置 `?` 占位符不支持），正因为它是拼接、不预编译，用它才必须严格校验白名单。记法一句话：**`#` = 井号「占位」，`$` = 美元「替换」**。

## 34. 第35题 获取数据库自增主键值的配置

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103446.jpg)

**解答**：C（useGeneratedKeys="true" 且 keyProperty 指向主键属性）

**解析**：MyBatis中需设置useGeneratedKeys为true并指定keyProperty来获取自增主键。

- A ❌ autoIncrement="true"：insert 标签里没有这个属性，属杜撰
- B ❌ 无需任何配置：不开关就不会把生成的主键回填到实体
- C ✅ useGeneratedKeys="true" 且 keyProperty 指向主键属性：开开关并把生成值写回实体 id
- D ❌ keyColumn 即可：keyColumn 只声明主键列名，单独写它不会开启回填

## 37. 第38题 实体类别名配置

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103527.jpg)

**解答**：A（正确）

**解析**：MyBatis 中 <typeAlias> 标签通过 type 和 alias 属性为实体类定义别名，A 正确。

- A ✅ `<typeAlias type="com.pojo.Emp" alias="Emp"/>`：type 写全限定名、alias 起短名，之后 resultType 可写 Emp
- B ❌ `<bean id="Emp"/>`：这是 Spring 的 bean 声明，MyBatis 配置里没有此标签
- C ❌ `<resultMap alias="Emp"/>`：resultMap 没有 alias 属性，它描述列与属性的映射
- D ❌ `<alias class="Emp"/>`：标签名和属性都不存在，正解是 typeAlias + type

## 38. 第39题 SqlSession的线程安

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103540.jpg)

**解答**：错（×）

**解析**：SqlSession 是非线程安全的，不能在多线程间共享同一实例。

## 39. 第40题 Mapper接口映射name

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103552.jpg)

**解答**：D（接口的全限定名）

**解析**：MyBatis绑定Mapper接口时，namespace必须指定为对应接口的全限定名，以建立映射。

- A ❌ 接口的简称：简称与接口全限定名对不上，绑定直接失败
- B ❌ 任意不重复的字符串：namespace 必须精确等于接口全限定名，不能随手取
- C ❌ XML 文件的路径：namespace 与文件放哪无关，只按类名匹配
- D ✅ 接口的全限定名：包名+类名（如 com.dao.EmpMapper），据此建立接口到 XML 的绑定

## 40. 第41题 动态SQL片段拼接方法

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103600.jpg)

**解答**：对

**解析**：`${}`在MyBatis中用于直接拼接动态SQL，如动态表名、列名、排序字段，无法参数化。

## 41. 第42题 MyBatis 框架的定位

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103615.jpg)

**解答**：A（半自动化持久层框架）

**解析**：MyBatis 是半自动化持久层框架，SQL 需写在 XML 或注解中，并非全自动 ORM。

- A ✅ 半自动化持久层框架，SQL 写在 XML 或注解中：SQL 由开发者手写，框架管映射与执行
- B ❌ 全自动 ORM，完全无需编写 SQL：那是 Hibernate/JPA 的定位
- C ❌ 数据库连接池的实现框架：连接池是 Druid/HikariCP 这类组件
- D ❌ Web 层框架，负责请求分发与视图渲染：那是 Spring MVC 的职责

## 45. 第46题 选择标签组合功能类似Java

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103651.jpg)

**解答**：D（switch-case 语句）

**解析**：`<choose>/<when>/<otherwise>` 是 MyBatis 中用于多分支条件判断的标签，类似 Java 的 switch-case 语句。

- A ❌ while 循环：循环遍历用 `<foreach>`
- B ❌ try-catch 语句：那是异常处理，与条件分支无关
- C ❌ for 循环：同样是遍历场景
- D ✅ switch-case 语句：`<choose>` 取第一个成立的 `<when>`，都不成立走 `<otherwise>`，正是多分支

## 47. 第48题 foreach标签指定集合属

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103718.jpg)

**解答**：D（collection）

**解析**：<foreach>标签的collection属性用于指定要遍历的集合参数名，item、index为其他用途属性。

- A ❌ open：循环体整体的前缀（如 `(`）
- B ❌ item：每次迭代当前元素的别名，不是集合名
- C ❌ index：当前迭代的下标/序号别名
- D ✅ collection：指定要遍历的集合，如 list、ids、map 的 key

## 49. 第50题 # 占位符处理方式

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103743.jpg)

**解答**：D（预编译为？占位符并安全设置参数）

**解析**：#{}会进行预编译，将参数安全地设置为?占位符，能防止SQL注入。

- A ❌ 原样输出参数内容：那是 `${}` 的字符串替换行为
- B ❌ 自动添加单引号后拼接：本质仍是拼接，MyBatis 也不会替 `${}` 补引号
- C ❌ 将参数直接拼接到 SQL 字符串中：这是 `${}` 的做法，才有注入风险
- D ✅ 预编译为 ? 占位符并安全设置参数：生成 `?` 后由 PreparedStatement 传值

## 51. 第52题 Mapper多参数注解

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103807.jpg)

**解答**：A（@Param）

**解析**：MyBatis的Mapper接口多参数时，推荐用@Param注解指定参数名。

- A ✅ @Param：多参数时用它命名，XML 里按 `#{ename}`、`#{deptno}` 引用
- B ❌ @Value：Spring 的注解，用于注入配置值
- C ❌ @RequestBody：Spring MVC 的注解，把请求体映射成对象
- D ❌ @Autowired：Spring 的依赖注入注解，与 Mapper 参数无关

## 56. 第57题 MyBatis insert

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-103933.jpg)

**解答**：B（受影响的行数）

**解析**：解析：BaseMapper.insert方法返回int类型，表示成功插入数据库的记录行数。

- A ❌ 自增主键值：主键要靠 useGeneratedKeys + keyProperty 回填到实体，不由返回值给
- B ✅ 题面的「受影响的函数（int）」即插入成功的行数，返回值类型就是 int
- C ❌ 无返回值：`BaseMapper.insert` 明确声明返回 int
- D ❌ 布尔值 true/false：不是 boolean，要靠行数判断成败

## 59. 第60题 where元素输出WHERE

![题目](../../../Spore-题目汇总（里面有阶测）/images/20261010-104024.jpg)

**解答**：对（√）

**解析**：`<where>` 由 `TrimSqlNode` 实现：内部拼接结果非空时才补 `WHERE`，并去掉开头的 `AND` / `OR`；条件全空时整体不输出，连 `WHERE` 都没有。题干「只会在内部条件存在内容时才输出 WHERE 关键字」与此一致，判对。（原记录判「错」，是把题干读成了「总是输出 WHERE 关键字」——那句才为假，两句极性相反，2026-12-05 更正。）

---

> 上一篇：[SpringMVC](04-SpringMVC.md) · 下一篇：[MyBatis 进阶与 MyBatis-Plus](06-MyBatis-进阶与MyBatis-Plus.md) · [返回索引](README.md)
