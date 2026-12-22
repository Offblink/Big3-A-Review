# 教学知识点：Service 组件（ServiceActivity + DemoService）

---

## 一、Service 是什么

**Service 是 Android 四大组件之一，用于在后台执行长时间运行的操作。**

核心特点：
- **没有界面**，不直接与用户交互
- **运行在主线程**（需要在子线程做耗时操作）
- **生命周期独立**，Activity 销毁后 Service 仍可运行
- 两种启动方式：**Started Service**（启动式）和 **Bound Service**（绑定式）

---

## 二、Manifest 配置

```xml
<!-- AndroidManifest.xml:82-90 -->
<activity android:name=".chapter05.ServiceActivity" 
          android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>

<service android:name=".chapter05.DemoService" 
         android:exported="false" />
```

**关键点**：
- ServiceActivity 是 App 的**启动入口**（LAUNCHER）
- DemoService 在 Manifest 中静态注册，但使用时可动态决定 Started / Bound 模式
- `exported="false"` 表示 DemoService 不对外暴露，只允许本 App 访问

---

## 三、Service 两种启动方式对比

| 对比项 | Started Service（启动式） | Bound Service（绑定式） |
|---|---|---|
| 启动方法 | `startService(intent)` | `bindService(intent, connection, flags)` |
| 销毁方法 | `stopService(intent)` / `stopSelf()` | `unbindService(connection)` |
| 生命周期 | Activity 销毁后 Service **继续运行** | Activity 销毁时 Service **自动解绑** |
| 通信方式 | **无直接通信**（Intent 传启动参数） | **双向通信**（通过 Binder 拿 Service 实例） |
| 回调方法 | `onStartCommand()` | `onBind()` / `onUnbind()` |
| 适用场景 | 后台下载、播放音乐、定时任务 | 需要实时调用方法、获取数据 |
| DemoService 体现 | `btnStartService` | `btnBindService` + `btnCallService` |

---

## 四、完整流程图解

### 4.1 Started Service 流程

```
┌─────────────────────────────────────────────────────────────────────────┐
│                   按钮：▶️ 启动Service（Started）                       │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ServiceActivity                                                        │
│       │                                                                 │
│       │ 点击 "▶️ 启动Service"                                          │
│       ▼                                                                 │
│  Intent intent = new Intent(this, DemoService.class);                   │
│  intent.putExtra("action", "来自Activity的任务");                       │
│  startService(intent);                                                  │
│       │                                                                 │
│       ▼                                                                 │
│  Android 系统 ActivityManager                                           │
│       │                                                                 │
│       │ 第一次启动？                                                    │
│       ├─ 是 ─→ DemoService.onCreate()                                  │
│       └─ 否 ─→ 跳过 onCreate                                           │
│       │                                                                 │
│       ▼                                                                 │
│  DemoService.onStartCommand(intent, flags, startId)                     │
│       │                                                                 │
│       │ 取出参数: intent.getStringExtra("action")                       │
│       │ → "来自Activity的任务"                                          │
│       │                                                                 │
│       ▼                                                                 │
│  开启子线程模拟后台任务                                                  │
│  new Thread(() -> {                                                     │
│      Thread.sleep(3000);   // 睡 3 秒                                   │
│  }).start();                                                            │
│       │                                                                 │
│       │ Activity 此时退出 → Service 仍在后台跑 3 秒                    │
│       │                                                                 │
│       ▼                                                                 │
│  return START_STICKY;   ← 被杀后自动重启                                │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### 4.2 Bound Service 流程

```
┌─────────────────────────────────────────────────────────────────────────┐
│                   按钮：🔗 绑定Service（Bound）                         │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ServiceActivity                                                        │
│       │                                                                 │
│       │ 点击 "🔗 绑定Service"（第一次）                                  │
│       ▼                                                                 │
│  bindService(intent, connection, BIND_AUTO_CREATE);                    │
│       │                                                                 │
│       ▼                                                                 │
│  DemoService.onCreate()                                                 │
│       │                                                                 │
│       ▼                                                                 │
│  DemoService.onBind(intent) → 返回 LocalBinder 实例                     │
│       │                                                                 │
│       ▼                                                                 │
│  ServiceConnection.onServiceConnected() 回调                            │
│       │                                                                 │
│       ▼                                                                 │
│  DemoService.LocalBinder binder = (DemoService.LocalBinder) service;    │
│  demoService = binder.getService();   ← 拿到 Service 实例！             │
│  isBound = true;                                                        │
│       │                                                                 │
│       │                                                                 │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  按钮：📞 调用Service方法（绑定成功后可用）                       │   │
│  ├─────────────────────────────────────────────────────────────────┤   │
│  │                                                                 │   │
│  │  demoService.getRandomNumber()   → 返回 0~99 随机数             │   │
│  │  demoService.getStatus()         → 返回 "Service运行中..."      │   │
│  │                                                                 │   │
│  │  tvServiceInfo 显示结果                                         │   │
│  │                                                                 │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│       │                                                                 │
│       │ 再次点击 "🔗 绑定Service" → 变为 "解绑Service"                   │
│       ▼                                                                 │
│  unbindService(connection);                                             │
│  isBound = false;                                                       │
│       │                                                                 │
│       ▼                                                                 │
│  DemoService.onUnbind()                                                 │
│  DemoService.onDestroy()                                                │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 五、DemoService 生命周期对比

