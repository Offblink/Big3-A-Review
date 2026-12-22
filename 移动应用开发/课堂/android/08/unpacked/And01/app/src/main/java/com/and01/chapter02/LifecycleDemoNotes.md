# 教学知识点：Activity 生命周期（LifecycleDemoActivity）

---

## 一、什么是 Activity 生命周期

**Activity 生命周期** 是 Android 系统对 Activity 从创建到销毁全过程管理的**回调方法集合**。

> Android 系统不允许程序直接手动关闭组件，而是通过**生命周期回调**来通知组件当前所处的状态，组件根据状态变化执行相应的初始化或清理操作。

---

## 二、Activity 的 7 个生命周期方法

```
                  onCreate()
                       │
                       ▼
                  onStart() ──────────────┐
                       │                   │
                       ▼                   │  onRestart()（从后台回到前台）
                  onResume()               │
                   │  ↑                    │
                   │  │ 用户可见且可交互    │
                   │  │                    │
                   ▼  │                    │
                  onPause()   ←────────────┘
                       │
                       ▼
                  onStop()
                       │
                       ▼
                  onDestroy()
```

| 方法 | 触发时机 | 典型用途 |
|---|---|---|
| **onCreate** | Activity 第一次被创建 | setContentView、findViewById、初始化成员变量 |
| **onStart** | Activity 变为**可见** | 启动 UI 相关的动画、广播注册 |
| **onResume** | Activity 获得**焦点**（可交互） | 开启需要前台运行的功能 |
| **onPause** | Activity 失去**焦点** | 暂停前台功能、保存临时数据 |
| **onStop** | Activity **完全不可见** | 释放资源、注销广播 |
| **onRestart** | Activity 从后台**重新启动** | 恢复之前暂停的功能 |
| **onDestroy** | Activity 被**销毁** | 释放 final 资源、关闭连接 |

---

## 三、不同操作下的生命周期调用链

| 用户操作 | 生命周期回调序列 |
|---|---|
| **首次打开 Activity** | `onCreate` → `onStart` → `onResume` |
| **按 Home 键（回桌面）** | `onPause` → `onStop` |
| **从桌面返回** | `onRestart` → `onStart` → `onResume` |
| **跳转到新 Activity** | 当前页：`onPause` → `onStop`，新页：`onCreate` → `onStart` → `onResume` |
| **按返回键（退出）** | `onPause` → `onStop` → `onDestroy` |
| **屏幕旋转（配置变更）** | `onPause` → `onStop` → `onDestroy` → `onCreate` → `onStart` → `onResume` |

---

## 四、LifecycleDemoActivity 完整流程

```
┌─────────────────────────────────────────────────────────────────────────┐
│                  LifecycleDemoActivity 运行                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  首次打开                                                               │
│       │                                                                 │
│       ▼                                                                 │
│  onCreate()                                                             │
│       ├─ addLog("onCreate: Activity被创建")                             │
│       ├─ setContentView(R.layout.activity_lifecycle_demo)              │
│       ├─ findViewById 控件                                              │
│       ├─ btnNext.setOnClickListener → 跳转到 SecondActivity             │
│       ├─ btnFinish.setOnClickListener → finish()                        │
│       └─ savedInstanceState 判断（是否屏幕旋转恢复）                     │
│       │                                                                 │
│       ▼                                                                 │
│  onStart()        → addLog("onStart: Activity变为可见")                  │
│       │                                                                 │
│       ▼                                                                 │
│  onResume()       → addLog("onResume: Activity获得焦点")                 │
│       │                                                                 │
│       │ 用户点击 "跳转"                                                 │
│       ▼                                                                 │
│  onPause()        → addLog("onPause: Activity失去焦点")                 │
│       │                                                                 │
│       ▼                                                                 │
│  SecondActivity.onCreate → SecondActivity.onStart → SecondActivity.onResume │
│       │                                                                 │
│       ▼                                                                 │
│  onStop()         → addLog("onStop: Activity完全不可见")                 │
│       │                                                                 │
│       │ 用户在 SecondActivity 点击 "返回"                              │
│       ▼                                                                 │
│  SecondActivity.onPause → SecondActivity.onStop → SecondActivity.onDestroy │
│       │                                                                 │
│       ▼                                                                 │
│  onRestart()      → addLog("onRestart: Activity重新启动")                │
│       │                                                                 │
│       ▼                                                                 │
│  onStart() → onResume()                                                │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 五、onSaveInstanceState —— 屏幕旋转数据保存

```java
// LifecycleDemoActivity.java:130-134
@Override
protected void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString("log", logBuilder.toString()); // 保存
}
```

```java
// LifecycleDemoActivity.java:77-84
if (savedInstanceState != null) {                    // 恢复
    String savedLog = savedInstanceState.getString("log");
    logBuilder = new StringBuilder(savedLog);
    tvLog.setText(logBuilder.toString());
}
```

**为什么需要它？**

屏幕旋转时，系统会**销毁旧 Activity 并重建新 Activity**，成员变量数据全部丢失。`onSaveInstanceState` 在销毁前被调用，把数据存到 `Bundle` 中，重建时从 `savedInstanceState` 读取。

```
屏幕旋转时的生命周期：

  旧 Activity                          新 Activity
  ═══════════                          ═══════════

  onPause()
  onSaveInstanceState()  ← 保存数据到 Bundle
  onStop()
  onDestroy()
                                        onCreate(savedInstanceState) ← 恢复数据
                                        onStart()
                                        onResume()
