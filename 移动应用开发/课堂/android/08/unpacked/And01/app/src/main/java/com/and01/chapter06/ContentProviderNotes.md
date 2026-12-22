# 教学知识点：ContentProvider 跨应用数据共享（BookProvider + BookProviderActivity）

---

## 一、ContentProvider 是什么

**ContentProvider 是 Android 四大组件之一**，用于**跨应用**共享结构化数据。

```
Android 四大组件回顾：
┌─────────────┐  ┌──────────────┐  ┌────────┐  ┌──────────┐
│  Activity   │  │Broadcast     │  │Service │  │Content   │
│  (界面交互)  │  │Receiver      │  │(后台)  │  │Provider  │
└─────────────┘  └──────────────┘  └────────┘  └──────────┘
                                                     ═════════════
                                                     跨应用数据共享
```

### 什么时候需要 ContentProvider？

| 场景 | 说明 |
|---|---|
| **跨 App 数据共享** | A App 需要访问 B App 的数据（如通讯录） |
| **封装数据访问接口** | 不想暴露内部数据库结构，只暴露标准接口 |
| **配合 CursorLoader** | 实现数据变化时自动刷新 UI |
| **系统自带 Provider** | 通讯录、短信、媒体库都是 ContentProvider |

### ContentProvider 的 C/S 模型

ContentProvider 不是一个"类"，而是一套**完整的通信机制**。它分两边：

```
┌─────────────────────────────────────────────────────────────┐
│                                                             │
│   Client 端（调用方）          Server 端（数据提供方）        │
│   ────────────────            ──────────────────            │
│                                                             │
│   ContentResolver  ───────▶   ContentProvider              │
│                                                             │
│   你不能直接 new Provider！    你不能直接 new Resolver！     │
│   必须通过 getContentResolver()必须继承 ContentProvider    │
│                                                             │
│   ┌───────┐ ┌──────┐ ┌─────┐  ┌──────┐ ┌──────┐ ┌──────┐  │
│   │ query │ │insert│ │update│  │query │ │insert│ │update│  │
│   │delete │ │getType│      │  │delete│ │getType│ │onCreate│ │
│   └───────┘ └──────┘ └─────┘  └──────┘ └──────┘ └──────┘  │
│                                                             │
│   这就是 Client ←── Binder IPC ──▶ Server 的 6 对方法        │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

**教学顺序说明：**
本章我们先学 **Client 端怎么调**（ContentResolver API），看到"效果"建立直觉；
再看 **Server 端怎么实现**（BookProvider 的 6 个方法），理解"背后怎么响应"；
最后揭秘 **底层原理** —— Binder IPC、AMS、懒加载、权限拦截。

### 核心架构速览

在深入细节之前，先快速建立"全景图"：

#### 🧩 核心架构

- **数据提供方（ContentProvider）**：封装底层存储（数据库、文件、网络等），对外暴露增删改查接口，并控制访问权限。
- **数据访问方（ContentResolver）**：外部应用通过它统一管理不同 ContentProvider 的操作，无需关心数据来源和具体实现。
- **URI 标识**：每个数据集用 `content://authority/path/id` 唯一标识，系统根据 authority 找到对应 Provider。

```
┌────────────────────┐     URI 路由      ┌────────────────────┐
│  ContentResolver   │ ─────────────────▶ │  ContentProvider   │
│   (外部应用调用)    │  content://...     │   (数据提供者)      │
└────────────────────┘                    └─────────┬──────────┘
                                                    │
                                                    ▼
                                          ┌────────────────────┐
                                          │   底层数据存储       │
                                          │ (SQLiteDB / File…)  │
                                          └────────────────────┘
```

#### 🔄 工作流程

| 步骤 | 说明 |
|---|---|
| **① 注册** | 在 `AndroidManifest.xml` 中声明 Provider，指定 authority 和读写权限 |
| **② 请求** | 外部应用通过 `getContentResolver().query/insert/update/delete()` 发起操作，传入目标 URI |
| **③ 路由** | 系统解析 URI 的 authority，找到对应 Provider，调用其相应方法 |
| **④ 执行** | Provider 在 Binder 线程池中执行 CRUD 操作，操作底层数据存储 |
| **⑤ 返回** | 查询返回 Cursor 结果集；增删改返回操作行数或新数据 URI |

#### ⚠️ 关键细节

- **线程模型**：`onCreate()` 运行在**主线程**，不能做耗时操作；CRUD 方法运行在 **Binder 线程池**，可能并发调用，需注意线程同步。
- **数据变化通知**：数据变更后调用 `notifyChange()` 通知所有注册的 `ContentObserver`，实现 UI 实时更新。
- **权限控制**：可通过 `android:permission`、`readPermission`、`writePermission` 及 `<path-permission>` 实现细粒度访问控制。

#### 🛠️ 自定义 Provider 步骤