```
              Started 模式                    Bound 模式
              ═══════════                    ═══════════

  startService()                            bindService()
       │                                        │
       ▼                                        ▼
  onCreate()  ◄── 第一次都会调用 ──►        onCreate()
       │                                        │
       ▼                                        ▼
  onStartCommand()                         onBind() → 返回 Binder
       │                                        │
       │   后台执行任务                         │  建立连接通道
       │                                        │
       │                               ┌────────┴────────┐
       │                               ▼                 ▼
       │                     调用公开方法           unbindService()
       │                               │                 │
       │                               │                 ▼
       │                               │            onUnbind()
       │                               │                 │
       ▼                               ▼                 ▼
  stopService() / stopSelf()                                    onDestroy()
       │
       ▼
  onDestroy()
```

**DemoService 完整生命周期回调表**

| 回调方法 | 触发时机 | 所属模式 | DemoService 中的作用 |
|---|---|---|---|
| `onCreate()` | Service 第一次被创建 | 两种共用 | 初始化（创建 Random 对象） |
| `onStartCommand()` | `startService()` 调用时 | Started | 接收启动参数，开启后台线程 |
| `onBind()` | `bindService()` 调用时 | Bound | 返回 LocalBinder 给 Activity |
| `onUnbind()` | `unbindService()` 调用时 | Bound | 解绑回调 |
| `onDestroy()` | Service 被销毁 | 两种共用 | 资源释放 |

---

## 六、ServiceActivity 关键代码解析

### 6.1 ServiceConnection（绑定回调）

```java
// ServiceActivity.java:35-49
private ServiceConnection connection = new ServiceConnection() {
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        // ① Binder 转换：把通用 IBinder 强转成 DemoService.LocalBinder
        DemoService.LocalBinder binder = (DemoService.LocalBinder) service;
        // ② 通过 Binder 拿到 DemoService 实例
        demoService = binder.getService();
        isBound = true;
        Toast.makeText(ServiceActivity.this, "✅ Service已绑定", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        // Service 异常断开时回调（正常 unbindService 不会触发这个）
        isBound = false;
        Toast.makeText(ServiceActivity.this, "❌ Service已断开", Toast.LENGTH_SHORT).show();
    }
};
```

### 6.2 DemoService.LocalBinder（Binder 内部类）

```java
// DemoService.java:36-40
public class LocalBinder extends Binder {
    public DemoService getService() {
        return DemoService.this;   // 返回外部 Service 实例
    }
}
```

**Binder 是什么？**
- Binder 是 Android 的 **跨进程通信机制（IPC）**
- 本项目中 Activity 和 Service 在**同一个进程**，所以 Binder 只是简单的内部类返回实例
- 如果跨进程，Binder 会通过 IPC 机制传递方法调用

### 6.3 onDestroy 中确保解绑

```java
// ServiceActivity.java:97-105
@Override
protected void onDestroy() {
    super.onDestroy();
    if (isBound) {
        unbindService(connection);   // 防止 Activity 销毁时 Service 泄漏
        isBound = false;
    }
}
```

---

## 七、Started Service 的返回值

```java
// DemoService.java:70
return START_STICKY;
```

| 常量 | 含义 |
|---|---|
| `START_STICKY` | Service 被系统杀掉后**自动重启**，但 Intent 为 null |
| `START_NOT_STICKY` | Service 被杀后**不重启**，等下次有人主动启动 |
| `START_REDELIVER_INTENT` | Service 被杀后**重启并重传最后一个 Intent** |

DemoService 选 `START_STICKY` → 适合需要持续运行的后台任务。

---

## 八、ServiceActivity 中三个按钮的依赖关系

```
  三个按钮的执行顺序：

  ▶️ 启动Service          → 独立使用，可单独触发
      │
      ▼
  🔗 绑定Service          → 必须先点（建立通信通道）
      │
      ▼
  📞 调用Service方法      → 必须绑定后才能用，否则 Toast 提示 ⚠️
```

---

## 九、核心要点速查表

| 要点 | 说明 |
|---|---|
| Service 运行在主线程 | 耗时操作必须开子线程，否则 ANR |
| Binder 是关键 | Bound Service 通过 Binder 让 Activity 拿到 Service 实例 |
| unbindService 必须调用 | Activity 销毁前一定要解绑，否则会崩溃 |
| onServiceDisconnected | 只在异常断开时回调，正常解绑走 onUnbind |
| START_STICKY | 被杀后自动重启，适合常驻后台场景 |
| bindService 的 flags | 常用 `BIND_AUTO_CREATE`：如果 Service 没创建则自动创建 |

---

## 十、Service vs BroadcastReceiver 对比

| 对比项 | Service | BroadcastReceiver |
|---|---|---|
| **作用** | 后台执行长时间任务 | 接收消息通知 |
| **是否有界面** | ❌ | ❌ |
| **运行时长** | 可长期运行 | `onReceive()` 10 秒限制 |
| **通信方式** | Binder / 广播 / Messenger | 广播本身就是通信方式 |
| **触发方式** | Activity 启动/绑定 | 系统/应用发送广播 |
| **Activity 销毁后** | Started 模式继续运行 | 动态注册的自动失效 |

---

## 十一、chapter05 所有教学文档索引

| 文件 | 主题 |
|---|---|
| BroadcastDemoNotes.md | BroadcastActivity + 广播机制总览 |
| CustomBroadcastDemoNotes.md | CustomBroadcastActivity + 内部类 Receiver |
| ServiceDemoNotes.md | ServiceActivity + Service 组件 |