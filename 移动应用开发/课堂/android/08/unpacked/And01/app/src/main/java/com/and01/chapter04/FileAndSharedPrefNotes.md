# 教学知识点：Android 数据存储方案总览

---

## 一、Android 数据存储的四种方式

| 存储方式 | 存储位置 | 适用数据类型 | 特点 | 本项目对应 |
|---|---|---|---|---|
| **文件存储** | /data/data/包名/files/ | 通用文本/二进制 | 灵活、无结构 | FileActivity |
| **SharedPreferences** | /data/data/包名/shared_prefs/ | 小型键值对 | XML 格式、轻量 | SharedPrefActivity |
| **SQLite 数据库** | /data/data/包名/databases/ | 结构化数据 | SQL 语句、支持查询 | SQLiteActivity + SQLiteListActivity |
| **网络存储** | 远程服务器 | 所有数据 | 需要网络、可跨设备 | chapter07 |

### 选择哪种？

```
要存什么数据？
├── 只有几个简单配置项 → SharedPreferences（记住密码、设置开关）
├── 大量结构化数据（增删改查） → SQLite（通讯录、商品列表）
├── 普通文本/二进制文件 → 文件存储（笔记、配置文件）
└── 需要跨设备同步 → 网络存储 + 本地缓存
```

---

## 二、内部存储 vs 外部存储

| 对比项 | 内部存储 | 外部存储 |
|---|---|---|
| 路径 | `/data/data/包名/` | `/sdcard/Android/data/包名/` |
| 访问权限 | 只有本 App 可访问 | 其他 App 也可访问 |
| 卸载 App 时 | 自动清除 | 自动清除（Android 10+ 分区存储） |
| 需要权限 | ❌ 不需要 | ✅ Android 10+ 分区存储后受限 |
| 典型用途 | 私有数据、数据库、配置 | 用户文件、图片缓存 |

---

## 三、FileActivity —— 文件存储（内部存储）

### 3.1 写入文件流程

```
FileActivity.saveToFile()
      │
      ▼
openFileOutput("user_info.txt", MODE_PRIVATE)   ← 打开输出流（内部存储 API）
      │
      ▼
fos.write(content.toString().getBytes())         ← 写入字节数据
      │
      ▼
fos.flush()                                      ← 刷新缓冲区
fos.close()                                      ← 关闭流（必须！）
```

### 3.2 读取文件流程

```
FileActivity.readFromFile()
      │
      ▼
openFileInput("user_info.txt")                   ← 打开输入流
      │
      ▼
new InputStreamReader(fis, "UTF-8")              ← 字节流 → 字符流
      │
      ▼
new BufferedReader(reader)                       ← 加缓冲，提升效率
      │
      ▼
while ((line = reader.readLine()) != null)       ← 逐行读取
      sb.append(line).append("\n")
      │
      ▼
reader.close(); fis.close();                     ← 从内到外依次关闭
```

### 3.3 MODE_PRIVATE 是什么

```java
openFileOutput("file.txt", MODE_PRIVATE);
//                       ════════════
// 只有本 App 能读写，再次写入会覆盖旧内容
```

| 模式 | 说明 |
|---|---|
| `MODE_PRIVATE` (0) | 私有覆盖，仅本 App 可访问 |
| `MODE_APPEND` (32768) | 追加模式，在文件末尾继续写 |

### 3.4 文件操作的 try-finally 模板

```java
FileOutputStream fos = null;
try {
    fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
    fos.write(data.getBytes());
    fos.flush();
} catch (IOException e) {
    e.printStackTrace();
} finally {
    if (fos != null) {
        try { fos.close(); } catch (IOException ignored) {}
    }
}
```

**关键点**：流的关闭必须放在 `finally` 中，即使中途报错也要关闭。

---

## 四、SharedPrefActivity —— SharedPreferences 键值存储

### 4.1 SharedPreferences 是什么

**Android 提供的轻量级存储 API**，以 **XML 键值对** 形式存储少量配置数据。

```
存储位置：/data/data/包名/shared_prefs/login_pref.xml

XML 内容示例：
<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map>
    <string name="username">admin</string>
    <string name="password">123456</string>
    <boolean name="remember" value="true" />
</map>
```

