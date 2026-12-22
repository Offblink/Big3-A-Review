# 教学知识点：Activity 间数据传递与回传（DataReturnActivity + EditActivity）

---

## 一、Activity 间数据传递的两种场景

| 场景 | 方向 | 关键方法 | 本项目对应 |
|---|---|---|---|
| **前向传递** | A → B | `Intent.putExtra()` + `startActivity()` | DataReturnActivity → EditActivity |
| **结果回传** | B → A | `setResult()` + `ActivityResultLauncher` | EditActivity → DataReturnActivity |

---

## 二、完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│                   数据回传完整链路                                      │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  DataReturnActivity（发起方）        EditActivity（接收/处理方）        │
│  ═══════════════════════════        ═══════════════════════════        │
│                                                                         │
│  显示当前数据：                         初始状态：                       │
│    姓名：张三                          等待输入...                      │
│    年龄：20岁                                                          │
│       │                                                                 │
│       │ 用户点击 "编辑"                                                │
│       ▼                                                                 │
│  构造 Intent：                                                          │
│  intent.putExtra("current_name", "张三")                                │
│  intent.putExtra("current_age", 20)                                    │
│       │                                                                 │
│       │ editLauncher.launch(intent)                                     │
│       │ (新版 API，注册在 onCreate 之前)                                │
│       ▼                                                                 │
│  ──────────────── 系统切换 ────────────────                            │
│       │                                                                 │
│       │                   getIntent().getStringExtra("current_name")   │
│       │                   getIntent().getIntExtra("current_age", 0)     │
│       │                          │                                     │
│       │                          ▼                                     │
│       │                   EditActivity 回显：                           │
│       │                     姓名：[ 张三 ]                              │
│       │                     年龄：[ 20  ]                               │
│       │                          │                                     │
│       │               用户修改后点击 "保存"                             │
│       │                          │                                     │
│       │                          ▼                                     │
│       │                   数据校验（非空、数字、范围）                  │
│       │                          │                                     │
│       │               ┌─────────┴─────────┐                            │
│       │               ▼                   ▼                            │
│       │           校验通过              校验失败                        │
│       │               │                   │                            │
│       │               ▼                   ▼                            │
│       │           setResult(              Toast 提示                  │
│       │             RESULT_OK,                                       │
│       │             resultIntent)                                    │
│       │               │                                                │
│       │               ▼                                                │
│       │           finish()   ← 关闭 EditActivity                     │
│       │                                                                │
│  ──────────────── 系统切回 ────────────────                           │
│       │                                                                │
│  ActivityResultLauncher 回调触发：                                     │
│  result.getResultCode() == RESULT_OK?                                 │
│       │                                                                │
│       ▼                                                                │
│  Intent data = result.getData()                                        │
│  String name = data.getStringExtra("name")                            │
│  int age = data.getIntExtra("age", 0)                                  │
│       │                                                                │
│       ▼                                                                │
│  tvName.setText("姓名：" + name)                                       │
│  tvAge.setText("年龄：" + age + "岁")                                   │
│  Toast: "✅ 信息已更新！"                                               │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 三、新版回传 API：ActivityResultLauncher

### 3.1 旧版 vs 新版

| 对比项 | 旧版（已废弃） | 新版（推荐） |
|---|---|---|
| 启动方法 | `startActivityForResult(intent, REQUEST_CODE)` | `activityResultLauncher.launch(intent)` |
| 接收回调 | `onActivityResult(requestCode, resultCode, data)` | Lambda 回调 |
| REQUEST_CODE | 需要手动定义 | ❌ 不需要 |
| 类型安全 | 弱（Intent 是 Map） | 强（泛型支持） |
| 代码位置 | 散落在多个方法 | 集中在 onCreate |

### 3.2 DataReturnActivity 中的写法

```java
// DataReturnActivity.java:45-70
private final ActivityResultLauncher<Intent> editLauncher =
        registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String name = data.getStringExtra("name");
                            int age = data.getIntExtra("age", 0);
                            // 更新 UI ...
                        }
                    } else if (result.getResultCode() == RESULT_CANCELED) {
                        Toast.makeText(this, "❌ 编辑已取消", Toast.LENGTH_SHORT).show();
                    }
                });
```

**三个关键要素**：

