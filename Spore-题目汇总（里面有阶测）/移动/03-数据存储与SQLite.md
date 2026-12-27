# 数据存储与 SQLite（25 题）

> 篇目 2/6 · 上一篇：[Android 基础与 Activity](01-Android基础与Activity.md) · 下一篇：[广播与 Service](04-广播与Service.md) · [返回索引](README.md)
> 范围：五种存储方式、SharedPreferences、内部/外部文件、SQLiteOpenHelper、ContentValues/原生 insert、Cursor 遍历。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 2. 第2题 SQLite特点的错误说法

![题目](../images/20261120-102344003.jpg)

**解答**：B（-1）

**解析**：SQLite是嵌入式数据库，无需单独安装数据库服务器，B说法错误。

- A ❌ “SQLite 支持标准 SQL 大部分语法”：这是 SQLite 的真实特点，属于正确说法，不是题目要选的错误项
- B ✅ “SQLite 需要单独安装数据库服务器”：SQLite 是进程内嵌入式库，没有独立服务器进程，该说法错误，符合题意
- C ❌ “SQLite 支持事务”：SQLite 确实支持事务（BEGIN/COMMIT/ROLLBACK），说法正确
- D ❌ “SQLite 是单文件数据库”：整个数据库就是一个文件，说法正确

## 3. 第3题 SQLite查询返回的结果集 ⭐

![题目](../images/20261120-102351295.jpg)

**解答**：A（Cursor）

**解析**：Python操作SQLite时，执行查询后返回的是游标对象Cursor，用于遍历结果。

- A ✅ “Cursor”：Android 中 query()/rawQuery() 返回 Cursor，可 moveToNext() 逐行遍历
- B ❌ “DataTable”：.NET/ADO.NET 的结果表类型，Android 没有这个类
- C ❌ “ResultSet”：JDBC 的结果集接口，Android 的 SQLite API 不使用
- D ❌ “List<Row>”：Android SQLite 没有 Row 类型，也不返回 List<Row>

## 5. 第5题 SQLiteDatabase ⭐

![题目](../images/20261120-102410178.jpg)

**解答**：B（insert(table, null, values)）

**解析**：insert()方法用于向SQLite数据库插入数据，参数为表名、空列占位符和值。

- A ❌ “save()”：SQLiteDatabase 没有 save() 方法
- B ✅ “insert(table, null, values)”：三个参数分别是表名、nullColumnHack、ContentValues
- C ❌ “execSQL 仅此一种”：execSQL 也能执行 INSERT 语句，但并非唯一方式，insert() 同样可用
- D ❌ “put()”：put() 是 ContentValues 装值的方法，不是数据库插入入口

## 9. 第9题 Cursor遍历结果集标准写

![题目](../images/20261120-102514835.jpg)

**解答**：B

**解析**：while (cursor.moveToNext()) 是Android/Java中Cursor遍历的标准写法。

- A ❌ “cursor.forEach()”：Cursor 不是 Iterable，也没有 forEach() 遍历方法
- B ✅ “while (cursor.moveToNext()) { … }”：moveToNext() 返回是否还有下一行，是标准写法
- C ❌ “for (Row r : cursor)”：Cursor 不可迭代，也没有 Row 元素类型
- D ❌ “while (cursor.hasNext())”：Cursor 没有 hasNext() 方法

## 10. 第10题 内部存储文件写入核心方法 ⭐

![题目](../images/20261120-102524462.jpg)

**解答**：C（openFileOutput(filename, mode)）

**解析**：Android 内部存储写文件需用 openFileOutput() 获取输出流，其余选项均非核心方法。

- A ❌ “saveFile()”：Context 没有 saveFile() 方法
- B ❌ “getWriteStream()”：Android 没有这个 API
- C ✅ “openFileOutput(filename, mode)”：返回 FileOutputStream，写入 /data/data/包名/files 下
- D ❌ “File.create()”：没有这个方法；File.createNewFile() 也只建空文件不写内容

## 13. 第14题 SQLite是否为Andro

![题目](../images/20261120-102614966.jpg)

**解答**：正确（√）

**解析**：SQLite是Android系统内置的轻量级关系型数据库，开发者可直接使用，无需额外安装。

