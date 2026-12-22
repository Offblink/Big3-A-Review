# ContentProvider 与网络

> 篇目 6/8 · 上一篇：[广播与 Service](04-广播与Service.md) · 下一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
> 范围：ContentProvider 定位、C/S 模型、URI/authority/UriMatcher、六个方法、ContentResolver；课程第 07 章网络编程与第 06 章 XML 解析（非本次命题清单重点，附代码落点）。覆盖导言：单选 10、多选 8、填空 9、判断 8。

---

## 1. ContentProvider（内容提供者）

**考点**：单选 10、多选 8、填空 9、判断 8。

### 1.1 定位与 C/S 模型

- ContentProvider 是 Android 四大组件之一，**用于跨应用共享结构化数据**，是四大组件中**唯一的数据出入口**。
- **C/S 模型**：
  - **Server 端 = ContentProvider**：自己继承 `ContentProvider`，实现数据暴露（内部通常用 SQLite 存储，如 `BookProvider` + `BookDbHelper`）；
  - **Client 端 = ContentResolver**：通过 `getContentResolver()` 获得，调用 `query/insert/update/delete/getType` 访问 Provider；
  - 底层通过 **Binder IPC** 通信（即使 Provider 与 Activity 在同一进程也走 Binder 流程）。
- 应用场景：跨 App 共享数据（通讯录、短信、相册等系统 Provider）、封装内部数据库只暴露标准接口、配合 CursorLoader/ContentObserver 自动刷新。

### 1.2 统一访问入口：ContentResolver

**单选 10 答案**：**ContentResolver**（通过 `getContentResolver()` 获取）。

| Client（ContentResolver）调用 | Server（ContentProvider）对应方法 | SQL 对应 | 返回值 |
|---|---|---|---|
| `resolver.query(...)` | `query(...)` | SELECT | `Cursor`（用完必须 close） |
| `resolver.insert(...)` | `insert(...)` | INSERT | 新记录的完整 `Uri`（如 `content://.../book/5`） |
| `resolver.update(...)` | `update(...)` | UPDATE | 受影响行数 `int` |
| `resolver.delete(...)` | `delete(...)` | DELETE | 删除行数 `int` |
| `resolver.getType(...)` | `getType(...)` | — | MIME 类型字符串 |
| （首次访问自动触发） | `onCreate()` | CREATE TABLE | `boolean` |

**代码落点 1：Client 端通过 ContentResolver.query 查询**

源码：[`BookProviderActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProviderActivity.java#L104-L135>)　**L104–L135**

```java
    private void queryAllBooks() {
        // getContentResolver() 返回当前进程的 ContentResolver 实例
        ContentResolver resolver = getContentResolver(); // 获取当前进程的 ContentResolver 实例

        // 调用 query → 底层触发 BookProvider.query()
        // Cursor 是结果集的游标，需要遍历才能逐行取出数据
        Cursor cursor = resolver.query(BOOK_DIR_URI, null, null, null, null);

        StringBuilder sb = new StringBuilder("📚 图书列表（ContentResolver.query）：\n\n");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                // 通过列名获取索引，再根据列类型取出值
                // getColumnIndexOrThrow: 找不到列名时抛异常（开发期用这个，方便排查）
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));

                sb.append("ID:").append(id)
                        .append(" | 《").append(name).append("》")
                        .append(" 作者:").append(author)
                        .append(" 价格:¥").append(price).append("\n");
            }
            sb.append("\n共 ").append(cursor.getCount()).append(" 条记录");

            // ⚠️ Cursor 使用完必须 close()，否则会造成内存泄漏
            cursor.close();
        } else {
            sb.append("（无数据）");
        }
        tvResult.setText(sb.toString());
    }
```

**代码落点 2：Client 端 insert / update / delete**

源码：[`BookProviderActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProviderActivity.java#L155-L173>)　**L155–L173**

```java
        // ContentValues 是键值对容器，key = 列名，value = 列值
        // 和 SQLite 的 ContentValues 用法完全一样
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("author", author);
        values.put("price", Double.parseDouble(priceStr));

        // 调用 insert → BookProvider.insert() 被触发
        // 返回的 Uri 包含新记录的 id：content://com.and01.book.provider/book/新ID
        Uri resultUri = getContentResolver().insert(BOOK_DIR_URI, values);
        if (resultUri != null) {
            Toast.makeText(this, "✅ 插入成功：" + resultUri, Toast.LENGTH_SHORT).show();
            // 插入成功后重新查询，刷新列表显示
            queryAllBooks();
            resetInput();
        } else {
            Toast.makeText(this, "❌ 插入失败", Toast.LENGTH_SHORT).show();
        }
    }
```