1. **继承 ContentProvider**，实现 `onCreate()`、`query()`、`insert()`、`update()`、`delete()`、`getType()` 六个方法。
2. **定义 URI 和 UriMatcher**，用于匹配不同类型的数据请求（整表 vs 单条）。
3. **在 Manifest 中注册** Provider，配置 authority 和权限。

#### 一句话总结

> ContentProvider 就是 Android 为应用间数据共享提供的 **标准化 RESTful 接口**，底层用 Binder 跨进程通信，外部应用通过 ContentResolver 和 URI 即可操作数据，无需了解数据存储细节。

---

## 二、快速体验：ContentResolver 怎么用

> 这是一个 Client 视角 —— **假设 BookProvider 已经存在**，我该怎么调用它？
> 看完这一节，你就能写出增删改查的完整代码。

### 2.1 ContentResolver vs ContentProvider

| 角色 | 类名 | 做什么 |
|---|---|---|
| **Server**（数据提供者） | `ContentProvider` | 暴露数据，实现 6 个方法，被调用 |
| **Client**（数据调用者） | `ContentResolver` | 通过 `resolver.query/insert/update/delete` 发起调用 |

**两条"禁令"：**
- ❌ Client 端绝对不能 `new BookProvider()`
- ❌ Server 端绝对不能绕开 `ContentResolver` 直接暴露 `SQLiteDatabase`

### 2.2 URI —— 数据的"地址"

Client 和 Server 用 **URI** 来定位数据，这是两边共享的"语言"。

```
URI 格式：
content://<authority>/<path>/<id>
  │          │            │       │
  │          │            │       └── 可选：具体某条记录 ID
  │          │            └── 路径：表名或资源类型
  │          └── 授权：Provider 的唯一标识（全局不能重复）
  └── 固定协议：content://

本项目示例：
content://com.and01.book.provider/book       ← 整个 book 表
content://com.and01.book.provider/book/1     ← book 表中 id=1 的记录
```

> **authority 命名约定：** 一般用 `包名 + .provider`，比如 `com.and01.book.provider`。
> 因为包名已经是唯一的，加上后缀后 authority 全局唯一不会冲突。

### 2.3 UriMatcher —— Server 端匹配不同 URI

当 Server 端收到一个 URI，它需要知道是"查整表"还是"查单条"。`UriMatcher` 就是干这个的：

```java
// BookProvider.java
// 定义两个匹配码，也可以用其他数字，只要自己统一就行
private static final int BOOK_DIR = 0;       // /book       → 整表
private static final int BOOK_ITEM = 1;      // /book/123   → 单条

// UriMatcher.NO_MATCH = -1，表示没匹配上
private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

// 静态代码块：类加载时只执行一次，注册匹配规则
static {
    uriMatcher.addURI(AUTHORITY, "book", BOOK_DIR);      // 完全匹配
    uriMatcher.addURI(AUTHORITY, "book/#", BOOK_ITEM);   // # 通配符，只匹配数字
}
// 注意：# 匹配任意数字（0-9999...），* 匹配任意字符串
```

Server 端每个方法里都用它来判断：
```java
switch (uriMatcher.match(uri)) {
    case BOOK_DIR:   // 整表操作 → db.query(...)
        break;
    case BOOK_ITEM:  // 单条操作 → db.query(..., "id=?", new String[]{bookId})
        break;
    default:
        throw new IllegalArgumentException("Unknown URI: " + uri);
}
```

### 2.4 BookProviderActivity —— Client 端完整 CRUD 代码

> 假设 BookProvider 已经注册好了（第三章会讲），
> 直接用 ContentResolver 调它的 6 个方法。

**关键常量（从 BookProvider 拿到）：**
```java
// BookProvider.BOOK_DIR_URI = Uri.parse("content://com.and01.book.provider/book")
public static final Uri BOOK_DIR_URI = BookProvider.BOOK_DIR_URI;
```

#### 查询 —— `resolver.query()`

```java
private void queryAllBooks() {
    ContentResolver resolver = getContentResolver();

    // 5 个参数：uri, projection, selection, selectionArgs, sortOrder
    // 全部传 null 表示：查所有列、不加 WHERE 条件、默认排序
    Cursor cursor = resolver.query(BOOK_DIR_URI, null, null, null, null);

    while (cursor.moveToNext()) {
        // 通过列名获取索引，再取值
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
        double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
    }
    cursor.close();  // ⚠️ Cursor 必须手动 close！
}
```

#### 插入 —— `resolver.insert()`

```java
private void insertBook() {
    ContentValues values = new ContentValues();
    values.put("name", "新书名");
    values.put("author", "新作者");
    values.put("price", 59.00);

    // insert 只能用表级 URI，新记录 id 由数据库自动生成
    Uri resultUri = getContentResolver().insert(BOOK_DIR_URI, values);
    // resultUri = content://com.and01.book.provider/book/新ID
}
```

#### 更新 —— `resolver.update()`