## 14. 第15题 SQLiteDatabase ⭐

![题目](../images/20261120-102627965.jpg)

**解答**：正确

**解析**：SQLiteDatabase的query()方法执行查询并返回一个Cursor对象，用于遍历结果集。

## 16. 第17题 Android内置轻量级关系

![题目](../images/20261120-102647672.jpg)

**解答**：C（SQLite）

**解析**：SQLite是Android系统内置的轻量级关系型数据库，其他选项均非内置。

- A ❌ “SQL Server”：微软的商用服务器数据库，需独立服务，非 Android 内置
- B ❌ “Oracle”：商用大型数据库，非内置
- C ✅ “SQLite”：Android 系统内置的轻量级关系型数据库
- D ❌ “MySQL”：需单独部署服务器，非 Android 内置

## 18. 第19题 ContentValues键

![题目](../images/20261120-102708627.jpg)

**解答**：对

**解析**：ContentValues用于存储键值对，其键代表数据库表中的列名。

## 19. 第20题 Cursor资源释放

![题目](../images/20261120-102714597.jpg)

**解答**：对

**解析**：数据库游标使用完毕后调用close()方法可以释放资源，该说法正确。

## 20. 第21题 获取SharedPrefer

![题目](../images/20261120-102725001.jpg)

**解答**：A（getSharedPreferences("config", MODE_PRIVATE)）

**解析**：在Android中，获取SharedPreferences对象的常用方法是Context的getSharedPreferences()方法。

- A ✅ “getSharedPreferences("config", MODE_PRIVATE)”：Context 提供 getSharedPreferences(name, mode)
- B ❌ “new SharedPreferences()”：SharedPreferences 是接口，不能直接实例化
- C ❌ “openSharedPreferences()”：Android 没有这个方法
- D ❌ “getSP()”：没有这个简写 API

## 23. 第24题 数据库表结构变更处理位置

![题目](../images/20261120-102806261.jpg)

**解答**：A（onUpgrade() 方法并提高版本号）

**解析**：SQLiteOpenHelper中版本升级会回调onUpgrade方法，新增列需在此处理并提高版本号。

- A ✅ “onUpgrade() 方法并提高版本号”：版本号变大触发 onUpgrade，在其中执行 ALTER/迁移
- B ❌ “清单文件”：AndroidManifest 管组件和权限，不管表结构
- C ❌ “onCreate() 重新安装应用”：onCreate 只在数据库首次创建时执行，重装会清掉旧数据
- D ❌ “query() 方法”：query 只做查询，不修改表结构

## 24. 第25题 MODE_APPEND模式的

![题目](../images/20261120-102816468.jpg)

**解答**：正确

**解析**：MODE_APPEND 是文件打开模式，作用是在原文件末尾追加内容，不会覆盖原有内容，说法正确。

## 25. 第26题 openFileOutput

![题目](../images/20261120-102823718.jpg)

**解答**：对

**解析**：openFileOutput默认模式为MODE_PRIVATE，即私有，对其他应用不可见。

## 28. 第29题 SharedPreferen ⭐

![题目](../images/20261120-102846648.jpg)

**解答**：错

**解析**：SharedPreferences仅适合存储少量简单键值对，不适合大量结构化列表数据。

## 31. 第32题 SQLiteOpenHelp ⭐

![题目](../images/20261120-102909784.jpg)

**解答**：D（数据库第一次被创建时）

**解析**：onCreate()仅在数据库文件第一次被创建时调用，用于初始化表结构。

- A ❌ “版本号降低时”：降版本会触发 onDowngrade，不是 onCreate
- B ❌ “每次查询”：查询走 getReadableDatabase，与建库回调无关
- C ❌ “每次打开应用”：库文件已存在时不会再次 onCreate
- D ✅ “数据库第一次被创建时”：onCreate 仅在库文件首次创建时调用

## 34. 第35题 SharedPreferen

![题目](../images/20261120-102953477.jpg)

**解答**：D（D）

**解析**：SharedPreferences写入需先通过edit()获取Editor，再put数据，最后apply或commit提交。