源码：[`BookProviderActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProviderActivity.java#L208-L216>)　**L208–L216**

```java
        // 构造单条记录的 URI：content://.../book/3
        Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + idStr);

        // 调用 update → BookProvider.update() 被触发
        // 返回值 = 影响的行数（0 表示没有匹配的记录）
        int rows = getContentResolver().update(itemUri, values, null, null);
        Toast.makeText(this, rows > 0 ? "✅ 更新成功，影响 " + rows + " 行" : "❌ 未找到该 ID 的图书", Toast.LENGTH_SHORT).show();
        queryAllBooks();
```

源码：[`BookProviderActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProviderActivity.java#L225-L238>)　**L225–L238**

```java
    private void deleteBook() {
        String idStr = etId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "⚠️ 请先输入要删除的图书 ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + idStr);

        // 调用 delete → BookProvider.delete() 被触发
        int rows = getContentResolver().delete(itemUri, null, null);
        Toast.makeText(this, rows > 0 ? "✅ 删除成功，影响 " + rows + " 行" : "❌ 未找到该 ID 的图书", Toast.LENGTH_SHORT).show();
        queryAllBooks();
    }
```

### 1.3 URI、授权标志与 UriMatcher

**判断 8 / 填空 9 / 多选 8**：

- **URI 格式**：`content://<authority>/<path>/<id>`，例如 `content://com.and01.book.provider/book`（整表）、`content://com.and01.book.provider/book/1`（单条）。
- **authority（授权标志/授权名）**：Provider 的唯一标识，**在整个系统中必须唯一**（判断 8：是，必须唯一，否则安装冲突/找不到 Provider）；通常用“包名 + `.provider`”命名。在 `AndroidManifest.xml` 的 `<provider android:authorities="...">` 中注册。
- **UriMatcher**（填空 9 答案：**`UriMatcher`**）：在 Provider 端把 URI 匹配成整数匹配码，从而区分“整表操作”和“单条操作”。
  - `new UriMatcher(UriMatcher.NO_MATCH)`；静态块 `addURI(AUTHORITY, "book", BOOK_DIR)`、`addURI(AUTHORITY, "book/#", BOOK_ITEM)`；
  - `#` 通配符只匹配数字，`*` 匹配任意字符串；
  - `uriMatcher.match(uri)` + `switch`，**default 分支抛 `IllegalArgumentException`**（`getType` 例外，未知 URI 返回 `null`）。
- **自定义 ContentProvider 必须实现的方法（多选 8）**：
  - 抽象方法（框架强制）：**`onCreate()`、`query()`、`insert()`、`update()`、`delete()`**；
  - 课程六方法口径还包括 **`getType(Uri)`**（返回 MIME 类型；框架中非抽象，默认返回 null，但实际自定义 Provider 通常必须实现）。
  - 结论：若多选选项是 `onCreate/query/insert/update/delete/getType`，**尽量全选**；若必须区分“抽象必须”，前 5 个是 `abstract`，`getType` 是课程要求/标准实现项。

**代码落点 3：authority、URI 与 UriMatcher 静态注册**

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L51-L82>)　**L51–L82**