```java
// 方式一：通过 URI 定位单条记录
private void updateBook() {
    Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + 图书ID);  // /book/3
    ContentValues values = new ContentValues();
    values.put("price", 99.00);
    int rows = getContentResolver().update(itemUri, values, null, null);
    // rows = 影响的行数（0 表示没找到）
}

// 方式二：通过 selection 批量更新（用 BOOK_DIR_URI）
private void updateBatch() {
    ContentValues values = new ContentValues();
    values.put("price", 50.00);
    // 把所有价格 < 30 的图书，统一改为 50
    int rows = getContentResolver().update(
            BOOK_DIR_URI,              // 表级 URI
            values,
            "price<?",                 // WHERE 条件
            new String[]{"30"});       // 条件中 ? 的值
}
```

#### 删除 —— `resolver.delete()`

```java
// 方式一：删单条
private void deleteBook() {
    Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + 图书ID);
    int rows = getContentResolver().delete(itemUri, null, null);
}

// 方式二：批量删
private void deleteBatch() {
    int rows = getContentResolver().delete(
            BOOK_DIR_URI,
            "price<?",
            new String[]{"20"});
}
```

#### 查看 MIME 类型 —— `resolver.getType()`

```java
private void showType() {
    ContentResolver resolver = getContentResolver();

    // 表级 URI → dir（directory，表示一组记录）
    String dirType = resolver.getType(BOOK_DIR_URI);
    // → "vnd.android.cursor.dir/vnd.com.and01.book"

    // 单条 URI → item（表示一条记录）
    Uri itemUri = Uri.parse(BOOK_DIR_URI + "/1");
    String itemType = resolver.getType(itemUri);
    // → "vnd.android.cursor.item/vnd.com.and01.book"
}
```

### 2.5 CRUD 对照表 —— Resolver 调 Provider 的完整映射

| ContentResolver 调用 | 传入 URI | BookProvider 对应方法 | SQL 对应 |
|---|---|---|---|
| `resolver.query()` | `BOOK_DIR_URI` 或 `BOOK_DIR_URI + "/id"` | ② `query()` | SELECT |
| `resolver.insert()` | 只能 `BOOK_DIR_URI` | ④ `insert()` | INSERT |
| `resolver.update()` | 单条 URI 或 `BOOK_DIR_URI + selection` | ⑤ `update()` | UPDATE |
| `resolver.delete()` | 单条 URI 或 `BOOK_DIR_URI + selection` | ⑥ `delete()` | DELETE |
| `resolver.getType()` | 任意 URI | ③ `getType()` | — |
| （Provider 启动时自动） | — | ① `onCreate()` | CREATE TABLE |

---

## 三、BookProvider 实现 —— Server 端怎么响应

> 上一章你已经会用 ContentResolver 调 BookProvider 了。
> 这一章我们把 BookProvider 本身实现出来 —— 看看收到 resolver 调用后，Provider 内部怎么处理。

### 3.1 注册在 AndroidManifest.xml

```xml
<provider
    android:name=".chapter06.BookProvider"
    android:authorities="com.and01.book.provider"
    android:enabled="true"
    android:exported="true" />
```

| 属性 | 说明 |
|---|---|
| `android:authorities` | URI 中的 `<authority>` 部分，必须**全局唯一** |
| `android:enabled` | `true` = 允许系统启动 |
| `android:exported` | `true` = 允许其他 App 访问（生产环境务必配权限，见第五章） |

### 3.2 BookDbHelper —— 底层数据库

Provider 的数据最终还是存在 SQLite 里，用 `SQLiteOpenHelper` 创建和管理：

```java
private static class BookDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "book.db";
    private static final int DB_VERSION = 1;

    // 建表 SQL
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS book (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +  // 自增主键
            "name TEXT," +                              // 书名
            "author TEXT," +                            // 作者
            "price REAL)";                              // 价格（SQLite 实数用 REAL）

    public BookDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);  // 数据库第一次创建时执行
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS book");
        onCreate(db);  // 简单粗暴：删旧表，重建新表
    }
}
```

数据库文件默认位置：`/data/data/<包名>/databases/book.db`

### 3.3 ① onCreate —— Provider 启动时初始化

> onCreate() 是 6 个方法中**唯一一个不是由 resolver 直接调用**的。
> 它在 Provider **第一次被访问时**由系统自动触发（懒加载，下一章讲原理）。

```java
@Override
public boolean onCreate() {
    dbHelper = new BookDbHelper(getContext());
    SQLiteDatabase db = dbHelper.getWritableDatabase();

    // 表为空时预置 3 本示例图书
    // 目的：卸载重装后有初始数据；正常使用时不会重复插入
    Cursor c = db.query(TABLE_NAME, null, null, null, null, null, null);
    if (c.getCount() == 0) {
        ContentValues v = new ContentValues();

        v.put("name", "Android 第一行代码");
        v.put("author", "郭霖");
        v.put("price", 79.00);
        db.insert(TABLE_NAME, null, v);

        v.clear();  // ⚠️ ContentValues 是同一个对象，clear 后再 put 新值
        v.put("name", "Android 开发艺术探索");
        v.put("author", "任玉刚");
        v.put("price", 89.00);
        db.insert(TABLE_NAME, null, v);

        v.clear();
        v.put("name", "疯狂 Android 讲义");
        v.put("author", "李刚");
        v.put("price", 69.00);
        db.insert(TABLE_NAME, null, v);
    }
    c.close();
    return true;
}
```

