# 教学知识点：SQLite 数据库（SQLiteActivity + SQLiteListActivity）

---

## 一、SQLite 是什么

**SQLite 是 Android 内置的轻量级关系型数据库**，无需安装服务端，以单个 `.db` 文件存储在设备上。

| 特点 | 说明 |
|---|---|
| 内嵌式 | Android 系统自带，不需要外部安装 |
| 文件型 | 整个数据库就是一个 `.db` 文件 |
| 无服务 | 不需要独立的数据库服务进程 |
| 标准 SQL | 支持大部分标准 SQL 语法 |
| 轻量 | 适合移动端存储，无需大量内存 |

---

## 二、SQLiteOpenHelper —— 数据库的入口

**SQLiteOpenHelper 是 Android 提供的数据库管理辅助类**，负责数据库的创建、升级和连接管理。

### SQLiteActivity 中的 SQLiteOpenHelper

```java
// SQLiteActivity.java:185-211
public static class StudentDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "student.db";     // 数据库文件名
    private static final int DB_VERSION = 1;                 // 数据库版本号

    // SQL 建表语句
    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS students (" +
                    "student_id TEXT PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "age INTEGER)";

    public StudentDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);    // 第一次创建数据库时执行建表
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS students");  // 升级时删旧表
        onCreate(db);                                  // 重新创建
    }
}
```

### SQLiteOpenHelper 生命周期

```
StudentDbHelper dbHelper = new StudentDbHelper(this);  ← 只是创建 Helper 对象
                                                            还没创建数据库！
      │
      │  第一次调用 getWritableDatabase() / getReadableDatabase()
      ▼
onCreate(db) 被调用  ← 自动执行建表 SQL（仅第一次数据库创建时）
      │
      ▼
返回 SQLiteDatabase 实例，后续可直接增删改查
```

### 创建 vs 升级

| 方法 | 触发时机 | 调用次数 |
|---|---|---|
| `onCreate(db)` | **第一次**打开数据库时 | **仅 1 次**（数据库文件存在后不再调用） |
| `onUpgrade(db, old, new)` | 版本号变化时（代码中 DB_VERSION 增大） | 每次升级都会调用 |

---

## 三、SQLite 数据库操作流程

### 3.1 完整流程图

```
┌─────────────────────────────────────────────────────────────────────────┐
│                  SQLiteActivity 增删改查完整流程                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ① 获取数据库连接                                                       │
│     dbHelper = new StudentDbHelper(this)                                │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  查询（read）                                                    │   │
│  │                                                                 │   │
│  │  SQLiteDatabase db = dbHelper.getReadableDatabase();            │   │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  Cursor cursor = db.query("students", null, null, null, null, null, null) │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  while (cursor.moveToNext()) {                                  │   │
│  │      String id = cursor.getString(cursor.getColumnIndexOrThrow("student_id")); │
│  │      String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));    │
│  │      int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));             │
│  │  }                                                              │   │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  cursor.close();   ← 必须关闭！                                  │   │
│  │  db.close();                                                      │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  增/改/删（write）                                               │   │
│  │                                                                 │   │
│  │  SQLiteDatabase db = dbHelper.getWritableDatabase();             │   │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  ContentValues values = new ContentValues();                    │   │
│  │  values.put("student_id", id);     // key 是列名                 │   │
│  │  values.put("name", name);                                        │   │
│  │  values.put("age", age);                                           │   │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  db.insert("students", null, values);    // 增                    │   │
│  │  db.update("students", values, "student_id=?", new String[]{id}); // 改 │
│  │  db.delete("students", "student_id=?", new String[]{id}); // 删 │   │
│  │       │                                                          │   │
│  │       ▼                                                          │   │
│  │  db.close();                                                     │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 四、四个 CRUD 方法详解

### 4.1 insert —— 增

```java
ContentValues values = new ContentValues();
values.put("student_id", "001");
values.put("name", "张三");
values.put("age", 20);

long result = db.insert("students", null, values);
// 返回新记录的 rowId；失败返回 -1
```

| 参数 | 说明 |
|---|---|
| `"students"` | 表名 |
| `null` | nullColumnHack（当 ContentValues 为空时指定一个列名插入 NULL，几乎总是传 null） |
| `values` | ContentValues 对象，类似 Map<列名, 值> |

### 4.2 query —— 查

```java
Cursor cursor = db.query(
    "students",           // table: 表名
    null,                  // columns: 要查的列（null = 全部）
    null,                  // selection: WHERE 条件（null = 全部）
    null,                  // selectionArgs: WHERE 参数值
    null,                  // groupBy: GROUP BY
    null,                  // having: HAVING
    null                   // orderBy: ORDER BY
);
```

### 4.3 update —— 改

```java
ContentValues values = new ContentValues();
values.put("name", "新名字");
values.put("age", 25);

int rows = db.update(
    "students",           // 表名
    values,                // 要更新的内容
    "student_id = ?",      // WHERE 条件（? 是占位符）
    new String[]{"001"}   // ? 对应的值
);
// 返回受影响的行数
```

### 4.4 delete —— 删

```java
int rows = db.delete(
    "students",           // 表名
    "student_id = ?",      // WHERE 条件
    new String[]{"001"}   // ? 对应的值
);
// 返回被删除的行数
```

### 为什么用 ? 占位符？

防止 SQL 注入！系统会把 `?` 替换为参数值并做特殊处理。

```java
// ❌ 危险：直接字符串拼接，可能被注入
db.execSQL("DELETE FROM students WHERE name = '" + inputName + "'");

// ✅ 安全：使用占位符
db.delete("students", "name = ?", new String[]{inputName});
```

---

## 五、Cursor —— 结果集游标

```java
Cursor cursor = db.query(...);