```java
    // authority = Provider 的唯一标识，全局不能重复
    // 格式约定：一般用 "包名 + .provider"
    public static final String AUTHORITY = "com.and01.book.provider";

    // 数据库中的表名
    private static final String TABLE_NAME = "book";

    // 表级 URI（常量）：content://com.and01.book.provider/book
    // 暴露给 Client 端（如 BookProviderActivity）使用
    public static final Uri BOOK_DIR_URI = Uri.parse("content://" + AUTHORITY + "/book"); // 表级 URI，用于查询全部、插入

    // ──────────────────── UriMatcher 匹配码 ────────────────────

    // BOOK_DIR  ：匹配 /book       → 整表操作（查询全部、插入）
    // BOOK_ITEM ：匹配 /book/#     → 单条操作（查询单条、更新、删除）
    //   # = 通配符，只能匹配数字；* = 通配符，匹配任意字符串
    private static final int BOOK_DIR = 0;// 整表操作（查询全部、插入）
    private static final int BOOK_ITEM = 1;// 单条操作（查询单条、更新、删除）

    // UriMatcher 负责把 URI 匹配成上述的 int 常量，方便 switch 判断
    // UriMatcher.NO_MATCH = 默认值（-1），表示没匹配上
    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    // 静态代码块：类加载时只执行一次，提前注册好 URI 匹配规则
    static {
        // 表级匹配：content://com.and01.book.provider/book       → BOOK_DIR
        uriMatcher.addURI(AUTHORITY, "book", BOOK_DIR);
        // 单条匹配：content://com.and01.book.provider/book/数字 → BOOK_ITEM
        uriMatcher.addURI(AUTHORITY, "book/#", BOOK_ITEM);
    }
```

**代码落点 4：Provider 端六个核心方法**

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L95-L130>)　**L95–L130**（onCreate）

```java
    @Override
    public boolean onCreate() { //当前Provider创建时调用，初始化数据库 只执行一次
        dbHelper = new BookDbHelper(getContext());
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 查询一下表中是否已有数据，没有才预置
        // 目的：用户卸载重装后有初始数据；正常使用时不会重复插入
        Cursor c = db.query(TABLE_NAME, null, null, null, null, null, null);
        if (c.getCount() == 0) {
            ContentValues v = new ContentValues();

            v.put("name", "Android 第一行代码");
            v.put("author", "郭霖");
            v.put("price", 79.00);
            db.insert(TABLE_NAME, null, v);
```

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L145-L178>)　**L145–L178**（query）

```java
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, //访问的地址，根据地址判断是查询全部表还是单条记录
                        @Nullable String[] projection,
                        @Nullable String selection,
                        @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase(); // 查询用只读库
        Cursor cursor;

        // 根据 UriMatcher 的匹配结果，决定是查整表还是单条
        switch (uriMatcher.match(uri)) { //此时调用使用的地址 content://com.and01.book.provider/book
            case BOOK_DIR:
                // 整表查询：SELECT * FROM book [WHERE ...] [ORDER BY ...]
                cursor = db.query(TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case BOOK_ITEM:
                // 单条查询：SELECT * FROM book WHERE id = ?
                // getPathSegments() 把 URI 路径拆成数组，[0]="book", [1]="数字id"
                String bookId = uri.getPathSegments().get(1);
                cursor = db.query(TABLE_NAME, projection, "id=?", new String[]{bookId}, null, null, sortOrder);
                break;
            default:
                // 既不是 /book 也不是 /book/# → 非法 URI
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // ⭐ 通知 Cursor 监听这个 URI 的数据变化
        // 如果调用方注册了 ContentObserver，数据变了 Cursor 会自动刷新
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }
```

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L186-L209>)　**L186–L209**（insert）

```java
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // insert 只能接受 /book 这种表级 URI，不接受 /book/1
        if (uriMatcher.match(uri) != BOOK_DIR) {
            throw new IllegalArgumentException("Only support dir URI for insert");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase(); // 写入操作要用可写库

        // 调用 SQLite API 执行真正的插入，返回新记录的 id
        long newId = db.insert(TABLE_NAME, null, values);

        // ContentUris.withAppendedId() 把 id 追加到 URI 末尾
        // 例如：content://.../book + 5 → content://.../book/5
        Uri returnUri = ContentUris.withAppendedId(uri, newId); // 生成新记录的 URI  回显给调用方

        // ⭐ notifyChange — 通知所有监听这个 URI 的观察者：数据变了！
        // 典型场景：Activity 用 CursorLoader 自动刷新列表
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(returnUri, null);
        }
        return returnUri;
    }
```

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L218-L245>)　**L218–L245**（update）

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
                // 整表级更新：UPDATE book SET ... WHERE selection
                updatedRows = db.update(TABLE_NAME, values, selection, selectionArgs);
                break;
            case BOOK_ITEM:
                // 单条更新：UPDATE book SET ... WHERE id = ?
                String bookId = uri.getPathSegments().get(1);
                updatedRows = db.update(TABLE_NAME, values, "id=?", new String[]{bookId});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // 只有真正更新到了行，才通知观察者
        if (updatedRows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return updatedRows;
    }