### 3.4 ② query —— 查询实现

```java
@Override
public Cursor query(@NonNull Uri uri,
                    @Nullable String[] projection,
                    @Nullable String selection,
                    @Nullable String[] selectionArgs,
                    @Nullable String sortOrder) {
    SQLiteDatabase db = dbHelper.getReadableDatabase();  // 查询用只读库
    Cursor cursor;

    switch (uriMatcher.match(uri)) {
        case BOOK_DIR:
            // content://.../book → 查全部
            cursor = db.query(TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
            break;
        case BOOK_ITEM:
            // content://.../book/1 → 查单条
            // getPathSegments() 把 URI 路径拆成 [0]="book", [1]="1"
            String bookId = uri.getPathSegments().get(1);
            cursor = db.query(TABLE_NAME, projection, "id=?", new String[]{bookId}, null, null, sortOrder);
            break;
        default:
            throw new IllegalArgumentException("Unknown URI: " + uri);
    }

    // ⭐ 告诉 Cursor 监听这个 URI 的数据变化
    // 以后 Provider 调 notifyChange() 时，Cursor 会自动刷新
    if (getContext() != null) {
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
    }
    return cursor;
}
```

### 3.5 ④ insert —— 插入实现

```java
@Override
public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
    // insert 只能用表级 URI（/book），不接受单条 URI（/book/1）
    // 因为插入时 id 由数据库自增，Client 不需要也不能指定
    if (uriMatcher.match(uri) != BOOK_DIR) {
        throw new IllegalArgumentException("Only support dir URI for insert");
    }

    SQLiteDatabase db = dbHelper.getWritableDatabase();  // 写入用可写库
    long newId = db.insert(TABLE_NAME, null, values);

    // ContentUris.withAppendedId(uri, id) 把新 id 追加到 URI 末尾
    // content://.../book + 5 → content://.../book/5
    Uri returnUri = ContentUris.withAppendedId(uri, newId);

    // ⭐ notifyChange —— 通知所有监听这个 URI 的观察者：数据变了！
    if (getContext() != null) {
        getContext().getContentResolver().notifyChange(returnUri, null);
    }
    return returnUri;
}
```

### 3.6 ⑤ update —— 更新实现

```java
@Override
public int update(@NonNull Uri uri,
                  @Nullable ContentValues values,
                  @Nullable String selection,
                  @Nullable String[] selectionArgs) {
    SQLiteDatabase db = dbHelper.getWritableDatabase();
    int updatedRows;

    switch (uriMatcher.match(uri)) {
        case BOOK_DIR:
            // 整表级：配合 selection 批量更新
            // 比如把价格 < 50 的图书统一涨价
            updatedRows = db.update(TABLE_NAME, values, selection, selectionArgs);
            break;
        case BOOK_ITEM:
            // 单条级：URI 自带 id
            String bookId = uri.getPathSegments().get(1);
            updatedRows = db.update(TABLE_NAME, values, "id=?", new String[]{bookId});
            break;
        default:
            throw new IllegalArgumentException("Unknown URI: " + uri);
    }

    if (updatedRows > 0 && getContext() != null) {
        getContext().getContentResolver().notifyChange(uri, null);
    }
    return updatedRows;
}
```

### 3.7 ⑥ delete —— 删除实现

逻辑和 update 对称：

```java
@Override
public int delete(@NonNull Uri uri,
                  @Nullable String selection,
                  @Nullable String[] selectionArgs) {
    SQLiteDatabase db = dbHelper.getWritableDatabase();
    int deletedRows;

    switch (uriMatcher.match(uri)) {
        case BOOK_DIR:
            deletedRows = db.delete(TABLE_NAME, selection, selectionArgs);
            break;
        case BOOK_ITEM:
            String bookId = uri.getPathSegments().get(1);
            deletedRows = db.delete(TABLE_NAME, "id=?", new String[]{bookId});
            break;
        default:
            throw new IllegalArgumentException("Unknown URI: " + uri);
    }

    if (deletedRows > 0 && getContext() != null) {
        getContext().getContentResolver().notifyChange(uri, null);
    }
    return deletedRows;
}
```

### 3.8 ③ getType —— 返回 MIME 类型

> MIME 格式：`vnd.android.cursor.{dir|item}/vnd.<authority>.<path>`
> - `dir` = directory，一组记录（表级 URI）
> - `item` = 一条记录（单条 URI）

```java
@Override
public String getType(@NonNull Uri uri) {
    switch (uriMatcher.match(uri)) {
        case BOOK_DIR:
            return "vnd.android.cursor.dir/vnd.com.and01.book";
        case BOOK_ITEM:
            return "vnd.android.cursor.item/vnd.com.and01.book";
        default:
            return null;
    }
}
```