// 遍历所有行
while (cursor.moveToNext()) {
    String id = cursor.getString(
        cursor.getColumnIndexOrThrow("student_id"));
    // 等价于：cursor.getString(cursor.getColumnIndex("student_id"))
}

// 用完必须关闭，否则内存泄漏！
cursor.close();
```

| 方法 | 作用 |
|---|---|
| `cursor.moveToFirst()` | 移到第一行 |
| `cursor.moveToNext()` | 移到下一行 |
| `cursor.moveToPrevious()` | 移到上一行 |
| `cursor.isLast()` / `isFirst()` | 判断位置 |
| `cursor.getColumnIndexOrThrow(colName)` | 根据列名找索引 |
| `cursor.getString(index)` / `getInt(index)` | 根据索引取值 |
| `cursor.getCount()` | 总行数 |
| `cursor.close()` | **关闭游标，防止泄漏** |

---

## 六、SQLiteListActivity —— 带 ListView 的完整增删改查

### 与 SQLiteActivity 的核心区别

| 对比项 | SQLiteActivity | SQLiteListActivity |
|---|---|---|
| 结果展示 | TextView 拼接字符串 | **ListView** 列表展示 |
| 数据封装 | Cursor 中直接取值 | Cursor → **List\<Student\>** |
| 列表适配器 | 无 | **自定义 BaseAdapter** |
| 点击交互 | 无 | **点击选中、长按删除** |
| UI 刷新 | setText | **notifyDataSetChanged()** |

### ListView + BaseAdapter 原理

```
┌──────────────────────────────────────────┐
│  ListView                                │
│  ┌────────────────────────────────────┐ │
│  │  StudentAdapter (自定义适配器)      │ │
│  │  ├─ getCount()       → 总条数      │ │
│  │  ├─ getItem(pos)     → 单条数据    │ │
│  │  ├─ getItemId(pos)   → 行 ID       │ │
│  │  └─ getView(pos, convertView, ...) │ │
│  │       → 创建/复用 convertView      │ │
│  │       → 填充数据到 ViewHolder      │ │
│  │       → 返回该行的 View             │ │
│  └────────────────────────────────────┘ │
│                                          │
│  数据：List<Student> studentList         │
└──────────────────────────────────────────┘
```

### ViewHolder 模式（防重复 findViewById）

```java
// SQLiteListActivity.java:205-216
@Override
public View getView(int position, View convertView, ViewGroup parent) {
    ViewHolder holder;
    if (convertView == null) {
        // ① convertView 为空 → 创建新 View + 创建 Holder
        convertView = getLayoutInflater().inflate(R.layout.item_student, parent, false);
        holder = new ViewHolder();
        holder.tvId = convertView.findViewById(R.id.tv_item_id);
        holder.tvName = convertView.findViewById(R.id.tv_item_name);
        holder.tvAge = convertView.findViewById(R.id.tv_item_age);
        convertView.setTag(holder);   // 把 Holder 绑到 View 上
    } else {
        // ② convertView 不为空（复用） → 直接取 Holder
        holder = (ViewHolder) convertView.getTag();
    }

    // ③ 用新数据填充
    Student s = studentList.get(position);
    holder.tvId.setText(s.getStudentId());
    holder.tvName.setText(s.getName());
    holder.tvAge.setText(s.getAge() + "岁");

    return convertView;
}
```

**为什么需要 ViewHolder？** ListView 滚动时，如果每一行都重复调用 `findViewById` 会很耗性能。ViewHolder 模式把所有子 View 引用缓存起来，通过 `setTag` / `getTag` 复用。

---

## 七、两种 Listener 方式

```java
// SQLiteListActivity.java:56-68

// 方式 1：单击选中 → 回显到输入框
lvStudents.setOnItemClickListener((parent, view, position, id) -> {
    Student s = studentList.get(position);
    etStudentId.setText(s.getStudentId());
    etName.setText(s.getName());
    etAge.setText(String.valueOf(s.getAge()));
});

// 方式 2：长按删除 → 直接删库
lvStudents.setOnItemLongClickListener((parent, view, position, id) -> {
    Student s = studentList.get(position);
    deleteByPosition(s);
    return true;   // true 表示消费事件，不触发后续点击
});
```

---

## 八、核心要点速查表

| 要点 | 说明 |
|---|---|
| SQLiteOpenHelper 封装 | onCreate 创建表，onUpgrade 升级 |
| getWritableDatabase 首次触发 onCreate | 不是构造时，是第一次操作时 |
| ContentValues 替代 SQL | key-value 方式，防 SQL 注入 |
| ? 占位符 | UPDATE/DELETE/SELECT 的 WHERE 条件必须用 |
| Cursor 用完必关 | cursor.close() 防止内存泄漏 |
| db.close() | db 用完也要关 |
| ViewHolder 模式 | 缓存子 View，提升 ListView 性能 |
| notifyDataSetChanged | 数据变化后调用，通知 ListView 刷新 |
| ListView 三要素 | Adapter + 数据集合 + Item 布局 |
| Room 是下一代 | 实际项目推荐 Room + LiveData + ViewModel |

---

## 九、chapter04 涉及的数据库文件

数据库创建在：`/data/data/com.and01/databases/student.db`

表结构：
```
CREATE TABLE IF NOT EXISTS students (
    student_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    age INTEGER
);
```

---

## 十、chapter04 所有文档索引

| 文件 | 主题 |
|---|---|
| FileAndSharedPrefNotes.md | 文件存储 + SharedPreferences |
| SQLiteNotes.md | 本文档：SQLite + ListView |
| XmlParseNotes.md | XML 三种解析方式 |