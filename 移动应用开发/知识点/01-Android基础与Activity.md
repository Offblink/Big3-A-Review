# Android 基础与 Activity

> 篇目 2/8 · 上一篇：[考试说明与命题清单](00-考试说明与命题清单.md) · 下一篇：[Fragment 与页面通信](02-Fragment与页面通信.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
> 范围：项目基础与加载布局、Activity 生命周期与状态、屏幕旋转、Intent 类型与数据传递。覆盖导言：单选 1/2、多选 1/2、填空 1/2、判断 1/2/10、简答 1（部分）。

---

## 1. 项目基础与加载布局

**考点**：填空 1“在 Activity 当中加载布局文件的方法是什么？”

- Android 四大组件：**Activity**（界面）、**Service**（后台）、**BroadcastReceiver**（广播接收器）、**ContentProvider**（数据共享）。
- 一个 Activity 通常对应一个布局文件，放在 `res/layout/` 下；Activity 必须在 `AndroidManifest.xml` 中注册（否则无法启动）。
- **加载布局**：在 `onCreate()` 里调用 `setContentView(R.layout.xxx)`（参数是布局资源 ID）。这是填空 1 的标准答案。
- 获取控件：`findViewById(R.id.xxx)`；按钮点击：`setOnClickListener(...)`；短提示：`Toast.makeText(context, text, Toast.LENGTH_SHORT).show()`。
- 常见生命周期入口：`onCreate(Bundle savedInstanceState)` 第一行必须 `super.onCreate(savedInstanceState)`。

**代码落点 1：MainActivity 在 onCreate 里 setContentView**

源码：[`MainActivity.java`](<../课堂/android/01/code/MainActivity.java#L19-L31>)　**L19–L31**

```java
    //当Activity创建时,会调用onCreate方法,用于初始化Activity的布局  绑定一个layout的布局文件
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //调用父类的创建方法
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);//绑定布局文件
```

**代码落点 2：ToastActivity 的加载布局、findViewById 与 Toast**

源码：[`ToastActivity.java`](<../课堂/android/01/code/ToastActivity.java#L35-L50>)　**L35–L50**

```java
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 调用父类的onCreate方法
        super.onCreate(savedInstanceState);
        
        // 加载布局文件
        setContentView(R.layout.activity_toast);



        // 初始化控件的内部方法
        initView();

        // 设置按钮点击事件
        setButtonClickListener();
    }
```

源码：[`ToastActivity.java`](<../课堂/android/01/code/ToastActivity.java#L83-L90>)　**L83–L90**

```java
    private void showToast() {
        // 创建并显示Toast
        Toast.makeText(
            this,                    // Context上下文
            "这是一个Toast提示框！",   // 显示的文本内容
            Toast.LENGTH_SHORT       // 显示时长
        ).show();
    }
```

**易错点**

- `setContentView` 里写的是 `R.layout.activity_main`，不是 `R.id.xxx`，也不是布局文件名字符串。
- `findViewById` 只能在 `setContentView` 之后调用，否则返回 null。
- `onCreate` 里不要做耗时操作，否则启动变慢/ANR。

---

## 2. Activity 生命周期

**考点**：单选 1、多选 1、判断 1/10、简答 1。

### 2.1 四种状态与可见性

| 状态 | 描述 | 可见 | 可交互 |
|---|---|---|---|
| **Running（运行中）** | 位于前台，获得焦点 | ✅ | ✅ |
| **Paused（暂停）** | 失去焦点但仍可见（如弹出对话框） | ✅ | ❌ |
| **Stopped（停止）** | 完全不可见，但仍在内存中 | ❌ | ❌ |
| **Destroyed（销毁）** | 被销毁，内存可被回收 | ❌ | ❌ |

**判断题 1 结论**：**Stopped 状态的 Activity 界面不显示在屏幕上**；Paused 状态仍可见（但不可交互）；Destroyed 不可见；Stopped 不可见。

### 2.2 7 个生命周期回调

| 方法 | 调用时机 | 典型用途 |
|---|---|---|
| `onCreate()` | Activity **第一次被创建** | `setContentView`、`findViewById`、初始化成员变量 |
| `onStart()` | Activity **变为可见** | 启动动画、注册广播接收器 |
| `onResume()` | Activity 获得**焦点**、可交互 | 开启前台功能、恢复暂停的操作 |
| `onPause()` | Activity **失去焦点**（仍可能可见） | 保存草稿、暂停动画、释放资源 |
| `onStop()` | Activity **完全不可见** | 保存数据、注销广播、释放重资源 |
| `onRestart()` | 从停止状态**重新启动**（后台回到前台） | 恢复之前停止的功能 |
| `onDestroy()` | Activity **被销毁前** | 释放最终资源、取消网络请求 |

记忆顺序：**创建可见可交互（onCreate → onStart → onResume）→ 失焦不可见（onPause → onStop）→ 销毁（onDestroy）；回前台先 onRestart**。

```mermaid
flowchart TD
  A["onCreate()<br/>第一次被创建"] --> B["onStart()<br/>变为可见"]
  B --> C["onResume()<br/>获得焦点、可交互"]
  C -->|失去焦点| D["onPause()<br/>失去焦点（仍可能可见）"]
  D -->|回到前台| C
  D -->|完全不可见| E["onStop()<br/>完全不可见"]
  E -->|回到前台| F["onRestart()<br/>从停止状态重启"]
  F --> B
  E -->|销毁| G["onDestroy()<br/>被销毁前"]
```

**代码落点 1：7 个回调（LifecycleDemoActivity）**

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L45-L82>)　**L45–L82**

```java
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lifecycle_demo);

        addLog("========================================");
        addLog("onCreate: Activity被创建");
        addLog("========================================");
```

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L84-L121>)　**L84–L121**

```java
    @Override
    protected void onStart() {
        super.onStart();
        addLog("onStart: Activity变为可见（用户可以看到界面）");
    }

    @Override
    protected void onResume() {
        super.onResume();
        addLog("onResume: Activity获得焦点（用户可以操作界面）");
        addLog("----------------------------------------");
    }

    @Override
    protected void onPause() {
        super.onPause();
        addLog("----------------------------------------");
        addLog("onPause: Activity失去焦点（进入后台或跳转）");
    }

    @Override
    protected void onStop() {
        super.onStop();
        addLog("onStop: Activity完全不可见（被覆盖或回到桌面）");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        addLog("onDestroy: Activity被销毁（资源释放）");
        addLog("========================================");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        addLog("onRestart: Activity重新启动（从后台回到前台）");
    }
```

**常见场景调用顺序（必背）**

| 场景 | 执行顺序 |
|---|---|
| 首次打开 Activity | `onCreate → onStart → onResume` |
| A 跳转到 B | A：`onPause → onStop`；B：`onCreate → onStart → onResume`（标准调度中 A 的 `onStop` 常在 B 的 `onResume` 后，考试按“A 先 onPause，B 启动，A 最后 onStop”理解即可） |
| B 按返回键回到 A | B：`onPause → onStop → onDestroy`；A：`onRestart → onStart → onResume`（若 A 未被销毁） |
| 按 Home 回桌面 | `onPause → onStop` |
| 从桌面返回 | `onRestart → onStart → onResume` |
| A 启动 B 再返回 A（多选/单选顺序题） | A 退：`onPause` → B 起：`onCreate → onStart → onResume` → A 隐：`onStop`；返回时 B：`onPause → onStop → onDestroy`，A：`onRestart → onStart → onResume` |
| 按返回键退出 / 调 `finish()` | `onPause → onStop → onDestroy` |
| 屏幕旋转（默认配置变更） | `onPause → onSaveInstanceState → onStop → onDestroy →` 新实例 `onCreate(savedInstanceState) → onStart → onResume` |

> 课件 `LifecycleDemoNotes.md` 对“屏幕旋转”给的是 `onPause → onSaveInstanceState → onStop → onDestroy → onCreate → onStart → onResume`，复习以课件为准；部分新版本系统 `onSaveInstanceState` 可能在 `onStop` 之后回调，不影响答案顺序要点。

**代码落点 2：Activity 跳转与 `finish()`**

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L59-L71>)　**L59–L71**

```java
        // 跳转到SecondActivity
        btnNext.setOnClickListener(v -> {
            addLog("--- 点击跳转按钮 ---");
            Intent intent = new Intent(LifecycleDemoActivity.this, SecondActivity.class);
            intent.putExtra("message", "来自LifecycleDemoActivity的消息");
            startActivity(intent);
        });

        // 销毁当前Activity
        btnFinish.setOnClickListener(v -> {
            addLog("--- 点击关闭按钮 ---");
            finish();
        });
```

### 2.3 屏幕旋转与状态保存

**判断题 10 / 简答 1**：

- 屏幕旋转属于**配置变更（configuration change）**，默认会**销毁并重建** Activity：旧实例走 `onPause → (onSaveInstanceState) → onStop → onDestroy`，新实例走 `onCreate(savedInstanceState) → onStart → onResume`。
- 因此成员变量会丢失；若想保存已有状态，重写 **`onSaveInstanceState(Bundle outState)`** 把数据放进 Bundle，重建时在 **`onCreate(Bundle savedInstanceState)`** 里从 `savedInstanceState` 取出恢复。
- 大数据/业务状态更推荐 `ViewModel`（屏幕旋转不销毁，见 [06 §2](06-RecyclerView与MVVM.md#2-mvvmviewmodel-与-livedata)）。

**代码落点 3：状态保存与恢复**

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L73-L81>)　**L73–L81**

```java
        // 恢复保存的状态（屏幕旋转等配置变化）
        if (savedInstanceState != null) {
            String savedLog = savedInstanceState.getString("log");
            if (savedLog != null) {
                logBuilder = new StringBuilder(savedLog);
                tvLog.setText(logBuilder.toString());
            }
            addLog("onCreate: 已恢复保存的状态（屏幕旋转回来了）");
        }
```

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L123-L131>)　**L123–L131**

