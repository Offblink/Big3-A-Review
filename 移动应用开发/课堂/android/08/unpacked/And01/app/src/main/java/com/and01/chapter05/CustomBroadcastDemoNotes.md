# 教学知识点：自定义广播接收（CustomBroadcastActivity）

---

## 一、CustomBroadcastActivity 是什么

**CustomBroadcastActivity 是"自定义广播"的接收方演示页面**，核心作用是：

1. 动态注册一个**内部类广播接收器**来监听指定的自定义 Action
2. 展示如何通过 Intent 取出广播携带的数据
3. 同时也可以自己发送广播（自收发测试）

---

## 二、Manifest 配置

```xml
<!-- AndroidManifest.xml:78-80 -->
<activity android:name=".chapter05.CustomBroadcastActivity" android:exported="false" >
</activity>
```

**关键点**：
- CustomBroadcastActivity 在 Manifest 中注册
- ❌ **没有 `<receiver>` 标签** → 广播接收器全部用**动态注册**

---

## 三、CustomBroadcastActivity 完整流程图解

```
                              AndroidManifest.xml
                              ═══════════════════
                              <activity name=".chapter05.CustomBroadcastActivity" />
                              （无 <receiver> → 动态注册）


┌─────────────────────────────────────────────────────────────────────────┐
│                      链路：接收自定义广播                               │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  CustomBroadcastActivity 进入前台（可见）                               │
│       │                                                                 │
│       ▼                                                                 │
│  onStart()                                                              │
│       │                                                                 │
│       ▼                                                                 │
│  ① receiver = new CustomReceiver();                                    │
│     （CustomReceiver 是 Activity 的私有内部类）                        │
│                                                                         │
│  ② IntentFilter filter = new IntentFilter(                              │
│         "com.and01.CUSTOM_BROADCAST");                                  │
│                                                                         │
│  ③ ContextCompat.registerReceiver(this, receiver, filter,               │
│         ContextCompat.RECEIVER_NOT_EXPORTED);                           │
│     （向系统注册，声明接收器不对其他 App 暴露）                         │
│       │                                                                 │
│       │         ← Activity 在前台期间持续监听 ─→                        │
│       │                                                                 │
│       │              广播源（两种可能）                                  │
│       │                   │                                             │
│       │     ┌─────────────┴─────────────┐                              │
│       │     ▼                           ▼                              │
│       │  BroadcastActivity       CustomBroadcastActivity 自己           │
│       │  点击发送按钮             点击发送按钮                           │
│       │     │                           │                               │
│       │     └─────────────┬─────────────┘                              │
│       │                   │                                             │
│       │                   ▼                                             │
│       │  系统 BroadcastManager 匹配 Action                               │
│       │                   │                                             │
│       │                   ▼                                             │
│       │           CustomReceiver.onReceive() 回调                       │
│       │                   │                                             │
│       │                   ▼                                             │
│       │  String message = intent.getStringExtra("message");             │
│       │                   │                                             │
│       │                   ▼                                             │
│       │  tvBroadcast.setText("✅ 收到自定义广播！\n\n消息内容：\n"       │
│       │                    + message);                                  │
│       │                                                                 │
│  CustomBroadcastActivity 离开前台（不可见）                              │
│       │                                                                 │
│       ▼                                                                 │
│  onStop() → unregisterReceiver(receiver)   ← 注销，防内存泄漏           │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘


┌─────────────────────────────────────────────────────────────────────────┐
│                      额外功能：自收发测试                               │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  用户点击 "📢 发送自定义广播" 按钮                                     │
│       │                                                                 │
│       ▼                                                                 │
│  Intent intent = new Intent("com.and01.CUSTOM_BROADCAST");              │
│  intent.putExtra("message", "自定义广播消息 - " + System.currentTimeMillis())│
│  sendBroadcast(intent);                                                 │
│       │                                                                 │
│       ▼                                                                 │
│  同一个 CustomReceiver 刚注册好 → 立刻收到自己发出的广播               │
│       │                                                                 │
│       ▼                                                                 │
│  tvBroadcast 从 "📢 已发送广播" → 变为 "✅ 收到自定义广播！"            │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 四、CustomBroadcastActivity 中的关键代码解析

### 4.1 内部类 Receiver

```java
// CustomBroadcastActivity.java:68-74
private class CustomReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra("message");
        tvBroadcast.setText("✅ 收到自定义广播！\n\n消息内容：\n" + message);
    }
}
```

**为什么用内部类？**
- 可以直接访问外部 Activity 的成员变量（如 `tvBroadcast`），不需要额外传参
- 逻辑上这个接收器只服务于当前 Activity，不对外暴露

### 4.2 ContextCompat.registerReceiver（兼容性写法）

```java
// CustomBroadcastActivity.java:57
ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
```

对比传统写法：`registerReceiver(receiver, filter)`

| 对比 | 传统写法 | ContextCompat 写法 |
|---|---|---|
| Android 13+ | 可能报错 | ✅ 兼容 |
| RECEIVER_NOT_EXPORTED | 无 | ✅ 声明不对外暴露，防安全风险 |
| 推荐程度 | 旧 | 新 |

### 4.3 注册与注销的生命周期绑定

```java
@Override
protected void onStart() {          // Activity 可见时注册
    super.onStart();
    receiver = new CustomReceiver();
    IntentFilter filter = new IntentFilter("com.and01.CUSTOM_BROADCAST");
    ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
}