### 3.9 6 个方法的整体调用关系图

```
ContentResolver 调用                        ContentProvider 响应
═════════════════                           ═════════════════

resolver.query(uri, ...)        ──────────▶  query(uri, ...)
resolver.insert(uri, values)    ──────────▶  insert(uri, values)     ──┐
resolver.update(uri, values,.) ──────────▶  update(uri, values,.)      ├─ 内部
resolver.delete(uri, ..)       ──────────▶  delete(uri, ..)            │   调
resolver.getType(uri)          ──────────▶  getType(uri)              │   SQLite
                                                                       │   API
（Provider 首次被访问时自动触发）──────────▶  onCreate()  ────────────┘
```

---

## 四、底层原理揭秘

> 前两章你已经知道 "怎么调" 和 "怎么实现" 了。
> 这一章我们看看 **底层发生了什么** —— 为什么 Client 和 Server 不在同一个进程也能通信？
> 为什么 onCreate() 不是 App 启动时就执行？

### 4.1 整体架构 —— C/S 模型 + Binder IPC + AMS

```
┌────────────────────────────────────────────────────────────────────────────┐
│                        Android 系统层                                       │
│                                                                            │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                  ActivityManagerService (AMS)                        │  │
│  │   · 安装时扫描 AndroidManifest.xml，注册所有 <provider> 到系统        │  │
│  │   · 记录 authority → Provider 的映射表                               │  │
│  │   · 负责 Provider 的启动、绑定、生命周期管理                            │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                     │                                      │
│                                     │ Binder 驱动                           │
│                                     ▼                                      │
│  ┌─────────────────────────┐     ┌──────────────────────────────┐          │
│  │     Client 进程          │     │       Server 进程            │          │
│  │   (调用方 App)           │     │   (数据提供方 App)            │          │
│  │                         │     │                              │          │
│  │  ContentResolver        │     │  ContentProvider (你的实现)  │          │
│  │  ┌───────────────────┐  │     │  ┌───────────────────────┐  │          │
│  │  │  resolver.query() │  │     │  │  query(uri,...)       │  │          │
│  │  │  resolver.insert()│──┼─────┼─▶│  insert(uri,values)   │  │          │
│  │  │  resolver.update()│  │     │  │  update(uri,values,..)│  │          │
│  │  │  resolver.delete()│  │     │  │  delete(uri,...)      │  │          │
│  │  └─────────┬─────────┘  │     │  └──────────┬────────────┘  │          │
│  │            │              │     │             │               │          │
│  │            ▼              │     │             ▼               │          │
│  │  ContentProviderProxy    │     │  你的 SQLiteOpenHelper      │          │
│  │  (Binder 代理对象)        │     │  (真正操作数据库)            │          │
│  └─────────────────────────┘     └──────────────────────────────┘          │
│                                                                            │
│  ⚠️ 关键点：即使 Client 和 Server 在【同一个进程】，                         │
│     ContentResolver 和 ContentProvider 之间依然走 Binder 通信！             │
│     这是 Android 的统一设计，保证了 API 的一致性。                           │
└────────────────────────────────────────────────────────────────────────────┘
```

### 4.2 Authority 查找过程

当你调用 `resolver.query(Uri.parse("content://com.and01.book.provider/book"))` 时，第一步发生的就是"找到谁来处理这个 URI"：

```
① ContentResolver 从 URI 中提取 authority = "com.and01.book.provider"
② 向 AMS 查询："哪个 Provider 注册了这个 authority？"
③ AMS 查 Manifest 注册表，找到 BookProvider
   ┌──────────────────────────────────────────────┐
   │  AMS 内部维护的 Provider 注册表：              │
   │                                               │
   │  authority                    →  Provider类   │
   │  ─────────────────────────────────────────   │
   │  com.and01.book.provider      → BookProvider  │
   │  com.android.contacts         → ContactsProvider│
   │  com.android.media            → MediaStore    │
   │  ...                                          │
   └──────────────────────────────────────────────┘
④ AMS 返回 BookProvider 的 Binder 代理对象（ContentProviderProxy）
⑤ ContentResolver 通过代理对象发起 Binder 调用
```

### 4.3 Provider 启动时机 —— 懒加载

**ContentProvider 不会随 App 启动自动运行！** 它的 `onCreate()` 只有在第一次被访问时才会被触发：

| 触发条件 | 说明 |
|---|---|
| **第一次有 Client 访问** | `resolver.query/insert/update/delete/getType` 任一调用 |
| **系统启动时（少数）** | 某些系统 Provider 配置了 `android:initOrder` |
| **同进程调用也算** | Activity 和 Provider 在同一个 App，第一次 resolver 调用也会触发 |