```java
    /**
     * 保存Activity状态（屏幕旋转时调用）
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("log", logBuilder.toString());
        addLog("onSaveInstanceState: 状态已保存（应对配置变更）");
    }
```

---

## 3. Intent 与页面通信

**考点**：单选 2、多选 2、填空 2、判断 2。

### 3.1 Intent 类型与启动 Activity

- **Intent 只有两种基本模式/类型（判断 2）**：**显式 Intent** 和 **隐式 Intent**，没有第三种“其他模式”。（另有 `PendingIntent` 等封装概念，但 Intent 本身按目标匹配分显式/隐式。）
- **显式 Intent**：直接指定目标组件的类名，`new Intent(CurrentActivity.this, TargetActivity.class)`；多用于应用内部页面跳转。
- **隐式 Intent**：只指定 `Action`、`Category`、`Data` 等，由系统匹配声明了 `intent-filter` 的组件，如打开网页、拨号、发邮件；目标组件要在 Manifest 注册 `intent-filter`，Android 12+ 还要正确设置 `android:exported`。
- **启动 Activity 的方法**：显式和隐式都用 **`startActivity(intent)`**（填空 2）。需要“等结果返回”时旧写法 `startActivityForResult(intent, requestCode)` 已废弃，新写法 `registerForActivityResult(...).launch(intent)`（见 3.3）。