```

---

## 六、Intent 显式跳转

```java
// LifecycleDemoActivity.java:62-67
Intent intent = new Intent(LifecycleDemoActivity.this, SecondActivity.class);
intent.putExtra("message", "来自LifecycleDemoActivity的消息");
startActivity(intent);
```

| 概念 | 说明 |
|---|---|
| `Intent(Context, Class)` | 显式 Intent，直接指定目标 Activity 类 |
| `putExtra(key, value)` | 以键值对形式传递数据（类似 Map） |
| `startActivity(intent)` | 告诉系统启动目标 Activity |

---

## 七、finish —— 主动销毁 Activity

```java
// LifecycleDemoActivity.java:73
finish();  // 告诉系统：我不想活了，销毁我吧
```

`finish()` 调用后会依次触发：`onPause` → `onStop` → `onDestroy`

---

## 八、Logcat 日志查看

```java
private static final String TAG = "LifecycleDemo";
Log.d(TAG, "onCreate: Activity被创建");
```

在 Android Studio 底部 **Logcat** 面板中，过滤 TAG 为 `LifecycleDemo` 即可看到实时日志。

| Log 级别 | 方法 | 颜色 | 用途 |
|---|---|---|---|
| Verbose | `Log.v()` | 黑色 | 详细调试 |
| Debug | `Log.d()` | 蓝色 | 普通调试 |
| Info | `Log.i()` | 绿色 | 运行信息 |
| Warning | `Log.w()` | 橙色 | 警告信息 |
| Error | `Log.e()` | 红色 | 错误信息 |

---

## 九、核心要点速查表

| 要点 | 说明 |
|---|---|
| 三个关键阶段 | 创建态（onCreate→onStart→onResume）、销毁态（onPause→onStop→onDestroy）、重新启动（onRestart） |
| onPause → onResume | 成对出现，代表 Activity 前后台切换的关键节点 |
| 配置变更会销毁重建 | 屏幕旋转、语言切换都会触发重新创建 |
| onSaveInstanceState 不是万能的 | 只适合保存轻量数据，大数据用 ViewModel |
| super 不能忘 | 每个 override 方法第一行都必须调用 `super.xxx()` |

---

## 十、chapter02 所有文件一览

| 文件 | 主题 |
|---|---|
| LifecycleDemoActivity.java | Activity 生命周期观察主案例 |
| SecondActivity.java | 生命周期跳转目标页面（接收 Intent 数据） |
| EditActivity.java | 数据回传：编辑页面 |
| DataReturnActivity.java | 数据回传：接收编辑结果 |
| Student.java | Serializable 对象序列化案例 |
| LifecycleDemoNotes.md | 本文档：生命周期知识点 |