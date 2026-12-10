# MyBatis

> 篇目 4/7 · 上一篇：[Spring AOP 与事务](02-Spring-AOP与事务.md) · 下一篇：[MyBatis-Plus](04-MyBatis-Plus.md) · [返回索引](README.md)
> 范围：§9–14（核心对象与全局配置、Mapper 两种开发与 `#{}`/`${}`、resultMap、动态 SQL、关联映射、缓存）。正文自原 `Java考点-知识点整理.md` 原样拆出，仅修正相对路径。

---

## 9. MyBatis 核心对象与全局配置标签

**题型**：填空题“mb：标签”

**定义**

- 四个核心对象：
  1. `SqlSessionFactoryBuilder`：读配置、建工厂，**用完即弃**。
  2. `SqlSessionFactory`：重量级、**单例**，整个应用一个。
  3. `SqlSession`：一次数据库会话，**非线程安全**，用完 `close()`；`openSession(true)` 自动提交。
  4. Mapper 接口代理：`sqlSession.getMapper(XxxMapper.class)`，按“namespace + 方法名”找 SQL。
- 全局配置标签（`mybatis-config.xml`）：`properties` → `settings` → `typeAliases` → `environments`（`transactionManager` + `dataSource`）→ `mappers`。
- 常用 `settings`：`logImpl`、`mapUnderscoreToCamelCase`、`lazyLoadingEnabled`、`aggressiveLazyLoading`、`localCacheScope`、`cacheEnabled`。
- Mapper 文件标签：`<mapper namespace>`、`<select>`、`<insert>`、`<update>`、`<delete>`、`<resultMap>`、`<sql>`/`<include>`、`<cache>`，以及动态标签（第 12 节）。

**代码落点 1：全局配置（顺序不能乱）**