- A ❌ “直接 sp.putString()”：SharedPreferences 自身没有 putString，写入必须经 Editor
- B ❌ “先 commit 后 put”：顺序颠倒，commit 之前必须先 put
- C ❌ “写入必须开子线程”：apply() 异步、commit() 同步，主线程同样可写
- D ✅ “edit() 获得 Editor → putString → apply()/commit()”：完整且正确的写入流程

## 35. 第36题 SQLite数据库辅助类 ⭐

![题目](../images/20261120-103002296.jpg)

**解答**：B（SQLiteOpenHelper）

**解析**：创建或升级SQLite数据库通常需要继承SQLiteOpenHelper类，而非选项所列。

- A ❌ “save()”：没有这个建库/升级入口
- B ✅ “SQLiteOpenHelper”：通过继承它并实现 onCreate/onUpgrade 来建库与升级
- C ❌ “insert()”：只插入数据，不建库、不升级
- D ❌ “open()”：不存在这种数据库辅助方法

## 37. 第38题 登录用户名持久化存储 ⭐

![题目](../images/20261120-103038550.jpg)

**解答**：A（SharedPreferences）

**解析**：SharedPreferences 可将数据持久化保存到文件，应用重启后数据依然存在。

- A ✅ “SharedPreferences”：键值写入 xml 文件，应用重启后仍在
- B ❌ “静态局部变量”：进程被杀即丢失，无法支持重启后使用
- C ❌ “成员变量”：随 Activity 销毁而丢失
- D ❌ “Intent”：只在页面间传参，不落地持久化

## 39. 第41题 SharedPreferen ⭐

![题目](../images/20261120-103058440.jpg)

**解答**：错

**解析**：commit()是同步提交，apply()才是异步提交，故说法错误。

## 43. 第45题 onUpgrade回调时机 ⭐

![题目](../images/20261120-103207193.jpg)

**解答**：正确

**解析**：SQLiteOpenHelper的onUpgrade()确实在数据库版本号提高时被回调。

## 44. 第47题 openFileOutput ⭐

![题目](../images/20261120-103231534.jpg)

**解答**：B（覆盖原文件重新写入）

**解析**：MODE_PRIVATE表示私有模式，覆盖原文件写入，仅当前应用可访问。

- A ❌ “加密写入”：MODE_PRIVATE 只控制访问权限与写入方式，不加密
- B ✅ “覆盖原文件重新写入”：默认截断原文件重写，其他应用不可访问
- C ❌ “公共可读”：公共可读是已废弃的 MODE_WORLD_READABLE
- D ❌ “追加方式写入已有文件”：追加是 MODE_APPEND 的语义

## 46. 第49题 SharedPreferen ⭐

![题目](../images/20261120-103300631.jpg)

**解答**：正确

**解析**：SharedPreferences 确实是以 XML 文件形式来存储键值对数据的。

## 47. 第51题 少量简单键值对配置的存储方式 ⭐

![题目](../images/20261120-103315471.jpg)

**解答**：C（SharedPreferences）

**解析**：SharedPreferences 专用于以键值对形式保存少量简单配置数据。

- A ❌ “SQLite 数据库”：适合结构化、较大数据量，存开关状态过于笨重
- B ❌ “网络存储”：依赖联网与服务器，本地开关配置不应如此
- C ✅ “SharedPreferences”：专用于少量简单键值对配置
- D ❌ “ContentProvider”：用于跨应用数据共享，局部配置不需要

## 50. 第55题 Android数据存储方式正

![题目](../images/20261120-103406075.jpg)

**解答**：D

**解析**：文件存储常用于保存日志、文本等文件型数据，SQLite支持事务，内存缓存非永久，SharedPreferences不适合大量列表。

- A ❌ “SQLite 不支持事务”：SQLite 支持事务，说法错误
- B ❌ “内存缓存是永久存储”：内存随进程结束即丢失，不是永久
- C ❌ “SharedPreferences 适合存储大量列表数据”：只适合少量键值对
- D ✅ “文件存储适合保存日志/文本等文件型数据”：与文件存储的定位一致

---

> 上一篇：[Android 基础与 Activity](01-Android基础与Activity.md) · 下一篇：[广播与 Service](04-广播与Service.md) · [返回索引](README.md)