```

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L254-L280>)　**L254–L280**（delete）

```java
    @Override
    public int delete(@NonNull Uri uri,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deletedRows;

        switch (uriMatcher.match(uri)) {
            case BOOK_DIR:
                // 整表级删除：DELETE FROM book WHERE selection
                deletedRows = db.delete(TABLE_NAME, selection, selectionArgs);
                break;
            case BOOK_ITEM:
                // 单条删除：DELETE FROM book WHERE id = ?
                String bookId = uri.getPathSegments().get(1);
                deletedRows = db.delete(TABLE_NAME, "id=?", new String[]{bookId});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // 删除成功才通知
        if (deletedRows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return deletedRows;
    }
```

源码：[`BookProvider.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter06/BookProvider.java#L293-L306>)　**L293–L306**（getType）

```java
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case BOOK_DIR:
                // dir = directory，表示一组记录 /book
                return "vnd.android.cursor.dir/vnd.com.and01.book";
            case BOOK_ITEM:
                // item = 单条记录 /book/1
                return "vnd.android.cursor.item/vnd.com.and01.book";
            default:
                return null;
        }
    }
```

**代码落点 5：Manifest 注册 Provider（authority）**

源码：[`AndroidManifest.xml`](<../课堂/android/08/unpacked/And01/app/src/main/AndroidManifest.xml#L119-L121>)　**L119–L121**

```xml
        <!--建立一个后台的内容提供者，用于提供数据给其他应用访问-->
        <provider android:name=".chapter06.BookProvider" android:authorities="com.and01.book.provider" android:exported="true" />
        <activity android:name=".chapter06.PhotoProviderActivity" android:exported="false" />
```

**补充：变化通知与生命周期**

- Provider 的 `insert/update/delete` 成功后调用 `getContentResolver().notifyChange(uri, null)` 通知观察者；`query` 返回的 Cursor 调用 `setNotificationUri(...)` 绑定 URI；客户端可用 `ContentObserver`/`CursorLoader` 自动刷新。
- `onCreate()` 只在 Provider **第一次被访问**时调用一次（懒加载），不是 App 启动时立即调用；Provider 生命周期比 Activity 长，没有 `onDestroy`（系统回收进程时结束）。
- `ContentResolver` 的 `query` 返回 `Cursor`，用完必须 `close()`；`insert` 返回的是带新 id 的 URI（如 `content://.../book/5`）。

---

## 2. 网络编程（课程第 07 章，附加）

本次录音未把网络列为命题，但课件与代码在 `And01/chapter07`，作为 Android 必备知识掌握：

- **三大前置条件（缺一不可）**：
  1. `AndroidManifest.xml` 声明 `<uses-permission android:name="android.permission.INTERNET" />`（否则 `SecurityException`）；
  2. Android 9+ 访问明文 `http://` 要 `android:usesCleartextTraffic="true"`（或 `networkSecurityConfig`）；
  3. 网络请求必须在**子线程**（否则 `NetworkOnMainThreadException`），回到主线程用 `Handler(Looper.getMainLooper()).post(...)` 或 `runOnUiThread(...)`。
- `HttpURLConnection` 步骤：`new URL(url)` → `openConnection()` → `setRequestMethod("GET"/"POST")` → 设超时/请求头（POST 要 `setDoOutput(true)`、`Content-Type`）→ `getResponseCode()` 真正发起请求 → 读 `getInputStream()`/`getErrorStream()` → `disconnect()`。
- GET 参数用 `URLEncoder.encode(value, "UTF-8")` 拼接查询串；POST 把 JSON 写进 `getOutputStream()`；解析 JSON 可用 Gson。
- Glide 加载图片：`Glide.with(context).load(url).into(imageView)`。

**代码落点 1：网络请求必须子线程 + Handler 切主线程**

源码：[`HttpUrlActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter07/HttpUrlActivity.java#L52-L55>)　**L52–L55**

```java
 * ⚠️ 网络编程的三大前置条件（缺一不可）：
 *   a. AndroidManifest 加 INTERNET 权限
 *   b. Android 9+ 必须设置 usesCleartextTraffic="true"（允许明文 HTTP）
 *   c. 网络请求必须放在子线程（否则 NetworkOnMainThreadException）
```

源码：[`HttpUrlActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter07/HttpUrlActivity.java#L110-L139>)　**L110–L139**

```java
        btnGetExt.setOnClickListener(v -> {
            tvResult.setText("⏳ GET 请求外网中...");
            tableResult.removeAllViews();
            // 🔴 new Thread() 必须开子线程！网络请求不能在主线程执行！
            //    Android 4.0 之后主线程联网直接抛 NetworkOnMainThreadException
            //    主线程被阻塞 5 秒以上 → ANR 弹窗（App 无响应）
            new Thread(this::doHttpGetExternal).start();
        });
```

**代码落点 2：Manifest 网络权限与明文配置**

源码：[`AndroidManifest.xml`](<../课堂/android/08/unpacked/And01/app/src/main/AndroidManifest.xml#L5-L9>)　**L5–L9**

```xml
    <!-- ========== 网络编程核心权限（第 07 章必须） ========== -->
    <!-- ① INTERNET：允许 App 访问互联网，没有这行所有 HttpURLConnection 请求都会抛 SecurityException -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- ② ACCESS_NETWORK_STATE：允许检查网络状态（是否联网、Wi-Fi/移动数据），判断无网络时给用户友好提示 -->
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 3. XML 解析（课程第 06 章，附加）

本次命题未点出，但课件/代码在 `课堂/android/06/code/`，与第 04 章数据存储相邻，掌握对比即可：

| 方式 | 原理 | 特点 | 代码 |
|---|---|---|---|
| **DOM** | 一次性把整个 XML 读入内存成树（`DocumentBuilder`） | 可随机访问/修改，内存占用大，适合小文件 | `XmlDomActivity.java` |
| **SAX** | 事件驱动、逐行回调（`startDocument/startElement/characters/endElement/endDocument`） | 内存小、适合大文件；需自己维护状态、写法繁琐 | `XmlSaxActivity.java` |
| **PULL** | 事件驱动、主动 `next()` 拉取事件（`XmlPullParser`） | 比 SAX 简单、Android 推荐；可解析和生成（`XmlSerializer`） | `XmlPullActivity.java` |

**代码落点：SAX 事件处理（startElement / characters / endElement）**

源码：[`XmlSaxActivity.java`](<../课堂/android/06/code/XmlSaxActivity.java#L204-L257>)　**L204–L257**

```java
    public static class SaxHandler extends DefaultHandler {

        private final List<StudentBean> studentList = new ArrayList<>(); //存储解析后的学生数据
        private StudentBean currentStudent; //当前解析的学生数据 对单个元素的封装的对象
        private StringBuilder currentValue; //标记当前读取到的文本内容

        public List<StudentBean> getStudentList() {
            return studentList;
        }

        @Override
        public void startDocument() throws SAXException {
            super.startDocument();
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            super.startElement(uri, localName, qName, attributes);
            currentValue = new StringBuilder();
            if ("student".equals(qName)) {
                currentStudent = new StudentBean();
                currentStudent.id = attributes.getValue("id");
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            super.characters(ch, start, length);
            currentValue.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            super.endElement(uri, localName, qName);
            if (currentStudent != null) {
                String value = currentValue.toString().trim();
                switch (qName) {
                    case "name":
                        currentStudent.name = value;
                        break;
                    case "age":
                        currentStudent.age = value;
                        break;
                    case "major":
                        currentStudent.major = value;
                        break;
                    case "student":
                        studentList.add(currentStudent);
                        currentStudent = null;
                        break;
                }
            }
        }
    }
```

---

## 4. 易错点与命题对照

- ContentProvider 的客户端入口是 **`ContentResolver`**（`getContentResolver()`），Provider 本身是服务端；不能直接 `new BookProvider()`。
- Provider 注册的 `android:authorities` 必须**全局唯一**；URI 以 `content://` 开头。
- `query` 返回 `Cursor` 用完 close；`insert` 返回 **Uri**；`update/delete` 返回**影响行数**；`onCreate` 返回 boolean。
- `UriMatcher` 的 `#` 只匹配数字；default 分支要抛出异常（`getType` 返回 null 是例外）。
- 动态注册的 Receiver 在 `onReceive` 主线程执行，不能耗时；网络请求也在子线程。

**本文件对应题号**：单选 10；多选 8；填空 9；判断 8。（网络与 XML 为课程补充，不在本次录音命题清单。）

---

> 上一篇：[广播与 Service](04-广播与Service.md) · 下一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