### 4.2 三步使用流程

```java
// ① 获取 SharedPreferences 实例
SharedPreferences pref = getSharedPreferences("login_pref", MODE_PRIVATE);

// ② 编辑：开启 → 写入 → 提交
SharedPreferences.Editor editor = pref.edit();
editor.putString("username", username);
editor.putString("password", password);
editor.putBoolean("remember", true);
editor.apply();   // 异步提交，推荐

// ③ 读取（直接从 pref 读，不需要 Editor）
String user = pref.getString("username", "");      // 第二个参数是默认值
boolean remembered = pref.getBoolean("remember", false);
```

### 4.3 apply vs commit

| 对比项 | `apply()` | `commit()` |
|---|---|---|
| 执行方式 | **异步**（不阻塞主线程） | **同步**（阻塞直到写完） |
| 有无返回值 | ❌ 无 | ✅ boolean（是否成功） |
| 推荐程度 | ✅ **推荐** | 仅需判断结果时使用 |
| 线程安全 | 是 | 是 |

### 4.4 记住密码案例完整流程

```
App 启动 (onCreate)
      │
      ▼
loadSavedData()
      │
      ├─ isRemembered = pref.getBoolean("remember", false)
      │
      ├─ true → 从 pref 读出 username/password → 回显到输入框
      │
      └─ false → 输入框留空

用户点击 "登录"
      │
      ├─ 校验账号密码
      │
      ├─ 复选框 "记住密码" 被选中？
      │     ├─ 是 → saveCredentials() → editor.putString/putBoolean → apply()
      │     └─ 否 → clearCredentials() → editor.clear() → apply()
      │
      ▼
Toast 提示登录成功
```

---

## 五、核心要点速查表

### 文件存储（FileActivity）

| 要点 | 说明 |
|---|---|
| openFileOutput/openFileInput | 内部存储专用 API |
| 流必须关闭 | 放在 finally 中，从外到内依次关闭 |
| 字节流 vs 字符流 | FileInputStream/FileOutputStream 是字节流；InputStreamReader/OutputStreamWriter 转成字符流 |
| BufferedReader 逐行 | 适合读取文本文件 |
| MODE_PRIVATE 覆盖 | 再次 openFileOutput 会清空旧文件 |

### SharedPreferences（SharedPrefActivity）

| 要点 | 说明 |
|---|---|
| XML 键值存储 | 自动生成 XML 文件 |
| 轻量级 | 适合几十个键值对，不适合大量数据 |
| Editor 写入 | 所有 put 操作必须在 edit() 之后 |
| apply 异步 | 推荐用 apply() 而非 commit() |
| 默认值重要 | getString/getBoolean 第二个参数不能省 |
| clear 清空 | editor.clear() 可以一键清空所有键值 |

---

## 六、本章涉及的 UI 控件

| 控件 | 来源 | FileActivity 用途 |
|---|---|---|
| EditText | `R.id.et_name`, `R.id.et_age` | 姓名、年龄输入 |
| RadioGroup + RadioButton | `R.id.rg_gender` | 性别单选 |
| CheckBox | `R.id.cb_read/music/sport/travel` | 爱好多选 |
| Spinner | `R.id.sp_city` | 城市下拉选择 |
| Button | `R.id.btn_submit`, `R.id.btn_read_file` | 提交和读取 |

---

## 七、chapter04 所有文件一览

| 文件 | 主题 |
|---|---|
| FileActivity.java | 文件存储（内部存储读写） |
| SharedPrefActivity.java | SharedPreferences 记住密码 |
| SQLiteActivity.java | SQLite 基础增删改查（TextView 显示） |
| SQLiteListActivity.java | SQLite + ListView 展示（含自定义 Adapter） |
| XmlDomActivity.java | DOM 方式解析 XML |
| XmlPullActivity.java | Pull 方式解析 XML |
| XmlSaxActivity.java | SAX 方式解析 XML |
| FileAndSharedPrefNotes.md | 本文档：文件 + SharedPreferences |
| SQLiteNotes.md | SQLite 数据库知识点 |
| XmlParseNotes.md | XML 三种解析方式对比 |