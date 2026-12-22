# 教学知识点：Android 广播机制（BroadcastReceiver）

---

## 一、什么是广播

**广播是 Android 四大组件之一（BroadcastReceiver），用于在不同组件之间传递消息。**

核心思想：**发送方发消息不指定接收方，所有匹配的组件都能收到**

```
发送方 ──sendBroadcast()──→ Android 系统 ──分发──→ 所有匹配的接收方
                                  │
                                  ▼
                         BroadcastManager（系统服务）
```

---

## 二、广播的分类

### 分类 1：按注册方式

| 类型 | 注册位置 | 生命周期 | 适用场景 |
|---|---|---|---|
| **静态注册** | AndroidManifest.xml 中写 `<receiver>` | App 未启动也能收到 | 开机自启、系统事件等常驻监听 |
| **动态注册** | 代码中调用 `registerReceiver()` | 跟随注册它的组件（如 Activity） | 临时监听、仅前台需要时 |

### 分类 2：按发送方式

| 类型 | 定义方式 | 特点 |
|---|---|---|
| **隐式广播** | 只指定 Action，不指定具体类 | 一对多，发送方不关心谁接收 |
| **显式广播** | 直接指定目标组件类 | 一对一，只有目标能收到 |

### 分类 3：按广播类型

| 类型 | 发送方法 | 特点 |
|---|---|---|
| **普通广播** | `sendBroadcast()` | 所有接收器同时收到，不可拦截 |
| **有序广播** | `sendOrderedBroadcast()` | 按优先级依次传递，可拦截/修改 |

---

## 三、BroadcastActivity 中的广播分类

| 维度 | BroadcastActivity 的选择 | 原因 |
|---|---|---|
| 注册方式 | **动态注册** | Android 7.0+ 禁止静态注册 `CONNECTIVITY_CHANGE` |
| 发送方式 | **隐式广播** | 解耦设计，发送方不关心接收方 |
| 广播类型 | **普通广播** | 不需要有序拦截，简单高效 |
| 内容来源 | **系统广播** + **自定义广播** | 分别演示两种来源 |

---

## 四、BroadcastActivity 广播流程图解

```
                              AndroidManifest.xml
                              ═══════════════════
                              <activity name=".chapter05.BroadcastActivity" />
                              <activity name=".chapter05.CustomBroadcastActivity" />
                              （无 <receiver> 标签 → 全部动态注册）


┌─────────────────────────────────────────────────────────────────────────┐
│                      链路 A：接收系统广播                               │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  BroadcastActivity 进入前台                                             │
│       │                                                                 │
│       ▼                                                                 │
│  onStart()                                                              │
│       │                                                                 │
│       ▼                                                                 │
│  ① NetworkReceiver receiver = new NetworkReceiver();                   │
│  ② IntentFilter filter = new IntentFilter(                              │
│         "android.net.conn.CONNECTIVITY_CHANGE");                        │
│  ③ registerReceiver(receiver, filter);   ← 向系统注册                  │
│       │                                                                 │
│       │         ← Activity 在前台期间持续监听 ─→                        │
│       │                                                                 │
│       │              系统网络变化                                        │
│       │                   │                                             │
│       │                   ▼                                             │
│       │           BroadcastManager 分发给匹配的接收器                     │
│       │                   │                                             │
│       │                   ▼                                             │
│       │           NetworkReceiver.onReceive() 回调                      │
│       │                   │                                             │
│       │                   ▼                                             │
│       │           ConnectivityManager 查询网络状态                       │
│       │                   │                                             │
│       │                   ▼                                             │
│       │           Toast 提示 "🌐 网络已连接" / "⚠️ 网络已断开"           │
│       │                                                                 │
│  BroadcastActivity 离开前台                                             │
│       │                                                                 │
│       ▼                                                                 │
│  onStop() → unregisterReceiver(receiver)   ← 必须注销，防内存泄漏       │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘


┌─────────────────────────────────────────────────────────────────────────┐
│                      链路 B：发送自定义广播                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  用户点击按钮                                                           │
│       │                                                                 │
│       ▼                                                                 │
│  BroadcastActivity（5秒延迟后）                                         │
│       │                                                                 │
│       ▼                                                                 │
│  ① Intent intent = new Intent("com.and01.CUSTOM_BROADCAST");            │
│  ② intent.putExtra("message", "这是自定义广播消息");                    │
│  ③ sendBroadcast(intent);   ← 发出隐式普通广播                         │
│       │                                                                 │
│       ▼                                                                 │
│  Android 系统 BroadcastManager                                          │
│       │                                                                 │
│       │ 匹配 IntentFilter: com.and01.CUSTOM_BROADCAST                   │
│       ▼                                                                 │
│  CustomBroadcastActivity 中的 CustomReceiver                            │
│       │                                                                 │
│       ▼                                                                 │
│  onReceive() 回调                                                       │
│       │                                                                 │
│       ▼                                                                 │
│  String message = intent.getStringExtra("message");                     │
│       │                                                                 │
│       ▼                                                                 │
│  tvBroadcast.setText("✅ 收到自定义广播！\n\n消息内容：\n" + message);   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 五、动态注册广播的标准模板

```java
public class MyActivity extends AppCompatActivity {