```
时间线：
──────────────────────────────────────────────────────────────▶

App 启动
  │
  ├─ Application.onCreate()          ← 先执行
  ├─ Activity.onCreate()             ← 再执行
  │
  │  ... 用户点了查询按钮 ...
  │
  ├─ resolver.query() 被调用
  │      │
  │      ▼
  ├─ BookProvider.onCreate()         ← ⭐ 此时才执行！
  │  （BookDbHelper.getWritableDatabase() → 建库建表 + 预置数据）
  │
  ├─ BookProvider.query()            ← 然后处理实际请求
  │
  └─ 返回结果

⚠️ 这意味着：如果 ContentProvider.onCreate() 里做了耗时操作，
   会阻塞第一次调用它的那个线程（通常是主线程），导致 ANR！
   所以 onCreate() 里只能做轻量初始化。
```

### 4.4 一次 query 的完整调用链

现在你已经看过 Client 和 Server 两端的代码了，我们把一次调用的 9 层展开：

```
BookProviderActivity 主线程
  │
  │ ① resolver.query(uri, null, null, null, null)
  │    │
  │    ▼
  │ ② ContentResolver（抽象类）
  │    调用 acquireProvider(uri.getAuthority())
  │    │
  │    ▼
  │ ③ ContentResolver.acquireProvider()
  │    查缓存 → 没有 → 向 AMS 请求
  │    │
  │    ▼ Binder 跨进程
  │ ④ AMS.getContentProviderExternal(authority)
  │    检查 Provider 是否已启动
  │    ├─ 未启动 → 创建 Provider 实例 → 调 onCreate()
  │    └─ 已启动 → 直接返回
  │    │
  │    ▼ Binder 跨进程返回
  │ ⑤ ContentProviderProxy.query(...)  ← Binder 代理对象
  │    把参数写入 Parcel（序列化）
  │    通过 Binder 驱动发送给 Server 进程
  │    │
  │    ▼ Binder 驱动
  │ ⑥ BookProviderStub（Server 侧的 Binder Stub）
  │    从 Parcel 读取参数（反序列化）
  │    调用真正的 BookProvider.query()
  │    │
  │    ▼
  │ ⑦ BookProvider.query(uri, projection, selection, selectionArgs, sortOrder)
  │    uriMatcher.match(uri) → BOOK_DIR
  │    db.query(...) → SQLite 真正执行 SELECT
  │    返回 Cursor
  │    │
  │    ▼ Cursor 也是跨进程传输的（CursorWindow 机制）
  │ ⑧ ContentResolver 收到 Cursor
  │    包装成 MatrixCursor 或 BulkCursorWrapper
  │    │
  │    ▼
  │ ⑨ BookProviderActivity 拿到 Cursor，遍历显示
```

**性能注意点：** query 走 Binder 通信 + Cursor 跨进程传输，大数据量时会明显变慢。这也是为什么系统建议配合 `CursorLoader`（异步加载）使用。

### 4.5 数据变化通知机制 —— Observer 模式

Provider 内置了一套 **发布-订阅** 机制，让数据变化时 Client 能自动感知：

```
┌───────────────────────────────────────────────────────────────┐
│  发布-订阅流程                                                 │
│                                                               │
│  订阅方（Client）                        发布方（Server）     │
│  ─────────────────                      ─────────────────     │
│                                                               │
│  ① 注册观察者：                                               │
│     resolver.registerContentObserver(                         │
│         BOOK_DIR_URI,      ← 监听哪个 URI                     │
│         true,              ← 是否监听子路径（/book/*）          │
│         contentObserver    ← 回调对象                          │
│     )                                                         │
│                                                               │
│  ② Client 做 CRUD（或其他 App 改了数据）                        │
│                                                               │
│                                          ③ Provider 中：      │
│                                             insert() /        │
│                                             update() /        │
│                                             delete()          │
│                                             执行完后调用      │
│                                             notifyChange()    │
│                                                   │           │
│                                                   ▼           │
│  ④ ContentObserver.onChange() 被回调                           │
│     （通常自动触发重新 query，刷新 UI）                         │
│                                                               │
└───────────────────────────────────────────────────────────────┘
```

**BookProvider 中的关键代码（再回顾一次）：**

```java
// insert() / update() / delete() 末尾 —— 发布通知
getContext().getContentResolver().notifyChange(returnUri, null);

// query() 中 —— 让 Cursor 自动响应通知
cursor.setNotificationUri(getContext().getContentResolver(), uri);
```

### 4.6 CursorLoader —— 实际项目推荐做法

手动 Observer 模式有一个问题：要手动管理线程、手动注册/反注册观察者、手动处理配置变更。`CursorLoader` 把这些全自动化了：

```
传统手动做法（本项目教学用）：
  Activity 主线程 resolver.query() → 大数据会卡 UI
  手动 registerContentObserver → 手动 unregister
  手动管理 Cursor 生命周期 → 容易泄漏

CursorLoader（推荐做法）：
  ┌─────────────────────────────────────────────────┐
  │  ① query 在后台线程执行（不卡 UI）                │
  │  ② 自动注册 ContentObserver                      │
  │  ③ Provider.notifyChange() 触发后自动重新 query   │
  │  ④ Activity 销毁时自动清理资源                     │
  └─────────────────────────────────────────────────┘
```

### 4.7 Provider 的生命周期