**代码落点 1：显式 Intent 启动 SecondActivity**

源码：[`LifecycleDemoActivity.java`](<../课堂/android/02/code/LifecycleDemoActivity.java#L60-L65>)　**L60–L65**

```java
        btnNext.setOnClickListener(v -> {
            addLog("--- 点击跳转按钮 ---");
            Intent intent = new Intent(LifecycleDemoActivity.this, SecondActivity.class);
            intent.putExtra("message", "来自LifecycleDemoActivity的消息");
            startActivity(intent);
        });
```

### 3.2 Intent 传递与接收数据

**单选 2**：接收上一个界面通过 Intent 传来的数据，统一先 `getIntent()` 拿到启动当前 Activity 的 Intent，再取 Extra：
- 字符串：`intent.getStringExtra("key")`
- 整数：`intent.getIntExtra("key", 默认值)`
- 布尔：`getBooleanExtra`；数组：`getStringArrayExtra` 等；Bundle：`getExtras()`；对象：`getSerializableExtra` / `getParcelableExtra`。
- 传递时：`intent.putExtra("key", value)`（或 `new Bundle()` + `putXxx` + `intent.putExtras(bundle)`）。

**多选 2：Intent 可以传递的数据类型**

| 可以传 | 说明 |
|---|---|
| Java 基本类型及数组 | `int`/`long`/`double`/`boolean`/`char`/`String` 等及对应数组（`putExtra` 重载） |
| `Bundle` | 键值对容器，`putExtras(Bundle)` |
| `Serializable` 对象 | 实现 `java.io.Serializable` 接口（性能一般） |
| `Parcelable` 对象 | 实现 `android.os.Parcelable` 接口（Android 推荐，性能好） |
| `ArrayList<String>` / `ArrayList<Integer>` / `ArrayList<Parcelable>` 等 | `putStringArrayListExtra`、`putParcelableArrayListExtra` 等 |
| `CharSequence`、`Bitmap`（Parcelable）等 | 对应重载 |

**不可以直接传**：普通未实现 `Serializable`/`Parcelable` 的自定义对象、`View`、数据库连接、文件句柄等；大数据更不应塞 Intent（用 URL/数据库/文件，防 `TransactionTooLargeException`）。

**代码落点 2：接收字符串 Extra**

源码：[`SecondActivity.java`](<../课堂/android/02/code/SecondActivity.java#L41-L47>)　**L41–L47**

```java
        // 接收从LifecycleDemoActivity传递的数据
        Intent intent = getIntent();
        String message = intent.getStringExtra("message");

        // 显示接收到的消息
        TextView tvMessage = findViewById(R.id.tv_message);
        tvMessage.setText("接收到的消息：\n" + message + "\n\n（查看Logcat观察生命周期顺序）");
```

**代码落点 3：接收多个 Extra（String + int）**

源码：[`EditActivity.java`](<../课堂/android/02/code/EditActivity.java#L39-L42>)　**L39–L42**

```java
        // 获取传递过来的当前数据
        Intent intent = getIntent();
        String currentName = intent.getStringExtra("current_name");
        int currentAge = intent.getIntExtra("current_age", 0);
```

### 3.3 返回数据：`setResult` 与 `ActivityResultLauncher`

- 被启动的页面（EditActivity）调用 `setResult(RESULT_OK, resultIntent)` 设置返回数据 + `finish()`；取消时 `setResult(RESULT_CANCELED)`。
- 发起方（DataReturnActivity）用 `registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {...})` 注册回调，再用 `launcher.launch(intent)` 启动；回调里 `result.getResultCode()`、`result.getData()` 取回数据。

**代码落点 4：设置返回结果**

源码：[`EditActivity.java`](<../课堂/android/02/code/EditActivity.java#L93-L100>)　**L93–L100**

```java
            // 校验通过，返回数据给上一个Activity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("name", name);
            resultIntent.putExtra("age", age);
            setResult(RESULT_OK, resultIntent); // 传递数据给上一个Activity ,记录一个RESULT_OK的结果码

            Toast.makeText(this, "✅ 保存成功！", Toast.LENGTH_SHORT).show();
            finish(); // 关闭当前Activity，返回上一个Activity
```

**代码落点 5：新版 API 注册回调并启动**

源码：[`DataReturnActivity.java`](<../课堂/android/02/code/DataReturnActivity.java#L45-L70>)　**L45–L70**

```java
    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        // 检查返回结果是否成功
                        if (result.getResultCode() == RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                // 读取返回的数据
                                String name = data.getStringExtra("name");
                                int age = data.getIntExtra("age", 0);

                                // 更新本地数据
                                currentName = name;
                                currentAge = age;

                                // 更新界面显示
                                tvName.setText("姓名：" + name);
                                tvAge.setText("年龄：" + age + "岁");

                                Toast.makeText(this, "✅ 信息已更新！", Toast.LENGTH_SHORT).show();
                            }
                        } else if (result.getResultCode() == RESULT_CANCELED) {
                            Toast.makeText(this, "❌ 编辑已取消", Toast.LENGTH_SHORT).show();
                        }
                    });
```

源码：[`DataReturnActivity.java`](<../课堂/android/02/code/DataReturnActivity.java#L85-L95>)　**L85–L95**

```java
        // 编辑按钮点击
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DataReturnActivity.this, EditActivity.class);

            // 传递当前数据，让编辑页面回显
            intent.putExtra("current_name", currentName);
            intent.putExtra("current_age", currentAge);

            // 启动编辑页面，等待返回结果
            editLauncher.launch(intent);
        });
```

---

## 4. Activity 启动模式（课件补充）

在 `AndroidManifest.xml` 的 `<activity android:launchMode="...">` 设置：

| 模式 | 行为要点 |
|---|---|
| `standard` | 默认；每次启动都新建实例压入任务栈 |
| `singleTop` | 栈顶已是该 Activity 则复用并回调 `onNewIntent`，否则新建 |
| `singleTask` | 任务栈内已有该实例则清除其上方 Activity 并复用（`onNewIntent`） |
| `singleInstance` | 独占一个任务栈，全局只有一个实例 |

课件 `02-Activity组件与页面通信.html` 有四种模式表；本次录音未单独点出，作为选择题干扰项准备。

---

## 5. 易错点与命题对照

- **7 个回调**名字别写少：`onRestart` 常漏；`onCreate` 不是“开始”，`onStart` 才是可见，`onResume` 才是可交互。
- **Stopped vs Paused**：Paused 可见不可交互；Stopped 完全不可见但仍可能在内存中；Destroyed 才销毁。
- **屏幕旋转**：默认销毁重建；`onSaveInstanceState(Bundle)` 保存、`onCreate(savedInstanceState)` 恢复；`ViewModel` 跨配置变更保留（不是“永远不会销毁”，进程被杀仍会丢）。
- **Intent 只有显式/隐式两种**；显式和隐式启动 Activity 都调用 `startActivity`。
- **接收数据**：`getIntent()` 不能漏；`getIntExtra("key", 0)` 第二个参数是默认值。
- 返回数据要先 `setResult` 再 `finish()`；发起方要在 `onCreate` 之前/之内注册 Launcher（示例中作为成员变量初始化）。

**本文件对应题号**：单选 1、2；多选 1、2；填空 1、2；判断 1、2、10；简答 1（`LifecycleDemoActivity` 生命周期部分，完整答题见 [07](07-简答源码精读.md)）。

---

> 上一篇：[考试说明与命题清单](00-考试说明与命题清单.md) · 下一篇：[Fragment 与页面通信](02-Fragment与页面通信.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