源码：[`mybatis-config.xml`](<../课程/1/code/mybatis-config.xml#L6-L39>)　**L6–L39**

```xml
<configuration>

    <!-- 引入公共properties文件 -->
    <properties resource="common/db.properties"/>

    <!-- 全局设置 -->
    <settings>
        <!-- 开启日志 -->
        <setting name="logImpl" value="LOG4J"/>
        <!-- 开启驼峰命名自动映射 -->
        <setting name="mapUnderscoreToCamelCase" value="true"/>
    </settings>

    <!-- 环境配置 -->
    <environments default="development">
        <environment id="development">
            <!-- 事务管理器 -->
            <transactionManager type="JDBC"/>
            <!-- 数据源 -->
            <dataSource type="POOLED">
                <property name="driver" value="${jdbc.driver}"/>
                <property name="url" value="${jdbc.url}"/>
                <property name="username" value="${jdbc.username}"/>
                <property name="password" value="${jdbc.password}"/>
            </dataSource>
        </environment>
    </environments>

    <!-- 注册Mapper -->
    <mappers>
        <mapper resource="chapter01/mapper/UserMapper.xml"/>
    </mappers>

</configuration>
```

**代码落点 2：核心对象的创建与使用**

源码：[`UserMapperTest.java`](<../课程/1/code/UserMapperTest.java#L17-L33>)　**L17–L33**

```java
public class UserMapperTest { //创建一个测试类
    /*
    * mybatis中的核心类
    * SqlSessionFactory：数据库连接工厂
    * SqlSession：数据库连接session 类似connection对象
    * */

    private SqlSessionFactory sqlSessionFactory;  //定义一个Mybatis的连接工厂

    @Before  // 这是一个注解的书写 在测试方法执行前执行
    public void init() throws Exception {
        InputStream is = Resources.getResourceAsStream("chapter01/mybatis-config.xml");
        //读取当前项目的数据库的连接文件mybatis-config.xml
        //该文件中包含数据库的连接和该项目的执行sqlMapper文件
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(is);
        //创建一个Mybatis的连接工厂
    }
```

**代码落点 3：Mapper XML 的 CRUD 标签**

源码：[`UserMapper.xml`](<../课程/1/code/UserMapper.xml#L20-L44>)　**L20–L44**

```xml
    <!-- 根据ID查询用户 -->
    <select id="findById" parameterType="int" resultType="com.entity.User">
        SELECT * FROM user WHERE id = #{id}
    </select>

    <!-- 添加用户 -->
    <insert id="addUser" parameterType="com.entity.User"
            useGeneratedKeys="true" keyProperty="id">
        INSERT INTO user(username, password, email)
        VALUES(#{username}, #{password}, #{email})
    </insert>

    <!-- 更新用户 -->
    <update id="updateUser" parameterType="com.entity.User">
        UPDATE user
        SET username = #{username},
            password = #{password},
            email = #{email}
        WHERE id = #{id}
    </update>

    <!-- 删除用户 -->
    <delete id="deleteUser" parameterType="int">
        DELETE FROM user WHERE id = #{id}
    </delete>
```

**得分点**

- 填空“MyBatis 标签”按“**配置标签 + 映射标签 + 动态标签**”三层写，别只写 `<select>`。
- `<mappers>` 注册两种方式：`<mapper resource="...xml"/>` 单文件；`<package name="包名"/>` 批量扫接口（XML 必须**同包同名**）。

### 🧩 9.2 填空：insert 里“再查一次” → `<selectKey>` / `useGeneratedKeys`

老师原话“查询跟 insert 能连用吗？在插入中设置一个查找标签，插入一条数据返回这条数据的组件”，指的是**主键回填**，不是把 `<select>` 和 `<insert>` 两个顶层标签叠加。

**写法 1：`<selectKey>`（标准答案）**

```xml
<insert id="addUser" parameterType="com.entity.User">
    <selectKey keyProperty="id" order="AFTER" resultType="int">
        SELECT LAST_INSERT_ID()
    </selectKey>
    INSERT INTO user(username, password, email)
    VALUES(#{username}, #{password}, #{email})
</insert>
```

| 属性 | 作用 |
|---|---|
| `keyProperty="id"` | 把查到的值写回参数对象的 `id` 属性 |
| `order="AFTER"` | 先 INSERT，再取 `LAST_INSERT_ID()`；MySQL 自增用这个 |
| `order="BEFORE"` | 先查序列，再 INSERT；Oracle 序列用这个 |
| `resultType="int"` | 主键类型 |

**写法 2：`useGeneratedKeys`（课程代码，推荐）**

源码：[`UserMapper.xml`](<../课程/1/code/UserMapper.xml#L25-L30>)　**L25–L30**

```xml
    <insert id="addUser" parameterType="com.entity.User"
            useGeneratedKeys="true" keyProperty="id">
        INSERT INTO user(username, password, email)
        VALUES(#{username}, #{password}, #{email})
    </insert>
```

- `useGeneratedKeys="true"`：让 JDBC 返回自增主键；`keyProperty="id"`：回填到实体。
- 两者选一个即可；考试问“插入中套查询标签”写 `<selectKey>`，问“自增主键回填”写 `useGeneratedKeys`。

---

## 10. Mapper 两种开发方式 + `#{}` 与 `${}`

**题型**：选择题“`$ #`”

**定义**

| 方式 | 写法 | 优点 | 缺点 |
|---|---|---|---|
| **XML** | 接口 + `XxxMapper.xml`（namespace = 接口全限定名，id = 方法名） | 复杂 SQL、动态 SQL 可读性好 | 文件多 |
| **注解** | `@Select/@Insert/@Update/@Delete` 直接写在接口方法上 | 简单 SQL 无需 XML | 动态 SQL 难写（要 `<script>` 包） |

- 两种可**混用**：注解写简单 SQL，XML 写复杂 SQL；`@ResultMap("xmlMapId")` 还能跨方式复用映射。
- **`#{}`**：预编译占位符，生成 `?`，用 `PreparedStatement` 设参；**防 SQL 注入**，能做类型处理。
- **`${}`**：字符串**直接拼接**进 SQL；不防注入；只适合表名/列名/`ORDER BY` 等不能用 `?` 的位置。
- 例：`'%${value}%'` 可被 `' OR 1=1 --` 注入；`'%#{value}%'` 才安全（实际写 `LIKE CONCAT('%', #{value}, '%')`）。

**代码落点 1：注解式 CRUD + `${}` 注入风险写法**

源码：[`UserMapperAnnotation.java`](<../课程/3/code/UserMapperAnnotation.java#L24-L62>)　**L24–L62**

```java
    @Select("SELECT * FROM user")
    List<User> findAll();

    /**
     * 根据ID查询用户（注解方式）
     * 日志输出：会显示参数值
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Integer id);

    /**
     * 添加用户（注解方式）
     * 日志输出：会显示插入的参数
     */
    @Insert("INSERT INTO user(username, password, email) VALUES(#{username}, #{password}, #{email})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addUser(User user);

    /**
     * 更新用户（注解方式）
     * 日志输出：会显示更新的参数
     */
    @Update("UPDATE user SET username = #{username}, password = #{password}, email = #{email} WHERE id = #{id}")
    int updateUser(User user);

    /**
     * 删除用户（注解方式）
     * 日志输出：会显示删除的参数
     */
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteUser(Integer id);

    /**
     * 根据用户名模糊查询（注解方式）
     * 注意：${value} 是字符串拼接，有 SQL 注入风险
     * 日志输出：会显示完整的 SQL 语句
     */
    @Select("SELECT * FROM user WHERE username = '%${value}%'")
    List<User> findByUsernameLike(String username);
```

**代码落点 2：测试里的结论注释（老师原话）**

源码：[`UserMapperAnnotationTest.java`](<../课程/3/code/UserMapperAnnotationTest.java#L111-L131>)　**L111–L131**

```java
    //根据用户名模糊查询 #{} 和 ${} 的区别
    //#{value} 是参数绑定，不会被 SQL 注入  使用的是?占位符
    //${value} 是字符串拼接，有 SQL 注入风险  '%${value}%'
    // select * from user where uname='user' and password='123456' or 1=1
    @Test
    public void testFindByUsername() {
        System.out.println("========== 测试注解方式根据用户名模糊查询 ==========");

        SqlSession sqlSession = sqlSessionFactory.openSession();

        UserMapperAnnotation userMapper = sqlSession.getMapper(UserMapperAnnotation.class);

        List<User> users = userMapper.findByUsernameLike("z");
        for (User user : users) {
            System.out.println(user);
        }



        sqlSession.close();
    }
```

**代码落点 3：注解 Mapper 的注册（`class` 单个 / `package` 批量）**

源码：[`mybatis-config-annotation.xml`](<../课程/3/code/mybatis-config-annotation.xml#L34-L41>)　**L34–L41**

```xml
    <!-- 注册 Mapper（注解方式） -->
    <mappers>
        <!-- 方式1：单独注册注解 sql操作的接口类-->
        <mapper class="com.chapter01.UserMapperAnnotation"/>

        <!-- 方式2：批量注册（推荐） -->
        <!-- <package name="com.chapter01"/> -->
    </mappers>
```

**易错点**

- `#{}` 里写的是**属性名**，不是列名：`#{username}` 取的是参数对象的 `getUsername()`。
- `${}` 拼接字符串时要自己加引号（`'${name}'`），否则 SQL 语法错。
- 注解方式多参数必须 `@Param("名字")`，否则 XML/注解里只能用 `arg0/param1`。

---

## 11. resultType、resultMap 与 Map 返回（自定义返回结果集）

**题型**：填空题“自定义返回结果集：resultType 和 map”；简答题“usermapper：resultType 和 map”

**定义**

- **`resultType`**：直接指定返回类型，MyBatis 把**列名 → 属性名**自动映射。
  - 要求：列名与属性名一致；不一致时用 **SQL 别名**（`id AS uid`）或开 `mapUnderscoreToCamelCase`（`create_time` → `createTime`）。
  - 返回 `java.util.Map` 时，列名就是 map 的 key（适合聚合/动态列）。
- **`resultMap`**：自定义“列 ↔ 属性”映射，适合：
  - 列名与属性名不一致；主键/普通字段要显式声明；
  - 一对一/一对多/多对多（`association` / `collection`）；
  - 需要复用映射规则。
- **二者互斥**：同一个 `<select>` 不能同时写 `resultType` 和 `resultMap`。
- **`resultType="map"`**：一行 → 一个 `Map<String,Object>`；多行 → `List<Map<...>>`；`selectMaps(wrapper)` 是 MP 的同类能力。

**代码落点 1：`resultType` + SQL 别名（列名不一致的解法一）**

源码：[`UserMapper (2).xml`](<../课程/4/code/4-1/UserMapper (2).xml#L64-L71>)　**L64–L71**

```xml
    <!-- 查询所有用户（别名：selectAll） -->
    <select id="selectAll" resultType="com.entity.User">
        select id as uid , username, password ,email from `user`
    </select>

    <select id="selectAllVO" resultType="com.entity.Vo">
        select id as p1 , username AS p2, password as p3 from `user`
    </select>
```

**代码落点 2：`resultMap` + VO（解法二，自由度更高）**

源码：[`UserMapper (2).xml`](<../课程/4/code/4-1/UserMapper (2).xml#L73-L92>)　**L73–L92**

```xml
    <!--

    为了替换resultType的使用resultMap 自由度更高 自定义一个返回类型 可以和任何的模型进行映射
    id:自定义的类型的名
    type:自定义的类型的类(有具体的哪个类做模版)
     详细编写 映射规则  id 主键映射 只能出现一次 result 其他字段映射 可以出现多个

     强调: resultMap 不能和 resultType 同时使用 互斥

    -->

    <resultMap id="userResultMap" type="com.entity.Vo">
        <id     property="p1"          column="id"/>
        <result property="p2"    column="username"/>
        <result property="p3"    column="password"/>

    </resultMap>
    <select id="selectAllByVo" resultMap="userResultMap">
        SELECT *  FROM user
    </select>
```

**代码落点 3：VO 类（属性名 P1/P2/P3 与列名完全无关）**

源码：[`Vo.java`](<../课程/4/code/4-1/Vo.java#L3-L16>)　**L3–L16**

```java
public class Vo { //创建一个VO类 用于封装查询结果

    private Integer P1;
    private String P2;
    private String P3;

    public Vo() {
    }

    public Vo(Integer p1, String p2, String p3) {
        P1 = p1;
        P2 = p2;
        P3 = p3;
    }
```

**代码落点 4：标准 `resultMap`（下划线列 → 驼峰属性）**

源码：[`UserMapper (3).xml`](<../课程/4/code/4-2/UserMapper (3).xml#L20-L27>)　**L20–L27**

```xml
    <resultMap id="userResultMap" type="com.entity.User">
        <id     property="id"          column="id"/>
        <result property="username"    column="username"/>
        <result property="password"    column="password"/>
        <result property="email"       column="email"/>
        <result property="createTime"  column="create_time"/>
        <result property="updateTime"  column="update_time"/>
    </resultMap>
```

**代码落点 5：注解版 `@Results` / `@ResultMap`（含跨 XML 引用）**

源码：[`UserMapper.java`](<../课程/4/code/4-2/UserMapper.java#L30-L73>)　**L30–L73**

```java
    /**
     * 注解方式 1: 直接在方法上定义匿名 ResultMap
     * 适合只给当前方法用的简单映射
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    @Results({
            @Result(property = "id",       column = "id",           id = true),
            @Result(property = "username", column = "username"),
            @Result(property = "password", column = "password"),
            @Result(property = "email",    column = "email"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    User findByIdAnno(Integer id);

    /**
     * 注解方式 2: 在方法上定义【命名 ResultMap】，供 @ResultMap 重复引用
     * 适合多个方法共用同一套映射
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    @Results(id = "annoUserMap", value = {
            @Result(property = "id",       column = "id",           id = true),
            @Result(property = "username", column = "username"),
            @Result(property = "password", column = "password"),
            @Result(property = "email",    column = "email"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    User findByIdWithAnnoMap(Integer id);

    /**
     * 注解方式 3: @ResultMap 引用【注解定义的命名 ResultMap】
     */
    @Select("SELECT * FROM user")
    @ResultMap("annoUserMap")
    List<User> findAllByAnnoMap();

    /**
     * 注解方式 4: @ResultMap 引用【XML 中定义的 ResultMap】
     * 跨方式引用 —— 注解写 SQL，但映射规则复用 XML 的 userResultMap
     */
    @Select("SELECT * FROM user WHERE username LIKE CONCAT('%', #{kw}, '%')")
    @ResultMap("userResultMap")
    List<User> findLikeByXmlMap(@Param("kw") String keyword);
```

**得分点（简答）**

1. `resultType`：自动映射，列名必须对得上（或别名/驼峰）；适合单表、DTO 字段与列一致的场景。
2. `resultMap`：手动映射，列名任意；支持主键、关联、集合；适合多表/字段不一致。
3. 二者**互斥**；`resultType="map"` 适合不确定列或聚合查询。
4. 注解版对应 `@Results`（可命名，供 `@ResultMap` 复用）。

---

## 12. 动态 SQL 标签

**题型**：多选题“动态标签 of Mybatis”；填空题“mb：标签”

**定义（6 个核心标签）**

| 标签 | 作用 | 关键点 |
|---|---|---|
| `<if test="…">` | 条件拼接 | `test` 用 OGNL：`username != null and username != ''` |
| `<where>` | 代替 `WHERE` | 有条件才加 `WHERE`；自动去掉**开头**多余的 `AND/OR` |
| `<set>` | 代替 `SET` | 自动加 `SET`；自动去掉**末尾**多余的逗号 |
| `<choose>/<when>/<otherwise>` | 互斥分支 | 只命中第一个 `when`，相当于 if–else if–else |
| `<foreach>` | 遍历集合 | `collection/item/open/separator/close`；批量插入用 `separator=","` |
| `<trim>` | 自定义裁剪 | `prefix/suffix/prefixOverrides/suffixOverrides`；`<where>/<set>` 的本质 |
| `<sql>` + `<include>` | 片段复用 | `refid` 引用；片段内可含动态标签 |

**代码落点 1：`<if>` + `<where>`、`<set>`**

源码：[`UserMapper (3).xml`](<../课程/4/code/4-2/UserMapper (3).xml#L46-L85>)　**L46–L85**

```xml
    <!--
        1. <if> + <where>  条件查询
           <where> 的作用：
             · 如果没有任何条件 → 自动去掉 WHERE 关键字（不会语法错误）
             · 如果第一个条件带了 AND → 自动去掉首个 AND
           场景：多条件任意组合，有哪个查哪个
    -->
    <select id="findUsersByCondition" parameterType="com.entity.User"
            resultMap="userResultMap">
        SELECT * FROM user
        <where>
            <if test="username != null and username != ''">
                AND username LIKE CONCAT('%', #{username}, '%')
            </if>
            <if test="email != null and email != ''">
                AND email = #{email}
            </if>
            <if test="id != null">
                AND id = #{id}
            </if>
        </where>
    </select>

    <!--
        2. <set>  动态更新
           <set> 的作用：
             · 自动加上 SET 关键字
             · 自动去掉末尾多余的逗号
           场景：只更新非空字段，避免把 null 写回数据库
    -->
    <update id="updateUserSelective" parameterType="com.entity.User">
        UPDATE user
        <set>
            <if test="username != null">username = #{username},</if>
            <if test="password != null">password = #{password},</if>
            <if test="email != null">email = #{email},</if>
            <if test="updateTime != null">update_time = #{updateTime},</if>
        </set>
        WHERE id = #{id}
    </update>
```

**代码落点 2：`<choose>` 与 `<foreach>`（IN 查询 / 批量插入）**

源码：[`UserMapper (3).xml`](<../课程/4/code/4-2/UserMapper (3).xml#L87-L146>)　**L87–L146**

```xml
    <!--
        3. <choose>/<when>/<otherwise>  互斥分支
           相当于 Java 的 if - else if - else
           只命中第一个满足条件的 when，后续全部跳过
           <otherwise> 兜底（相当于最后的 else）
           场景：多个条件有优先级，只取最优先的那一个
    -->
    <select id="findUserPriority" parameterType="com.entity.User"
            resultMap="userResultMap">
        SELECT * FROM user
        <where>
            <choose>
                <when test="id != null">
                    id = #{id}
                </when>
                <when test="username != null and username != ''">
                    username LIKE CONCAT('%', #{username}, '%')
                </when>
                <when test="email != null and email != ''">
                    email = #{email}
                </when>
                <otherwise>
                    1 = 1
                </otherwise>
            </choose>
        </where>
    </select>

    <!--
        4. <foreach>  批量查询（IN 条件）
           属性说明：
             collection="ids"   对应 Java 接口参数 @Param("ids")
             item="id"          遍历中每个元素的变量名
             open="("           开头
             separator=","      分隔符
             close=")"          结尾
           拼接结果：WHERE id IN (1, 2, 3)
    -->
    <select id="findByIds" resultMap="userResultMap">
        SELECT * FROM user
        WHERE id IN
        <foreach collection="ids" item="id"
                 open="(" separator="," close=")">
            #{id}
        </foreach>
    </select>

    <!--
        5. <foreach>  批量插入
           遍历 List<User>，每次迭代生成一条 VALUES 子句
           collection="list"  对应 List<User> 参数（默认名称就是 list）
           拼接结果：VALUES (?, ?, ...), (?, ?, ...), ...
    -->
    <insert id="batchInsert" parameterType="java.util.List">
        INSERT INTO user(username, password, email, create_time, update_time)
        VALUES
        <foreach collection="list" item="u" separator=",">
            (#{u.username}, #{u.password}, #{u.email}, #{u.createTime}, #{u.updateTime})
        </foreach>
    </insert>
```

**代码落点 3：`<trim>` 与 `<sql>/<include>`**

源码：[`UserMapper (3).xml`](<../课程/4/code/4-2/UserMapper (3).xml#L148-L199>)　**L148–L199**

```xml
    <!--
        6. <trim>  自定义字符串裁剪
           属性说明：
             prefix="WHERE"          前缀（存在时才加上）
             suffix=""               后缀
             prefixOverrides="AND |OR "   去掉开头的 AND 或 OR
             suffixOverrides=","      去掉末尾的逗号
           <where> / <set> 本质上就是 <trim> 的特殊写法
    -->
    <select id="findUsersByTrim" parameterType="com.entity.User"
            resultMap="userResultMap">
        SELECT * FROM user
        <trim prefix="WHERE" prefixOverrides="AND |OR ">
            <if test="username != null and username != ''">
                AND username LIKE CONCAT('%', #{username}, '%')
            </if>
            <if test="email != null and email != ''">
                AND email = #{email}
            </if>
        </trim>
    </select>

    <!--
        7. <include> 引用 <sql> 片段
           refid 关联上面定义的 <sql> 的 id
           <sql> 片段可以包含动态 SQL，被 <include> 插入后会继续解析
    -->

    <!--
       <sql> 定义可复用的 SQL 片段，<include> 引用该片段
       片段中可以包含动态 SQL 标签（<if>、<foreach> 等）
   -->
    <sql id="userColumns">
        id, username, password, email, create_time, update_time
    </sql>

    <sql id="commonWhereCondition">
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <if test="email != null and email != ''">
            AND email = #{email}
        </if>
    </sql>

    <select id="findUsersWithInclude" parameterType="com.entity.User"
            resultMap="userResultMap">
        SELECT <include refid="userColumns"/> FROM user
        <where>
            <include refid="commonWhereCondition"/>
        </where>
    </select>
```

**易错点**

- `<where>` 只去掉**第一个** `AND/OR`；条件顺序写错仍可能语法错。
- `<set>` 只去掉**最后一个逗号**；每个 `<if>` 里的逗号要写在字段后。
- `<foreach collection="list">` 的默认名是 `list`（List 参数）或 `array`（数组）；用 `@Param("ids")` 后必须写 `ids`。
- 注解方式写动态 SQL 要 `<script>...</script>` 包住，且双引号要转义——复杂 SQL 一律用 XML。

### 🧩 12.1 填空：`switch` 与 `if` → `<choose>` 与 `<if>`

- `<if test="...">`：**独立条件**，满足就拼进去，多个 `<if>` 可以同时生效（像多个并列 if）。
- `<choose>/<when>/<otherwise>`：**互斥分支**，只命中第一个为真的 `<when>`，后面全部跳过，`<otherwise>` 兜底（像 `switch` / `if–else if–else`）。
- MyBatis **没有 `<switch>` 标签**；老师说的“switch 和 if 不一样”就是“只选一个 vs 可多选”。
- 课程代码：`UserMapper (3).xml` L87–L110（`<choose>`）、L46–L60（`<if>`）。

| Java | MyBatis |
|---|---|
| `if (cond) { ... }` | `<if test="cond">...</if>` |
| `switch/case/default` | `<choose><when test="...">...</when><otherwise>...</otherwise></choose>` |
| `for` 循环 | `<foreach>` |

---

## 📝 13. 关联映射：多对一 / 一对多（简答 emp）

**题型**：填空题“动态 sql：多对一，一对多”；简答题“mb-empmapper 查询 多对一/一对多”

**定义**

- **多对一**：多个员工属于一个部门。Java 侧 `Emp` 里有一个 `Dept dept`；XML 用 `<association property="dept" javaType="Dept">`；注解用 `@One`。
- **一对多**：一个部门有多个员工。Java 侧 `Dept` 里有一个 `List<Emp> emps`；XML 用 `<collection property="emps" ofType="Emp">`；注解用 `@Many`。
- **`javaType` vs `ofType`**：`javaType` 是属性本身的类型（单个对象）；`ofType` 是集合里**元素**的类型（`List<Emp>` → `Emp`）。
- 两种实现：
  1. **嵌套结果**：一条 JOIN 查全部列，`resultMap` 内逐列映射；多表同名字段（`deptno`）必须起别名区分。
  2. **嵌套 select**：主查询查主表，`association/collection` 的 `select` 指向另一个查询，`column` 传参；会产生 **N+1** 次查询；`lazyLoadingEnabled=true` 可延迟加载。
- **一对一与多对一在 MyBatis 写法相同**：都是“一个对象”，都用 `association/@One`；区别只在业务语义与从哪侧发起查询。

**代码落点 1：多对一（嵌套结果）**

源码：[`Chapter05EmpMapper.xml`](<../课程/5/code/chapter05mapper/mapper/Chapter05EmpMapper.xml#L8-L28>)　**L8–L28**

```xml
    <!-- ========== ResultMap  Emp的dept对象结构 ========== -->

    <resultMap id="empWithDeptMap" type="com.entity.Emp">
        <id property="empno" column="empno"/>
        <result property="ename" column="ename"/>
        <result property="job" column="job"/>
        <result property="mgr" column="mgr"/>
        <result property="hiredate" column="hiredate"/>
        <result property="sal" column="sal"/>
        <result property="comm" column="comm"/>
        <result property="deptno" column="emp_deptno"/>
        <!--此时的书写为association代表是一个对象    one2Many的many一方
        association: 一个对象  one2one ,  one2Many的many
        collection:一个集合  one2many的one的一方 ,many2many 的书写
        -->
        <association property="dept" javaType="com.entity.Dept">
            <id property="deptno" column="deptno"/>
            <result property="dname" column="dname"/>
            <result property="loc" column="loc"/>
        </association>
    </resultMap>
```

**代码落点 2：一对多（嵌套结果）**

源码：[`Chapter05DeptMapper.xml`](<../课程/5/code/chapter05mapper/mapper/Chapter05DeptMapper.xml#L8-L36>)　**L8–L36**

```xml
    <!-- ========== ResultMap ========== -->

    <resultMap id="deptWithEmpsMap" type="com.entity.Dept">
        <id property="deptno" column="deptno"/>
        <result property="dname" column="dname"/>
        <result property="loc" column="loc"/>
        <!--此时resultMap中使用的是collection ,表示是一个集合 one2Many的on饿的一方设计-->
        <collection property="emps" ofType="com.entity.Emp">
            <id property="empno" column="empno"/>
            <result property="ename" column="ename"/>
            <result property="job" column="job"/>
            <result property="mgr" column="mgr"/>
            <result property="hiredate" column="hiredate"/>
            <result property="sal" column="sal"/>
            <result property="comm" column="comm"/>
            <result property="deptno" column="emp_deptno"/>
        </collection>
    </resultMap>

    <!-- ========== 一对多（XML方式 携带了一个员工的参数)========== -->
    <select id="one2manyByXml" parameterType="int" resultMap="deptWithEmpsMap">
        SELECT d.deptno, d.dname, d.loc,
               e.empno, e.ename, e.job, e.mgr, e.hiredate, e.sal, e.comm,
               e.deptno AS emp_deptno
        FROM dept d
        LEFT JOIN emp e ON d.deptno = e.deptno
        WHERE d.deptno = #{deptno}
        ORDER BY e.empno
    </select>
```

**代码落点 3：一对一 / 多对一的 SQL**

源码：[`Chapter05EmpMapper.xml`](<../课程/5/code/chapter05mapper/mapper/Chapter05EmpMapper.xml#L46-L64>)　**L46–L64**

```xml
    <!-- ========== 一对一（XML方式）========== -->
    <select id="one2oneByXml" parameterType="int" resultMap="empWithDeptMap">
        SELECT e.empno, e.ename, e.job, e.sal, e.mgr, e.hiredate, e.comm,
               e.deptno AS emp_deptno,
               d.deptno, d.dname, d.loc
        FROM emp e
        LEFT JOIN dept d ON e.deptno = d.deptno
        WHERE e.empno = #{empno}
    </select>

    <!-- ========== 多对一（XML方式）========== -->
    <select id="many2oneByXml" resultMap="empWithDeptMap">
        SELECT e.empno, e.ename, e.job, e.sal, e.mgr, e.hiredate, e.comm,
               e.deptno AS emp_deptno,
               d.deptno, d.dname, d.loc
        FROM emp e
        LEFT JOIN dept d ON e.deptno = d.deptno
        ORDER BY e.empno
    </select>
```

**代码落点 4：注解版 `@One`（一对一/多对一，写法相同）**

源码：[`Chapter05EmpMapper.java`](<../课程/5/code/chapter05Java/Chapter05EmpMapper.java#L13-L28>)　**L13–L28**

```java
    Emp one2oneByXml(Integer empno);

    @Select("SELECT e.empno, e.ename, e.job, e.sal, e.deptno, " +
            "d.deptno AS d_deptno, d.dname, d.loc " +
            "FROM emp e LEFT JOIN dept d ON e.deptno = d.deptno " +
            "WHERE e.empno = #{empno}")
    @Results({
            @Result(property = "empno", column = "empno"),
            @Result(property = "ename", column = "ename"),
            @Result(property = "job", column = "job"),
            @Result(property = "sal", column = "sal"),
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "dept", column = "deptno",
                    one = @One(select = "com.chapter05.Chapter05DeptMapper.findById"))
    })
    Emp one2oneByAnn(Integer empno);
```

**代码落点 5：注解版 `@Many`（一对多）**

源码：[`Chapter05DeptMapper.java`](<../课程/5/code/chapter05Java/Chapter05DeptMapper.java#L15-L25>)　**L15–L25**

```java
    Dept one2manyByXml(Integer deptno);

    @Select("SELECT * FROM dept WHERE deptno = #{deptno}")
    @Results({
            @Result(property = "deptno", column = "deptno"),
            @Result(property = "dname", column = "dname"),
            @Result(property = "loc", column = "loc"),
            @Result(property = "emps", column = "deptno",
                    many = @Many(select = "com.chapter05.Chapter05EmpMapper.selectListByDeptno"))
    })
    Dept one2manyByAnn(Integer deptno);
```

**代码落点 6：延迟加载开关**

源码：[`mybatis-config.xml`](<../课程/5/code/chapter05mapper/mybatis-config.xml#L10-L15>)　**L10–L15**

```xml
    <settings>
        <setting name="logImpl" value="LOG4J"/>
        <setting name="mapUnderscoreToCamelCase" value="true"/>
        <setting name="lazyLoadingEnabled" value="true"/>
        <setting name="aggressiveLazyLoading" value="false"/>
    </settings>
```

**得分点（简答）**

1. 关系判定：看外键在哪张表。`emp.deptno` 外键 → 员工看部门是**多对一**；部门看员工是**一对多**。
2. 多对一：`<association javaType>` / `@One`；一对多：`<collection ofType>` / `@Many`。
3. 嵌套结果 vs 嵌套 select 的区别：一条 JOIN vs 多次查询；后者有 N+1，可延迟加载。
4. 同名字段必须用别名（`e.deptno AS emp_deptno`），否则映射串列。

---

## 14. 缓存：一级 / 二级（分级与绑定对象）

**题型**：多选题“缓存：分级、和谁绑定”

> **老师新录音口误“一级、二级、三级”**：MyBatis **没有三级缓存**，只有一级（SqlSession）和二级（Mapper namespace）。答题写两级，并主动说明“没有三级”，反而显得清楚。

**定义**

| | 一级缓存 | 二级缓存 |
|---|---|---|
| 名称 | LocalCache | Mapper Cache |
| **和谁绑定** | **SqlSession**（一个数据库会话） | **Mapper 的 namespace**（同一 Mapper 的所有 SqlSession 共享） |
| 默认 | **开启**，不能直接关 | **关闭**，需手动开 |
| 生效条件 | 同一个 SqlSession、同一条 SQL、同一组参数 | ①`cacheEnabled=true` ②`<cache/>` 或 `@CacheNamespace` ③实体 `Serializable` ④`commit()`/`close()` 才提交 |
| 失效 | 增删改 / `commit` / `rollback` / `close` / `clearCache` | 本 Mapper 的增删改（`flushCache=true`）/ 手动清 |
| 返回对象 | 同一个对象引用 | `readOnly=false` 返回拷贝（安全）；`true` 返回本体 |
| 关闭方式 | 只能 `localCacheScope=STATEMENT` 禁用 | 不加 `<cache/>` 即可 |

**查询顺序**：一级缓存 → 二级缓存 → 数据库；查库结果先写一级，`commit/close` 时再写二级。

**代码落点 1：两级缓存的定义与失效（课件注释，直接可背）**

源码：[`CacheTest.java`](<../课程/7/code/CacheTest.java#L15-L45>)　**L15–L45**

```java
/**
 * MyBatis 缓存机制完整演示
 *
 * ── 一级缓存（LocalCache）───────────────────────────────────────
 * · 作用域：同一个 SqlSession 内,具体的一个数据库的连接对象
 * · 默认开启，无法关闭（只能通过 localCacheScope=STATEMENT 禁用）
 * · 触发失效：增删改 / commit() / rollback() / close() / clearCache() --会手动的清空一级存存
 *
 * ── 二级缓存（Mapper Cache）─────────────────────────────────────
 * · 作用域：同一个 Mapper 的所有 SqlSession 共享
 * · 默认不开启，需要：
 *     ① 全局 cacheEnabled=true（默认就是 true）
 *     ② Mapper XML 中加 <cache/> 或接口 @CacheNamespace
 *     ③ 实体类 implements Serializable
 *     ④ SqlSession 执行 commit() 或 close()（缓存才提交）
 * · 触发失效：增删改 / 手动 flushCache
 * · 互不影响：不同 Mapper 的二级缓存互相隔离
 *
 * ── 缓存查询流程 ────────────────────────────────────────────────
 *   查询请求
 *     ↓
 *   查一级缓存（当前 SqlSession）── 命中 → 直接返回
 *     ↓ 未命中
 *   查二级缓存（当前 Mapper 所有 SqlSession 共享）── 命中 → 返回并写入一级
 *     ↓ 未命中
 *   查数据库 → 结果写入一级缓存 → （commit/close 时）写入二级缓存
 *
 * ── 日志中的关键字 ──────────────────────────────────────────────
 *   "Preparing: ..."  —— 真的发了 SQL 到数据库
 *   "==>  Preparing"  —— 同上
 *   没有 SQL 日志      —— 走了缓存！
```

**代码落点 2：一级缓存命中（同一 SqlSession，`s1 == s2`）**

源码：[`CacheTest.java`](<../课程/7/code/CacheTest.java#L61-L85>)　**L61–L85**

```java
    @Test
    public void testL1Cache_sameSqlSession() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║ 一、一级缓存：同一个 SqlSession 中，相同查询只发 1 次 SQL ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
        //前提 ：同一个 SqlSession 中 进行sql的查询
        SqlSession sqlSession = sqlSessionFactory.openSession(); // 打开一个数据库连接对象 使用一级缓存
        StudentMapper mapper = sqlSession.getMapper(StudentMapper.class);

        System.out.println(">>> 第 1 次 selectById(1)");
        Student s1 = mapper.selectById(1); //查询后的结果会被缓存到一级缓存中
        System.out.println("    结果: " + s1.getName());

        System.out.println("\n>>> 第 2 次 selectById(1) —— 应该命中一级缓存，不发 SQL！");
        Student s2 = mapper.selectById(1);//执行的sql语句和参数与第1次查询相同，所以命中一级缓存
        System.out.println("    结果: " + s2.getName());

        System.out.println("\n>>> 第 3 次 selectById(2) —— id 不同，缓存 key 不同，要发 SQL");
        Student s3 = mapper.selectById(2);//执行的sql语句和参数与第1次查询不同，所以不命中一级缓存
        System.out.println("    结果: " + s3.getName());

        System.out.println("\n>>> s1 == s2 ? " + (s1 == s2) + "（同一个对象！一级缓存直接返回引用）");

        sqlSession.close();
    }
```

**代码落点 3：二级缓存跨 SqlSession（close 才提交）**

源码：[`CacheTest.java`](<../课程/7/code/CacheTest.java#L166-L185>)　**L166–L185**

```java
    @Test
    public void testL2Cache_basic() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║ 五、二级缓存：跨 SqlSession 共享（关键：close/commit 才提交）║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        System.out.println(">>> ===== Session1：查询后关闭（数据提交到二级缓存）=====");
        SqlSession session1 = sqlSessionFactory.openSession();
        StudentMapper m1 = session1.getMapper(StudentMapper.class);
        m1.selectById(1);
        System.out.println("    Session1 关闭，缓存数据提交到二级缓存");
        session1.close();//关闭session1，提交一级缓存数据到二级缓存

        System.out.println("\n>>> ===== Session2：相同 Mapper，应该命中二级缓存！=====");
        SqlSession session2 = sqlSessionFactory.openSession();
        StudentMapper m2 = session2.getMapper(StudentMapper.class);
        m2.selectById(1);
        System.out.println("    如果没看到 SQL 日志 → 命中二级缓存 ✅");
        session2.close();
    }
```

**代码落点 4：`<cache/>` 与语句级开关**

源码：[`StudentMapper.xml`](<../课程/7/code/chapterCatch/src/main/resources/chapterCatch/mapper/StudentMapper.xml#L1-L25>)　**L1–L25**

```xml
<mapper namespace="com.chapterCatch.mapper.StudentMapper">

    <cache eviction="LRU" size="1024" flushInterval="60000" readOnly="false"/>

    <resultMap id="StudentMap" type="com.chapterCatch.entity.Student">
        <id     column="id"     property="id"/>
        <result column="name"   property="name"/>
        <result column="age"    property="age"/>
        <result column="email"  property="email"/>
        <result column="major"  property="major"/>
        <result column="score"  property="score"/>
    </resultMap>

    <select id="selectById" resultMap="StudentMap" useCache="true">
        SELECT id, name, age, email, major, score FROM student WHERE id = #{id}
    </select>

    <select id="selectByMajor" resultMap="StudentMap" useCache="true">
        SELECT id, name, age, email, major, score FROM student WHERE major = #{major}
    </select>

    <!-- useCache=false：不进二级缓存，每次都查库 -->
    <select id="selectAll" resultMap="StudentMap" useCache="false">
        SELECT id, name, age, email, major, score FROM student
    </select>
```

**易错点**

- 一级缓存“关不掉”，只能 `localCacheScope=STATEMENT` 让它退化成语句级。
- 二级缓存必须 `close()`/`commit()` 才把一级数据提交到二级；只查不关，下一个 Session 命中不了。
- 二级缓存按 **namespace** 隔离，多表查询可能读到旧数据（跨 Mapper 不会互相清空）。

---

> 上一篇：[Spring AOP 与事务](02-Spring-AOP与事务.md) · 下一篇：[MyBatis-Plus](04-MyBatis-Plus.md) · [返回索引](README.md)