```
Provider vs Activity 生命周期对比：

  Activity:  onCreate → onStart → onResume → [运行] → onPause → onStop → onDestroy

  Provider:  ────────────── onCreate ────────────── [一直存活] ─── shutdown()
             （首次访问时）                             （系统关闭时）

  Provider 的特点：
  · onCreate() 只在【第一次被访问】时调用一次
  · 之后一直存活，缓存数据库连接等资源
  · 没有 onDestroy，系统销毁进程时直接回收
  · 生命周期比 Application 还长（理论上）
```

### 4.8 跨进程 vs 同进程

| 对比项 | 跨进程调用 | 同进程调用 |
|---|---|---|
| 场景 | App A 访问 App B 的 Provider | Activity 和 Provider 在同一个 App |
| 通信方式 | **Binder IPC**（必须） | **也是 Binder IPC**（Android 统一设计） |
| 数据拷贝 | 需要序列化/反序列化 | 同进程但仍走 Binder 代理 |
| 性能 | 较慢（有 IPC 开销） | 较快但非零开销 |
| 代码区别 | Client 端代码完全一样 | Client 端代码完全一样 |

> **设计哲学：** Android 故意让同进程和跨进程走同一套 API，
> 这样你写的 Client 代码不需要因为 Provider 在不在同一个进程而改变。
> 如果你想让同进程调用绕过 Binder，可以用 `ContentProviderClient`，
> 但一般不需要，Binder 的开销在同进程中已经很小了。

---

## 五、权限与安全机制

> ContentProvider 是对外暴露数据的入口，**必须有权限控制**。
> 权限完全在 AndroidManifest.xml 的 `<provider>` 标签上声明，
> AMS 在每次 resolver 调用时都会拦截检查。

### 5.1 核心四档控制属性

```xml
<provider
    android:name=".chapter06.BookProvider"
    android:authorities="com.and01.book.provider"
    android:exported="true"              <!-- ① 基础开关 -->
    android:readPermission="..."         <!-- ② 读权限（query / getType） -->
    android:writePermission="..."        <!-- ③ 写权限（insert / update / delete） -->
    android:permission="..."             <!-- ③' 读写统一权限（优先级低于 read/write） -->
    android:grantUriPermissions="true" /> <!-- ④ 临时授权开关 -->
```

### 5.2 exported × permission 效果矩阵

| exported | 设了 permission？ | 效果 |
|---|---|---|
| `false` | 无所谓 | **只有本 App 能访问**，其他 App 调 resolver 直接抛 `SecurityException` |
| `true` | **没设** | ⚠️ **所有 App 都能访问** —— 本项目教学 demo 用了这种，**生产环境绝对禁止** |
| `true` | **设了** | Client 必须持有对应权限才能访问（AMS 拦截） |

### 5.3 权限保护级别

| protectionLevel | 说明 | Client 需要做什么 |
|---|---|---|
| `normal` | 默认低风险 | Manifest 里 `<uses-permission>` 声明一下，自动获得 |
| `dangerous` | 敏感数据 | Manifest 声明 + **运行时弹框请求**（和通讯录/位置权限一样） |
| `signature` | 同签名才能用 | 无需运行时请求，签名自动匹配 |
| `privileged` | 预装系统应用才能用 | 系统特权应用才能访问 |

### 5.4 实际项目的权限声明方式

```xml
<!-- 第一步：在 Provider 所在 App 定义自定义权限 -->
<manifest>
    <permission
        android:name="com.and01.book.READ"
        android:protectionLevel="normal" />

    <permission
        android:name="com.and01.book.WRITE"
        android:protectionLevel="dangerous" />

    <!-- 第二步：把权限绑到 Provider 上 -->
    <provider
        android:name=".chapter06.BookProvider"
        android:authorities="com.and01.book.provider"
        android:exported="true"
        android:readPermission="com.and01.book.READ"
        android:writePermission="com.and01.book.WRITE" />
</manifest>
```

### 5.5 Client 端怎么获取权限

```java
// Client App 中，dangerous 级别写权限要运行时请求
if (ContextCompat.checkSelfPermission(this, "com.and01.book.WRITE")
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(this,
            new String[]{"com.and01.book.WRITE"}, REQ_CODE);
} else {
    getContentResolver().insert(BOOK_DIR_URI, values);
}
```

### 5.6 临时授权 —— 跨 App 传数据的核心机制

如果不想让对方 App 永久持有权限（不想在它 Manifest 里声明），用 **Intent 临时授权**：

```xml
<!-- Provider 端允许临时授权 -->
<provider
    android:name=".FileProvider"
    android:grantUriPermissions="true"
    android:authorities="com.and01.file.provider"
    ... />
```

```java
// 发送方 App
Intent intent = new Intent(Intent.ACTION_VIEW);
intent.setData(contentUri);                              // content://...
intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // ⭐ 核心一行
startActivity(intent);
// → 接收方 App 瞬间获得这个 URI 的只读权限
// → 用完自动回收，不会留在它身上
```

