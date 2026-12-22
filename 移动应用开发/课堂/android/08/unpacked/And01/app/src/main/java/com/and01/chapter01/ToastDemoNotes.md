# 教学知识点：Android 基础入门（ToastActivity）

---

## 一、ToastActivity 是什么

**ToastActivity 是整个教学项目的第一章，演示 Android 应用最基础的入门知识点：**

1. `Activity` 的创建与 `onCreate` 生命周期
2. `setContentView` 加载布局文件
3. `findViewById` 获取布局控件
4. `Button` 点击事件监听（匿名内部类写法）
5. `Toast` 消息提示框的使用

---

## 二、Activity 是什么

**Activity 是 Android 四大组件之一，代表一个用户可交互的界面页面。**

```
Android 四大组件
═══════════════════
┌─────────────┐  ┌──────────────┐  ┌────────┐  ┌──────────┐
│  Activity   │  │Broadcast     │  │Service │  │Content   │
│  (界面交互)  │  │Receiver      │  │(后台)  │  │Provider  │
│             │  │(消息接收)    │  │        │  │(数据共享)│
└─────────────┘  └──────────────┘  └────────┘  └──────────┘
```

ToastActivity 是四大组件中最基础的 **Activity** 组件。

---

## 三、ToastActivity 完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│                   ToastActivity 启动与运行流程                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  用户在桌面点击图标 / 从其他页面跳转                                    │
│       │                                                                 │
│       ▼                                                                 │
│  Android 系统 创建 ToastActivity 实例                                   │
│       │                                                                 │
│       ▼                                                                 │
│  ① onCreate(savedInstanceState)                                         │
│       │                                                                 │
│       ├─ super.onCreate(savedInstanceState)   ← 必须调用父类           │
│       │                                                                 │
│       ├─ setContentView(R.layout.activity_toast)                       │
│       │      │                                                          │
│       │      ▼                                                          │
│       │   解析 XML 布局文件 → 创建 View 树 → 显示到屏幕上               │
│       │                                                                 │
│       ├─ initView()                                                    │
│       │      │                                                          │
│       │      └─ btnShowToast = findViewById(R.id.btn_show_toast);       │
│       │         tvTitle = findViewById(R.id.tv_title);                 │
│       │                                                                 │
│       └─ setButtonClickListener()                                      │
│              │                                                          │
│              └─ btnShowToast.setOnClickListener(匿名内部类)             │
│                     │                                                   │
│                     ▼                                                   │
│              用户点击按钮                                               │
│                     │                                                   │
│                     ▼                                                   │
│              onClick(View v) {                                          │
│                  showToast();      ← 弹出 Toast 提示                   │
│                  tvTitle.setText(); ← 修改 TextView 内容               │
│              }                                                          │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 四、关键代码解析

### 4.1 setContentView —— 加载布局

```java
// ToastActivity.java:41
setContentView(R.layout.activity_toast);
```

| 概念 | 说明 |
|---|---|
| `R` | Android 自动生成的资源索引类，代表 `res/` 目录下的所有资源 |
| `R.layout.activity_toast` | 指向 `res/layout/activity_toast.xml` 布局文件 |
| `setContentView()` | 将布局文件解析为 View 树并显示到屏幕 |

### 4.2 findViewById —— 获取控件引用

```java
// ToastActivity.java:57
btnShowToast = findViewById(R.id.btn_show_toast);
```

| 概念 | 说明 |
|---|---|
| `findViewById(int id)` | 通过控件的 ID 查找布局中的 View 对象 |
| 返回值 | `View` 类型，实际使用时根据控件类型直接赋值（Java 自动强转） |
| ID 来源 | 在 XML 布局中通过 `android:id="@+id/btn_show_toast"` 定义 |

### 4.3 匿名内部类 —— 点击事件监听

```java
// ToastActivity.java:65-74
btnShowToast.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        showToast();
        tvTitle.setText("点击后出现的提示信息  Hello啊");
    }
});
```

**写法对比**

| 写法 | 示例 | 适用场景 |
|---|---|---|
| 匿名内部类 | `new View.OnClickListener() { ... }` | 单个按钮，逻辑简单 |
| Lambda 表达式 | `v -> { ... }` | Android Studio 自动推荐（代码更简洁） |
| 内部类/外部类 | 实现 OnClickListener 接口 | 多个按钮共用同一逻辑 |

### 4.4 Toast —— 消息提示框

```java
// ToastActivity.java:85-89
Toast.makeText(
    this,                          // 参数1: Context（通常传 Activity 本身）
    "这是一个Toast提示框！",         // 参数2: 显示的文本
    Toast.LENGTH_SHORT             // 参数3: 显示时长
).show();                           // 必须调用 show() 才会显示
```

| 参数 | 可选值 | 说明 |
|---|---|---|
| Context | `this` / `getApplicationContext()` | 当前上下文 |
| 文本 | `CharSequence` | 要显示的提示内容 |
| 时长 | `Toast.LENGTH_SHORT`（~2秒） | 短时显示 |
|   | `Toast.LENGTH_LONG`（~3.5秒） | 长时显示 |

---

## 五、完整代码结构模板

```java
public class MyActivity extends AppCompatActivity {

    private Button myButton;
    private TextView myText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);              // ① 必须先调父类
        setContentView(R.layout.activity_my);           // ② 加载布局

        initView();                                      // ③ 初始化控件
        setListeners();                                  // ④ 设置事件
    }

    private void initView() {
        myButton = findViewById(R.id.btn_my);
        myText = findViewById(R.id.tv_my);
    }

    private void setListeners() {
        myButton.setOnClickListener(v -> {
            Toast.makeText(this, "点击了按钮", Toast.LENGTH_SHORT).show();
        });
    }
}
```

---

## 六、核心要点速查表

| 要点 | 说明 |
|---|---|
| onCreate 是入口 | Activity 创建时第一个被调用的方法 |
| super.onCreate 不能少 | 必须先调用父类方法，否则报错 |
| setContentView 绑定布局 | XML 文件变成可交互界面的第一步 |
| findViewById 找控件 | 控件必须在布局中定义过 ID 才能找到 |
| 事件监听三要素 | 设置监听器 → 实现回调 → 编写业务逻辑 |
| Toast 别忘了 show() | makeText 只是创建，show() 才真正显示 |

---

## 七、chapter01 所有文件一览

| 文件 | 类型 | 作用 |
|---|---|---|
| ToastActivity.java | Activity | 第一章主案例，演示基础控件 + Toast |
| ToastDemoNotes.md | 本文档 | 第一章教学知识点汇总 |