    private BroadcastReceiver myReceiver;

    @Override
    protected void onStart() {
        super.onStart();
        // ① 创建接收器实例
        myReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                // ④ 收到广播后的处理逻辑
                String data = intent.getStringExtra("key");
            }
        };
        // ② 创建过滤器，指定要监听的 Action
        IntentFilter filter = new IntentFilter("com.example.ACTION_NAME");
        // ③ 注册
        registerReceiver(myReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // ⑤ 必须注销！防止内存泄漏
        if (myReceiver != null) {
            unregisterReceiver(myReceiver);
            myReceiver = null;
        }
    }
}
```

---

## 六、静态注册广播的模板（对比用）

```xml
<!-- AndroidManifest.xml -->
<receiver
    android:name=".MyStaticReceiver"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
    </intent-filter>
</receiver>
```

```java
public class MyStaticReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // App 未启动时也能收到，系统自动实例化接收器
    }
}
```

---

## 七、发送广播的两种方式

```java
// 隐式广播（推荐，解耦）
Intent intent = new Intent("com.example.MY_ACTION");
intent.putExtra("data", "hello");
sendBroadcast(intent);

// 显式广播（指定接收方）
Intent intent = new Intent(this, TargetReceiver.class);
intent.putExtra("data", "hello");
sendBroadcast(intent);
```

---

## 八、核心要点速查表

| 要点 | 说明 |
|---|---|
| 注册 → 注销 必须成对 | 动态注册的接收器一定要在对应生命周期注销 |
| Action 是匹配的关键 | 发送方和接收方靠 Action 字符串匹配 |
| onReceive 有 10 秒限制 | 广播接收器里不能做耗时操作，超过 10 秒会被系统杀死 |
| Android 8.0+ 限制 | 静态注册只允许少数系统广播，大部分必须动态注册 |
| ContextCompat 兼容 | 推荐用 `ContextCompat.registerReceiver()` 兼容 Android 14+ |

---

## 九、BroadcastActivity 知识点总结

| 代码位置 | 学到什么 |
|---|---|
| `onStart()` 中 `registerReceiver()` | 动态注册的时机 |
| `onStop()` 中 `unregisterReceiver()` | 动态注册必须注销 |
| `new Intent("com.and01.CUSTOM_BROADCAST")` | 隐式广播的写法 |
| `intent.putExtra()` / `intent.getStringExtra()` | Intent 携带数据 |
| `new IntentFilter(Action)` | 过滤器的作用 |
| `NetworkReceiver.ACTION` | 系统广播 Action |

---

## 十、四大组件关系图

```
        Android 四大组件
        ═══════════════
    ┌─────────┐  ┌──────────────┐  ┌────────┐  ┌──────────┐
    │Activity │  │Broadcast     │  │Service │  │Content   │
    │         │  │Receiver      │  │        │  │Provider  │
    ├─────────┤  ├──────────────┤  ├────────┤  ├──────────┤
    │ 界面交互 │  │ 消息传递     │  │后台任务│  │数据共享  │
    └────┬────┘  └──────┬───────┘  └───┬────┘  └──────────┘
         │              │              │
         │  启动/绑定    │  广播通知     │  启动/绑定
         ▼              ▼              ▼
    ServiceActivity  BroadcastActivity  DemoService
    CustomBroadcast  NetworkReceiver   ← 后台干活
    Activity
```

---

## 十一、chapter05 所有文件一览

| 文件 | 类型 | 作用 |
|---|---|---|
| BroadcastActivity.java | Activity | 演示动态注册广播 + 发送自定义广播 |
| CustomBroadcastActivity.java | Activity | 演示接收自定义广播（动态注册内部类接收器） |
| NetworkReceiver.java | BroadcastReceiver | 监听系统网络状态变化 |
| ServiceActivity.java | Activity | 演示 Service 的 Started + Bound 两种模式 |
| DemoService.java | Service | 可启动可绑定的后台服务（含公开方法供外部调用） |
| BroadcastDemoNotes.md | 本文档 | 广播机制教学知识点汇总 |