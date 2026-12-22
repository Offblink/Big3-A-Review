# 数据存储与 SQLite

> 篇目 4/8 · 上一篇：[Fragment 与页面通信](02-Fragment与页面通信.md) · 下一篇：[广播与 Service](04-广播与Service.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
> 范围：五种存储方式、SharedPreferences、内部/外部文件、SQLiteOpenHelper、ContentValues/原生 insert、Cursor 遍历。覆盖导言：单选 4/5、多选 4、填空 3/4/5/6、判断 4/5、简答 2。

---

## 0. 五种存储方式总览

**考点**：多选 4“安卓当中常用的数据存储方式包含什么？”

课件列出的存储方式：

| 存储方式 | 存储位置 | 适用场景 | 是否结构化 |
|---|---|---|---|
| **SharedPreferences** | `/data/data/<包名>/shared_prefs/`（XML 键值对） | 配置、用户偏好、记住密码等小数据 | 否 |
| **内部文件存储** | `/data/data/<包名>/files/` | 应用私有文件、敏感数据、缓存 | 否 |
| **外部文件存储** | `/sdcard/Android/data/<包名>/` 或公共目录 | 图片、文档等共享大文件 | 否 |
| **SQLite 数据库** | `/data/data/<包名>/databases/`（`.db` 单文件） | 结构化数据、增删改查、复杂查询 | 是 |
| **Room 数据库** | 仍是 SQLite 文件，ORM 封装 | 结构化数据、ORM、编译期校验 | 是 |
| **ContentProvider** | 由 Provider 暴露给其他应用 | **跨应用共享数据**（通讯录、相册等） | 取决于底层 |
| **网络存储** | 远程服务器 | 跨设备同步、云数据 | 取决于接口 |

> 答题口径：如果选项为“SharedPreferences / 文件存储 / SQLite / ContentProvider / 网络存储”，这是常见教材的 **5 种**；如果按本课程课件表，则是“SharedPreferences / 内部文件 / 外部文件 / SQLite / Room”。看到题目选项结合判断，**SharedPreferences、文件存储、SQLite、ContentProvider（/Room）都是正确项**。

---

## 1. SharedPreferences

**考点**：单选 4（写入执行顺序）、填空 3（获取 Editor）、判断 4（卸载后数据是否还在）。

### 1.1 SharedPreferences 位置与特点

- 轻量级键值对存储，底层是 **XML 文件**，保存在 `/data/data/<包名>/shared_prefs/<文件名>.xml`。
- 只适合存少量简单数据（`String`/`int`/`long`/`float`/`boolean`/`Set<String>`），不支持复杂对象（需自行转字符串/JSON）。
- 模式：`MODE_PRIVATE`（默认/推荐，仅本应用可访问）、`MODE_APPEND` 不是 SharedPreferences 模式（文件存储用）；私有模式在应用卸载时会随应用数据一起被删除。
- **判断 4 结论**：卸载应用后，SharedPreferences 保存的数据**不存在**（随应用私有目录一起清除）。

### 1.2 获取 SharedPreferences 与读取

```java
SharedPreferences pref = getSharedPreferences("login_pref", MODE_PRIVATE);
String username = pref.getString("username", "");
boolean remembered = pref.getBoolean("remember", false);
```

- `getSharedPreferences(name, mode)`：指定文件名和模式（常用 `MODE_PRIVATE`）。
- `getPreferences(mode)`：以当前 Activity 名作为默认文件名。
- 读取直接 `pref.getString(key, defValue)` / `getInt` / `getBoolean` 等。

**代码落点 1：获取 SharedPreferences 并读取回显**

源码：[`SharedPrefActivity.java`](<../课堂/android/04/code/chapter04/SharedPrefActivity.java#L47-L56>)　**L47–L56**

```java
        // 获取SharedPreferences（私有模式） 读取和保存的模式分为私有模式和共享模式
        pref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        btnLogin = findViewById(R.id.btn_login);

        // 加载保存的数据
        loadSavedData(); //判断是否已经保存过文件 ,如果有,则回显到界面
```

源码：[`SharedPrefActivity.java`](<../课堂/android/04/code/chapter04/SharedPrefActivity.java#L104-L113>)　**L104–L113**

```java
    private void loadSavedData() {
        boolean isRemembered = pref.getBoolean(KEY_REMEMBER, false);
        if (isRemembered) {
            String username = pref.getString(KEY_USERNAME, "");
            String password = pref.getString(KEY_PASSWORD, ""); //获取已经保存的信息
            etUsername.setText(username);
            etPassword.setText(password);
            cbRemember.setChecked(true);
        }
    }
```

### 1.3 写入数据的执行顺序

**单选 4 / 填空 3**——标准顺序（填空 3 答案是 **`edit()`**）：

1. `SharedPreferences pref = getSharedPreferences("login_pref", MODE_PRIVATE);` 获取 SharedPreferences 对象；
2. `SharedPreferences.Editor editor = pref.edit();` **创建/获取 Editor 对象**（填空 3）；
3. `editor.putString("username", username);` 等 `putXxx(key, value)` 写入键值对；
4. `editor.apply();`（异步提交，推荐）或 `editor.commit();`（同步提交，返回 boolean）提交修改；
5. 之后可用 `pref.getString(...)` 读回新值。

> 注意：`putXxx` 只是写入 Editor 的缓冲区，**不调用 `apply()`/`commit()` 不会真正落盘**；`apply()` 异步不阻塞 UI，`commit()` 同步等待写入结果。

**代码落点 2：获取 Editor → putXxx → apply()**

源码：[`SharedPrefActivity.java`](<../课堂/android/04/code/chapter04/SharedPrefActivity.java#L84-L90>)　**L84–L90**

```java
    private void saveCredentials(String username, String password) {
        SharedPreferences.Editor editor = pref.edit(); //开启share文件的编辑模式,用于修改文件中的信息
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password);
        editor.putBoolean(KEY_REMEMBER, true);
        editor.apply(); // apply异步提交，不阻塞UI线程  提交修改到文件中
    }
```

**代码落点 3：清除数据**

源码：[`SharedPrefActivity.java`](<../课堂/android/04/code/chapter04/SharedPrefActivity.java#L95-L99>)　**L95–L99**

```java
    private void clearCredentials() {
        SharedPreferences.Editor editor = pref.edit();
        editor.clear();
        editor.apply();
    }
```

### 1.4 `apply()` vs `commit()`

| 方法 | 返回值 | 执行方式 | 效率/场景 |
|---|---|---|---|
| `apply()` | `void` | **异步**（先写内存，后台写文件，立即返回） | 高效，**绝大多数场景推荐** |
| `commit()` | `boolean` | **同步**（阻塞等待写入文件完成） | 需要确认写入结果时用 |

---

## 2. 文件存储

**考点**：多选 4（存储方式之一）；老师简答二未直接选此文件，但属存储章必看代码。

### 2.1 内部存储（FileActivity）

- 位置：`/data/data/<包名>/files/`；仅本应用可访问；**应用卸载时清除**；不需要权限。
- 写：`FileOutputStream fos = openFileOutput("user_info.txt", MODE_PRIVATE); fos.write(bytes); fos.flush();` 最后 `fos.close()`（放 `finally`）。
- 读：`FileInputStream fis = openFileInput("user_info.txt");` 可包 `BufferedReader` / `InputStreamReader` 逐行读；`openFileInput` 读取失败/文件不存在抛 `FileNotFoundException`（IOException 子类）。
- 模式：`MODE_PRIVATE`（覆盖写，私有）、`MODE_APPEND`（追加）。
- 外部存储：`getExternalFilesDir(...)` 应用私有外部目录（Android 10+ 分区存储免权限）；公共目录需权限/MediaStore；卸载时应用私有目录清除。

**代码落点 1：内部文件写入**

源码：[`FileActivity.java`](<../课堂/android/04/code/chapter04/FileActivity.java#L103-L116>)　**L103–L116**

```java
        FileOutputStream fos = null;
        try {
            fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            fos.write(content.toString().getBytes());
            fos.flush();
            Toast.makeText(this, "保存成功！", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (fos != null) {
                try { fos.close(); } catch (IOException ignored) {}
            }
        }
```

**代码落点 2：内部文件读取**

源码：[`FileActivity.java`](<../课堂/android/04/code/chapter04/FileActivity.java#L119-L147>)　**L119–L147**

```java
    private void readFromFile() {
        FileInputStream fis = null;
        BufferedReader reader = null;
        try {
            fis = openFileInput(FILE_NAME);
            reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
```

---

## 3. SQLite 数据库

**考点**：单选 5、填空 4/5/6、判断 5、简答 2。

### 3.1 SQLite 数据库文件位置

- SQLite 是 Android 内置的轻量级关系型数据库，整个数据库是一个 `.db` 文件。
- 数据库文件保存在应用私有目录 **`/data/data/<包名>/databases/<数据库名>.db`**（判断 5：**私有目录，不是公有目录**；其他应用不能直接访问，除非通过 ContentProvider 共享或 root）。
- 应用卸载时数据库文件也随私有目录被清除。

### 3.2 SQLiteOpenHelper：创建与升级

- 自定义类继承 `SQLiteOpenHelper`，构造方法 `super(context, DB_NAME, null, DB_VERSION)`（4 个参数：上下文、数据库名、CursorFactory 通常 null、版本号）。
- 两个必须重写的方法：
  - **`onCreate(SQLiteDatabase db)`**：数据库**第一次创建**时调用（仅一次），用于建表 `db.execSQL(CREATE_TABLE)`。
  - **`onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)`**：**数据库版本号升级时**触发（填空 4），用于升级表结构（课程示例为 DROP 旧表 + 再 `onCreate(db)`，教学简化；真实项目应迁移数据）。
- 触发时机：`new StudentDbHelper(this)` **不会立刻建库**；第一次调用 `getWritableDatabase()` / `getReadableDatabase()` 时才触发 `onCreate`。版本号 `DB_VERSION` 增大后再次打开数据库触发 `onUpgrade`。
- `getWritableDatabase()` 返回可读写 `SQLiteDatabase`；`getReadableDatabase()` 返回可读（磁盘可写时通常也返回可写库）。

**代码落点 1：StudentDbHelper（onCreate / onUpgrade）**

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L185-L211>)　**L185–L211**

```java
    public static class StudentDbHelper extends SQLiteOpenHelper {
        //自定义了一个SQLiteOpenHelper的子类,用于操作数据库 重写了onCreate和onUpgrade方法

        private static final String DB_NAME = "student.db"; //后缀为.db
        private static final int DB_VERSION = 1;

        private static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS students (" +
                        "student_id TEXT PRIMARY KEY," +
                        "name TEXT NOT NULL," +
                        "age INTEGER)";

        public StudentDbHelper(android.content.Context context) { //参数为当前的容器上下文 App上下文
            super(context, DB_NAME, null, DB_VERSION); //创建一个数据库,就是一个数据文件
        }

        @Override
        public void onCreate(SQLiteDatabase db) { //db为数据库对象,用于执行SQL语句
            db.execSQL(CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS students");
            onCreate(db);
        }
    }
```

**代码落点 2：onCreate 里实例化 Helper，操作时才 getWritableDatabase**

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L43-L49>)　**L43–L49**

```java
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sqlite);

        dbHelper = new StudentDbHelper(this); //实例化SQLiteOpenHelper
```

### 3.3 获取数据库对象

```java
SQLiteDatabase db = dbHelper.getWritableDatabase(); // 写操作（insert/update/delete）
SQLiteDatabase db = dbHelper.getReadableDatabase();  // 查询
```

- 用完关闭：`db.close()`；Activity 销毁时也可 `dbHelper.close()`（源码 `onDestroy`）。

### 3.4 insert：ContentValues 与原生 SQL

**单选 5“ContentValues 怎么用” / 填空 5“insert 成功返回行号，失败返回什么” / 简答 2**：

- **`ContentValues`**：键值对容器（类似 `Map<String, Object>`），**key = 列名，value = 列值**；`values.put("name", name)` 放入数据。
- `long result = db.insert("students", null, values);`
  - 第 1 个参数：表名；第 2 个参数：`nullColumnHack`（ContentValues 为空时允许插入 NULL 的列，通常传 `null`）；第 3 个参数：ContentValues。
  - **成功返回新记录的行号 `rowId`（long，从 1 开始递增）**；**失败返回 `-1`**（填空 5 答案：**-1**）。所以代码里用 `if (result != -1)` 判断成功。
- **原生 SQL 插入（标准 insert）**：`db.execSQL("INSERT INTO student (name, age, score) VALUES ('张三', 20, 95.5)");`（课件 `04-数据存储与持久化.html` §4.4 方式 1）。也可用 `execSQL(sql, Object[]{...})` 绑定 `?` 参数防注入；**`execSQL` 不返回行号**，只执行 SQL。`SQLiteActivity.java` 里没有落这份标准 insert 片段，只有 ContentValues 版（课程代码以 ContentValues 为主）。
- `update`：`db.update("students", values, "student_id = ?", new String[]{id})` 返回受影响行数。
- `delete`：`db.delete("students", "student_id = ?", new String[]{id})` 返回删除行数。
- 条件里用 `?` 占位符 + `selectionArgs`（`new String[]{id}`），不要直接拼接字符串，防 SQL 注入。

**代码落点 3：addStudent —— ContentValues + db.insert**

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L68-L97>)　**L68–L97**

```java
    private void addStudent() {
        String id = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
            tvResult.setText("⚠️ 请填写完整信息");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();//使用SQLiteOpenHelper获取一个可写数据库的写入通道


        ContentValues values = new ContentValues(); //ContentValues用于批量操作，提高效率 目前最常用的方法
        //ContentValues存储的结构为map(key,value) 用于存储数据库中的数据 key为列名 value为列值
        values.put("student_id", id);
        values.put("name", name);
        values.put("age", Integer.parseInt(ageStr));

        long result = db.insert("students", null, values);
        if (result != -1) {
            tvResult.setText("✅ 添加成功！学号：" + id);
        } else {
            tvResult.setText("❌ 添加失败（学号可能已存在）");
        }
        db.close(); //关闭数据库连接,提交事务
```

**代码落点 4：updateStudent / deleteStudent 的 `?` 占位符**

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L137-L145>)　**L137–L145**

```java
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (!name.isEmpty()) values.put("name", name);
        if (!ageStr.isEmpty()) values.put("age", Integer.parseInt(ageStr));

        int rows = db.update("students", values,
                "student_id = ?", new String[]{id});//new String[]{id} 传递的参数
        tvResult.setText(rows > 0 ? "✅ 更新成功" : "❌ 未找到该学号");
        db.close();
```

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L151-L163>)　**L151–L163**

```java
    private void deleteStudent() {
        String id = etStudentId.getText().toString().trim();
        if (id.isEmpty()) {
            tvResult.setText("⚠️ 请输入学号");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("students",
                "student_id = ?", new String[]{id});//new String[]{id} 传递的参数
        tvResult.setText(rows > 0 ? "✅ 删除成功" : "❌ 未找到该学号");
        db.close();
    }
```

**标准 insert 写法（课件 HTML §4.4 方式 1，非独立 Java 文件）**

源码：[`04-数据存储与持久化.html`](<../课堂/android/04/04-数据存储与持久化.html>) 第 4.4 节

```java
// 使用原生SQL语句插入
String sql = "INSERT INTO student (name, age, score) VALUES ('张三', 20, 95.5)";
db.execSQL(sql);
// 推荐用占位符（防注入）：
db.execSQL("INSERT INTO student (name, age, score) VALUES (?, ?, ?)",
        new Object[]{"张三", 20, 95.5});
```

### 3.5 Cursor 游标遍历

**填空 6 / 简答 2 / 多选 4（数据存储）**：

- `db.query(table, columns, selection, selectionArgs, groupBy, having, orderBy)` 返回 `Cursor`；`db.rawQuery(sql, selectionArgs)` 也可返回 `Cursor`。
- 遍历：`while (cursor.moveToNext()) { ... }`；首次使用前也可 `moveToFirst()`。
- 列索引：`cursor.getColumnIndexOrThrow("name")`；取值：`cursor.getString(index)` / `getInt(index)` / `getDouble(index)`。
- **总记录数**：**`cursor.getCount()`**（填空 6 答案）。
- `getColumnCount()` 是**列数**，不要混淆。
- 用完必须 `cursor.close()`（防内存泄漏）；数据库用完 `db.close()`。

**代码落点 5：queryAll —— 游标遍历 + getCount()**

源码：[`SQLiteActivity.java`](<../课堂/android/04/code/chapter04/SQLiteActivity.java#L102-L122>)　**L102–L122**

```java
    private void queryAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase(); //获取可读数据库的读取通道
        Cursor cursor = db.query("students",
                null, null, null, null, null, null);

        StringBuilder sb = new StringBuilder("📋 学生列表：\n\n");
        while (cursor.moveToNext()) {//游标可以下移,直到没有下一行数据
            String id = cursor.getString(cursor.getColumnIndexOrThrow("student_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            //在此处 进行对象的封装,将查询到的数据封装到一个对象中
            sb.append("学号:").append(id)
                    .append(" 姓名:").append(name)
                    .append(" 年龄:").append(age).append("\n");
        }
        sb.append("\n共 ").append(cursor.getCount()).append(" 条记录");

        tvResult.setText(sb.toString());
        cursor.close();
        db.close();
    }
```

**代码落点 6：SQLiteListActivity —— Cursor 转 List + BaseAdapter/ViewHolder**

源码：[`SQLiteListActivity.java`](<../课堂/android/04/code/chapter04/SQLiteListActivity.java#L101-L115>)　**L101–L115**

```java
    private void queryAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("students", null, null, null, null, null, null);

        studentList.clear();
        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("student_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            studentList.add(new Student(id, name, age));//进行数据的封装,list<Student>
        }
        cursor.close();
        db.close();
        adapter.notifyDataSetChanged();//通知适配器数据变化 填充数据
    }
```

源码：[`SQLiteListActivity.java`](<../课堂/android/04/code/chapter04/SQLiteListActivity.java#L188-L231>)　**L188–L231**（Adapter 与 ViewHolder）

```java
    private class StudentAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return studentList.size();
        }

        @Override
        public Object getItem(int position) {
            return studentList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_student, parent, false);
                holder = new ViewHolder();
                holder.tvId = convertView.findViewById(R.id.tv_item_id);
                holder.tvName = convertView.findViewById(R.id.tv_item_name);
                holder.tvAge = convertView.findViewById(R.id.tv_item_age);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            Student s = studentList.get(position);
            holder.tvId.setText(s.getStudentId());
            holder.tvName.setText(s.getName());
            holder.tvAge.setText(s.getAge() + "岁");

            return convertView;
        }
    }
```

---

## 4. 速查表

| 问题 | 答案 |
|---|---|
| SharedPreferences 文件位置 | `/data/data/<包名>/shared_prefs/*.xml` |
| 写入数据顺序 | `getSharedPreferences` → `edit()` → `putXxx` → `apply()`/`commit()` |
| 获取 Editor 方法 | `pref.edit()`（填空 3） |
| `apply` vs `commit` | 异步 void vs 同步 boolean；多数用 `apply()` |
| 卸载后 SharedPreferences/SQLite 还在吗 | 否，应用私有目录随卸载清除（判断 4） |
| SQLite 数据库位置 | `/data/data/<包名>/databases/xxx.db`，私有目录（判断 5） |
| 数据库版本升级触发 | `onUpgrade(db, oldVersion, newVersion)`（填空 4） |
| `db.insert` 返回值 | 成功返回新行 rowId（long），失败返回 **-1**（填空 5） |
| ContentValues 本质 | 键值对容器（列名→列值），`values.put(column, value)` |
| 原生 SQL 插入 | `db.execSQL("INSERT INTO ...")` |
| Cursor 总记录数 | `cursor.getCount()`（填空 6） |
| Cursor 遍历 | `while (cursor.moveToNext())` + `getColumnIndexOrThrow` + `getString/getInt` |
| 关闭资源 | `cursor.close()`、`db.close()` |

## 5. 易错点与命题对照

- **`insert` 失败返回 -1**，不是 0；成功返回 rowId（从 1 开始，可能 >0）。
- **`onCreate` 不是构造方法里调用**，是第一次 `getWritableDatabase/getReadableDatabase` 时才触发；只调用一次。
- **`onUpgrade`** 两个参数 `oldVersion`、`newVersion` 别写成 `onUpdate`（老师转写中的“on update”是误听）。
- `ContentValues` 里 `put("age", 20)` 的 `"age"` 是列名，必须和建表/查询列名一致。
- Cursor 要先 `moveToNext()` 或 `moveToFirst()` 才能取当前行；不要忘了 `cursor.close()`。
- 标准 SQL 拼接字符串有注入风险；用 `?` + `selectionArgs`。

**本文件对应题号**：单选 4、5；多选 4；填空 3、4、5、6；判断 4、5；简答 2（完整见 [07](07-简答源码精读.md)）。

---

> 上一篇：[Fragment 与页面通信](02-Fragment与页面通信.md) · 下一篇：[广播与 Service](04-广播与Service.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