@Override
protected void onStop() {           // Activity 不可见时注销
    super.onStop();
    if (receiver != null) {
        unregisterReceiver(receiver);
    }
}
```

**为什么选 onStart/onStop 而不是 onCreate/onDestroy？**

| 生命周期 | Activity 状态 | 是否需要监听 |
|---|---|---|
| onCreate | 不可见 | ❌ |
| **onStart** | **可见但不在前台** | **✅ 开始注册** |
| onResume | 可见且在前台 | ✅ 持续监听 |
| onPause | 失去焦点但仍可见 | ✅ 持续监听 |
| **onStop** | **不可见** | **✅ 立即注销** |
| onDestroy | 销毁 | ❌ 已在 onStop 注销 |

**最佳实践**：动态注册的广播接收器应该绑定到 Activity **可见**的那段生命周期（onStart ~ onStop），而不是整个生命周期。

---

## 五、CustomBroadcastActivity 的广播分类

| 维度 | 选择 | 原因 |
|---|---|---|
| 注册方式 | **动态注册** | Activity 不需要在后台接收，仅可见时监听 |
| 发送方式 | **隐式广播** | 只指定 Action，不指定具体发送方 |
| 广播类型 | **普通广播** | 不需要有序拦截 |
| Receiver 位置 | **Activity 内部私有类** | 直接访问 UI，逻辑封装在 Activity 内部 |
| API 写法 | **ContextCompat** | 兼容 Android 13+ 的 exported 安全要求 |

---

## 六、BroadcastActivity vs CustomBroadcastActivity 对比

| 对比项 | BroadcastActivity | CustomBroadcastActivity |
|---|---|---|
| 角色 | **发送方** + **系统广播接收方** | **自定义广播接收方** + **自收发测试** |
| 监听的 Action | `android.net.conn.CONNECTIVITY_CHANGE` | `com.and01.CUSTOM_BROADCAST` |
| Receiver 位置 | 外部类 `NetworkReceiver` | 内部类 `CustomReceiver` |
| 注册 API | 传统 `registerReceiver()` | `ContextCompat.registerReceiver()` |
| 数据反馈 | Toast | TextView |
| 发送功能 | 有（延迟 5 秒） | 有（自收发） |
| 接收功能 | 有（系统广播） | 有（自定义广播） |
| 设计侧重 | **动态注册流程 + 系统广播** | **内部类 Receiver + 自定义广播** |

---

## 七、核心要点速查表

| 要点 | 说明 |
|---|---|
| 内部类 Receiver | 直接访问外部 Activity 成员，逻辑内聚 |
| onStart/onStop 配对 | Activity 可见期间才注册，节省资源 |
| ContextCompat.RECEIVER_NOT_EXPORTED | 声明接收器不对其他 App 暴露，防安全风险 |
| putExtra / getStringExtra | Intent 携带和取出数据的标准方式 |
| 自收发测试 | 同一个页面既发送又接收，可独立验证 |
| 必须注销 | 动态注册的 Receiver 必须在生命周期结束前注销，否则内存泄漏 |

---

## 八、运行操作指南

```
操作 1：跨页面收发（方式 A）
════════════════════════════
  ① 打开 CustomBroadcastActivity
  ② 点击 "🚀 跳转到 BroadcastActivity"
  ③ 在 BroadcastActivity 点击 "📢 发送自定义广播"（5秒延迟）
  ④ 倒计时期间，点击 "🔙 跳转到 CustomBroadcastActivity"
  ⑤ 5秒到 → 收到广播 → tvBroadcast 显示结果 ✅


操作 2：自收发测试（方式 B，最快）
══════════════════════════════════
  ① 打开 CustomBroadcastActivity
  ② 直接点击 "📢 发送自定义广播"
  ③ tvBroadcast 先显示 "📢 已发送广播"
  ④ 瞬间变为 "✅ 收到自定义广播！" + 带时间戳的消息 ✅
```

---

## 九、chapter05 所有教学文档索引

| 文件 | 主题 |
|---|---|
| BroadcastDemoNotes.md | BroadcastActivity + 广播机制总览 |
| CustomBroadcastDemoNotes.md | CustomBroadcastActivity + 内部类 Receiver |
| ServiceDemoNotes.md | ServiceActivity + Service 组件 |