| 要素 | 对应代码 | 作用 |
|---|---|---|
| `registerForActivityResult(...)` | 注册回调 | 创建 Launcher 对象，绑定回调逻辑 |
| `editLauncher.launch(intent)` | 启动目标页 | 替代 `startActivityForResult` |
| `result.getData()` | 取返回数据 | 拿到 EditActivity 传来的 Intent |

---

## 四、EditActivity 中的 setResult

```java
// EditActivity.java:94-100
Intent resultIntent = new Intent();
resultIntent.putExtra("name", name);
resultIntent.putExtra("age", age);
setResult(RESULT_OK, resultIntent);  // ① 设置返回码和数据
finish();                              // ② 关闭自己，触发回调
```

| ResultCode | 含义 |
|---|---|
| `RESULT_OK` (-1) | 操作成功，有数据返回 |
| `RESULT_CANCELED` (0) | 操作取消，不返回数据 |
| 自定义数字 | 可自定义，如 `RESULT_DELETE` |

**注意顺序**：`setResult` 必须在 `finish()` **之前**调用。

---

## 五、完整回传代码模板

### 发送方（DataReturnActivity）

```java
public class MyActivity extends AppCompatActivity {

    // ① 在 onCreate 之前注册 Launcher
    private final ActivityResultLauncher<Intent> launcher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                String value = data.getStringExtra("key");
                                // ② 处理返回数据
                            }
                        }
                    });

    private void openEditPage() {
        Intent intent = new Intent(this, EditActivity.class);
        intent.putExtra("prev_data", "xxx"); // 前向传递
        launcher.launch(intent);              // ③ 启动页面
    }
}
```

### 接收方（EditActivity）

```java
public class EditActivity extends AppCompatActivity {

    private void save() {
        Intent result = new Intent();
        result.putExtra("key", value);       // ① 放入返回数据
        setResult(RESULT_OK, result);        // ② 设置结果码 + 数据
        finish();                              // ③ 关闭页面
    }

    private void cancel() {
        setResult(RESULT_CANCELED);            // 用户取消
        finish();
    }
}
```

---

## 六、数据校验模式

```java
// EditActivity.java:65-91
private void save() {
    String name = etName.getText().toString().trim();

    // 步骤 1：非空校验
    if (name.isEmpty()) {
        Toast.makeText(this, "⚠️ 请输入姓名", Toast.LENGTH_SHORT).show();
        etName.requestFocus();  // 光标定位到出错输入框
        return;                  // return 阻断后续流程
    }

    // 步骤 2：格式校验
    int age;
    try {
        age = Integer.parseInt(ageStr);
    } catch (NumberFormatException e) {
        Toast.makeText(this, "⚠️ 年龄必须是数字", Toast.LENGTH_SHORT).show();
        return;
    }

    // 步骤 3：范围校验
    if (age < 0 || age > 150) {
        Toast.makeText(this, "⚠️ 请输入有效年龄（0~150）", Toast.LENGTH_SHORT).show();
        return;
    }

    // 全部通过 → setResult + finish
}
```

**校验三步法**：非空 → 格式 → 范围。每步失败都用 `return` 立即退出，避免嵌套 if-else。

---

## 七、核心要点速查表

| 要点 | 说明 |
|---|---|
| 新版 API 替代旧版 | `ActivityResultLauncher` 替代 `startActivityForResult` |
| 注册位置 | `registerForActivityResult` 必须在 `onCreate` 中或之前 |
| setResult 在 finish 前 | 顺序不能搞反，否则收不到数据 |
| RESULT_OK / RESULT_CANCELED | Android 预定义的两个常用返回码 |
| 校验 return 阻断 | 每步校验失败都要 `return`，避免多余执行 |
| requestFocus 定位 | 校验失败时可把光标聚焦到出错输入框 |

---

## 八、chapter02 所有文档与源码索引

| 文件 | 主题 |
|---|---|
| LifecycleDemoNotes.md | Activity 生命周期 |
| DataReturnNotes.md | 本文档：Intent 数据传递 + 回传 |
| LifecycleDemoActivity.java | 生命周期观察 |
| SecondActivity.java | 生命周期跳转目标 |
| DataReturnActivity.java | 数据回传发起方 |
| EditActivity.java | 数据回传接收方 + 校验 |
| Student.java | Serializable 对象序列化 |