**日常开发中这些场景全靠临时授权：**
- 相机拍照 → FileProvider 把照片 URI 传给相机
- 系统相册选择照片 → 返回 `content://media/...`
- 分享文件给微信/QQ
- 下载管理器打开下载的文件

### 5.7 权限拦截流程图

```
Client App 调 resolver.query(content://com.and01.book.provider/book)
  │
  ▼
AMS 拦截检查（每次 resolver 调用都会走）
  │
  ├─ Provider exported=false ？
  │     └─ 是 → 抛 SecurityException ❌
  │
  ├─ Client 持有 readPermission ？
  │     └─ 否 → 抛 SecurityException ❌
  │     └─ 是 → 继续 ↓
  │
  ├─ 或者是通过 Intent 临时授权的 URI ？
  │     └─ 是 → 继续 ↓
  │
  ▼
调用 Provider.query() ✅
```

### 5.8 本项目当前权限配置

```xml
<provider
    android:name=".chapter06.BookProvider"
    android:authorities="com.and01.book.provider"
    android:exported="true" />
<!-- ⚠️ 没有写 readPermission / writePermission -->
<!-- 结果：任何 App 只要知道 URI 就能读写我们的图书数据 -->
<!-- 这是教学 demo 的简化写法，生产环境绝对不能这样写！ -->
```

---

## 六、完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│   BookProviderActivity（Client） → BookProvider（Server） 完整调用链     │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ① App 启动 → BookProvider.onCreate()                                  │
│     ┌─────────────────────────────────────────────────────────────┐   │
│     │  BookDbHelper.create book.db + book 表                      │   │
│     │  INSERT 3 本示例图书 → 预置数据                              │   │
│     └─────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ② BookProviderActivity                                                │
│     ┌─────────────────────────────────────────────────────────────┐   │
│     │  ContentResolver resolver = getContentResolver();            │   │
│     │                                                              │   │
│     │  ┌──────────────────┬─────────────────────────────────┐    │   │
│     │  │ ContentResolver  │  BookProvider 方法                │    │   │
│     │  ├──────────────────┼─────────────────────────────────┤    │   │
│     │  │ query()          │ → query()     (SELECT)          │    │   │
│     │  │ insert()         │ → insert()    (INSERT)          │    │   │
│     │  │ update()         │ → update()    (UPDATE)          │    │   │
│     │  │ delete()         │ → delete()     (DELETE)          │    │   │
│     │  │ getType()        │ → getType()    (返回 MIME)       │    │   │
│     │  │ (自动触发)       │ → onCreate()  (数据库初始化)     │    │   │
│     │  └──────────────────┴─────────────────────────────────┘    │   │
│     │                                                              │   │
│     │  底层通信：ContentResolver → Binder IPC → ContentProvider   │   │
│     └─────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  数据库结构：                                                           │
│  ┌─────┬──────────────────┬─────────┬──────────┐                        │
│  │ id  │ name             │ author  │ price    │                        │
│  ├─────┼──────────────────┼─────────┼──────────┤                        │
│  │  1  │ Android 第一行    │ 郭霖    │ 79.00    │                        │
│  │  2  │ Android 开发艺术  │ 任玉刚   │ 89.00    │                        │
│  │  3  │ 疯狂 Android 讲义 │ 李刚    │ 69.00    │                        │
│  └─────┴──────────────────┴─────────┴──────────┘                        │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 七、核心要点速查表

| 要点 | 说明 |
|---|---|
| ContentProvider 是四大组件 | 跨应用数据共享的标准方式 |
| Client 用 ContentResolver | 不能直接实例化 Provider |
| Server 继承 ContentProvider | 实现 6 个方法 |
| URI 定位数据 | `content://authority/path/id` |
| UriMatcher 匹配 | 用 `#` 匹配数字，`*` 匹配任意字符 |
| Authority 全局唯一 | 一般用「包名 + .provider」命名 |
| onCreate 懒加载 | 首次被访问时才执行，不是 App 启动时 |
| Binder IPC 通信 | 同进程跨进程统一走 Binder |
| notifyChange 通知变化 | 数据改了要调，让观察者知道 |
| setNotificationUri | 让 Cursor 自动响应 notifyChange |
| insert 只能用表级 URI | 不能用带 id 的 URI 做 insert |
| update/delete 两种定位 | URI 带 id（单条）或 selection（批量） |
| MIME 类型格式 | `vnd.android.cursor.dir/item/vnd.<authority>.<path>` |
| exported + permission | 双重开关控制外部访问权限 |
| grantUriPermissions | Intent 临时授权，跨 App 传文件的核心 |

---

## 八、chapter06 文件一览

| 文件 | 主题 |
|---|---|
| BookProvider.java | 自定义 ContentProvider（6 个核心方法 + 预置数据） |
| BookProviderActivity.java | Client 端通过 ContentResolver 演示完整 CRUD |
| ContentProviderNotes.md | 本文档 |
| activity_book_provider.xml | BookProviderActivity 的布局文件 |