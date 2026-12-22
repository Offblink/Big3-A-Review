# 广播与 Service

> 篇目 5/8 · 上一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · 下一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
> 范围：BroadcastReceiver 分类、静态/动态注册、自定义广播、onReceive 线程；Service 特征、Started/Bound 生命周期、Binder。覆盖导言：单选 6/7/8/9、多选 5/6/7、填空 7/8、判断 6/7。

---

## 1. BroadcastReceiver（广播接收器）

**考点**：单选 8/9、多选 6/7、填空 8、判断 7。

### 1.1 广播的分类

**多选 6“广播的分类/类型有哪些”**——按不同维度分类：

| 分类维度 | 类型 | 说明 |
|---|---|---|
| 按**注册方式** | **静态注册** | 在 `AndroidManifest.xml` 中用 `<receiver>` 声明；应用未启动也可能收到；Android 8.0 后大部分隐式广播受限 |
| | **动态注册** | 代码中 `registerReceiver(receiver, intentFilter)`；跟随注册它的组件（Activity/Fragment）生命周期 |
| 按**发送方式/目标** | **标准广播（普通广播）** | `sendBroadcast()`；**无序**、所有接收器几乎同时收到、**不可拦截**、不能向下一接收器传递结果、效率高 |
| | **有序广播** | `sendOrderedBroadcast()`；按优先级（`priority`）依次接收、可调用 `abortBroadcast()` 拦截、可向下一接收器传递结果、效率较低 |
| 按**接收范围** | **全局广播** | 可跨应用/系统范围发送 |
| | **本地广播** | `LocalBroadcastManager`（已弃用），仅应用内传播，更安全高效 |
| 按**来源** | **系统广播** | 如开机 `BOOT_COMPLETED`、网络变化 `CONNECTIVITY_CHANGE`、电量低等 |
| | **自定义广播** | 应用自定义 Action（如 `com.and01.CUSTOM_BROADCAST`），自己发送自己/其他组件接收 |
| 按**目标是否明确** | **显式广播** | 指定目标组件类 |
| | **隐式广播** | 只指定 Action，由系统匹配所有匹配的接收器 |

> 若多选考“类型”选项出现 **标准广播、有序广播、系统广播、自定义广播、本地广播、静态注册、动态注册**，按上表能归类的都算正确描述；注意题干问的是“分类/类型”还是“注册方式”。

**代码落点 1：发送标准广播**

源码：[`BroadcastActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/BroadcastActivity.java#L69-L84>)　**L69–L84**

```java
        // 发送自定义广播（5秒延迟，确保接收方已就绪）
        btnSendCustom.setOnClickListener(v -> { //点击发送按钮后，发送自定义广播
            Handler handler = new Handler(Looper.getMainLooper());
            for (int i = 5; i >= 1; i--) {
                final int count = i;
                handler.postDelayed(() -> Toast.makeText(BroadcastActivity.this,
                        "倒计时：" + count + " 秒后发送广播", Toast.LENGTH_SHORT).show(),
                        (5 - i) * 1000L);
            } //延迟5秒发送广播
            handler.postDelayed(() -> {
                Intent intent = new Intent("com.and01.CUSTOM_BROADCAST");//起了一个隐式广播的名字,自定义的广播名称
                intent.putExtra("message", "这是自定义广播消息（延迟5秒发送）");
                sendBroadcast(intent);
                Toast.makeText(BroadcastActivity.this, "✅ 广播已发送！", Toast.LENGTH_SHORT).show();
            }, 5000L);
        });
```

### 1.2 onReceive 方法与线程

- `BroadcastReceiver` 本身**没有界面**，通过重写 `onReceive(Context context, Intent intent)` 处理广播。
- **判断 7**：`onReceive()` 运行在 **主线程（UI 线程）**，不是子线程；且执行时间**不能超过约 10 秒**（否则 ANR），耗时操作要另起线程/Service/JobIntentService 或 `goAsync()`（并在限定时间调 `finish()`）。
- 在 `onReceive` 中可直接 `intent.getAction()`、`intent.getStringExtra(...)`、弹 Toast、调用 `setText`（主线程可更新 UI，但动态注册通常随 Activity 可见期，注意泄漏）。

**代码落点 2：NetworkReceiver.onReceive 回调**

源码：[`NetworkReceiver.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/NetworkReceiver.java#L24-L51>)　**L24–L51**

```java
public class NetworkReceiver extends BroadcastReceiver { //检测网络状态变化

    public static final String ACTION = "android.net.conn.CONNECTIVITY_CHANGE"; //系统内部的广播Action

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null
                && intent.getAction().equals(ACTION)) {

            // 检测网络连接状态
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);

            android.net.NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

            if (isConnected) {
                int type = activeNetwork.getType();
                String typeName = (type == android.net.ConnectivityManager.TYPE_WIFI)
                        ? "WiFi" : "移动数据";
                Toast.makeText(context, "🌐 网络已连接（" + typeName + "）",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "⚠️ 网络已断开", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
```

### 1.3 动态注册与注销步骤

**单选 8“动态注册广播接收器需要调用的方法” / 填空 8“用于描述接收广播类型的类” / 多选 7“动态注册的步骤”**：

**步骤（5 步）**：

1. 创建 `BroadcastReceiver` 实例（匿名内部类或自定义类继承 `BroadcastReceiver`）；
2. 创建 **`IntentFilter`** 对象，并用 `filter.addAction("xxx")` 或 `new IntentFilter("xxx")` 指定要监听的 Action ——**填空 8 答案：`IntentFilter`**；
3. 调用 **`registerReceiver(receiver, filter)`** 注册（单选 8 答案；Android 13+ 推荐 `ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)`，或 `registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)`）；
4. 在广播到来时系统回调 `receiver.onReceive(context, intent)`；
5. 在组件生命周期结束时（通常 `onStop()` 或 `onDestroy()`）调用 **`unregisterReceiver(receiver)`** 注销，否则内存泄漏/崩溃。

**代码落点 3：onStart 动态注册 / onStop 注销（系统网络广播）**

源码：[`BroadcastActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/BroadcastActivity.java#L87-L104>)　**L87–L104**

```java
    @Override
    protected void onStart() { //创建页面之后，动态注册广播接收器（Activity可见时监听）网络状态变化广播 ,等待按钮的触发
        super.onStart();
        // 动态注册广播接收器（Activity可见时监听）
        networkReceiver = new NetworkReceiver();
        IntentFilter filter = new IntentFilter(NetworkReceiver.ACTION);
        registerReceiver(networkReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 必须注销广播，避免内存泄漏
        if (networkReceiver != null) {
            unregisterReceiver(networkReceiver);
            networkReceiver = null;
        }
    }
```

**代码落点 4：自定义广播的动态注册（ContextCompat + RECEIVER_NOT_EXPORTED）**

源码：[`CustomBroadcastActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/CustomBroadcastActivity.java#L52-L66>)　**L52–L66**

```java
    @Override
    protected void onStart() {
        super.onStart();
        receiver = new CustomReceiver();
        IntentFilter filter = new IntentFilter("com.and01.CUSTOM_BROADCAST");
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (receiver != null) {
            unregisterReceiver(receiver);
        }
    }
```

**静态注册写法（课件/Manifest 模板）**

```xml
<receiver
    android:name=".MyStaticReceiver"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
    </intent-filter>
</receiver>
```

- 静态注册：`AndroidManifest.xml` 中 `<receiver>` + `<intent-filter>`；优点应用未启动也能接收，缺点 Android 8.0 后大部分隐式广播被限制。
- 动态注册：代码 `registerReceiver`；生命周期跟随组件，更灵活，适合只在前台监听的变化。

### 1.4 自定义广播接收器

**单选 9“根据自定义广播接收器代码：在哪定义、在哪接收、用哪个组件接收”**：

- **在哪定义**：创建一个类 **`extends BroadcastReceiver`**（示例为 `CustomBroadcastActivity` 内部私有类 `CustomReceiver`），重写 `onReceive(Context context, Intent intent)`；
- **在哪接收**：在 `onReceive` 方法里接收（通过 `intent.getStringExtra("message")` 取出广播携带的数据、更新 UI/执行逻辑）；
- **用哪个组件接收**：**`BroadcastReceiver`** 组件（本质就是广播接收器），由 `IntentFilter` 匹配 Action，通过动态注册或 Manifest 静态注册接入系统；
- 若问“匹配的服务/过滤器在哪定义”：广播的 Action 匹配规则在 `IntentFilter`（或 Manifest 的 `<intent-filter>`）里定义，接收处理在 `onReceive`。

**代码落点 5：自定义内部类 Receiver**

源码：[`CustomBroadcastActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/CustomBroadcastActivity.java#L68-L74>)　**L68–L74**

```java
    private class CustomReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String message = intent.getStringExtra("message");
            tvBroadcast.setText("✅ 收到自定义广播！\n\n消息内容：\n" + message);
        }
    }
```

---

## 2. Service（服务）

**考点**：单选 6/7、多选 5、填空 7、判断 6。

### 2.1 Service 概念、特征与 Activity 对比

**多选 5“Service 的功能、特征，与 Activity 的区别”**：

- Service 是 Android 四大组件之一，用于在**后台**执行长时间运行操作，**没有用户界面**，不直接与用户交互。
- **运行在主线程（UI 线程）**（判断 6）：Service 不会自动开启新线程，也不会自动开启新进程（除非 Manifest 指定 `android:process`）；耗时操作必须自己 `new Thread(...)` 或使用其他异步机制，否则 ANR。
- 生命周期独立于启动它的组件（Started 模式下 Activity 销毁后 Service 仍可运行）；需在 Manifest 中用 `<service>` 注册。
- 两种基本启动方式：**Started Service**（`startService()`）与 **Bound Service**（`bindService()`）；另有 **前台 Service**（`startForeground()`，通知栏可见、优先级高，需通知与权限）。
- 与 Activity 对比：

| 对比项 | Activity | Service |
|---|---|---|
| 用户界面 | 有 | **无** |
| 生命周期 | `onCreate → onStart → onResume → ... → onDestroy` | `onCreate → onStartCommand / onBind → onDestroy` |
| 销毁控制 | 用户返回/系统 | `stopSelf()` / `stopService()` / `unbindService()` |
| 用途 | 用户交互界面 | 后台任务（下载、播放、定时等） |
| 运行线程 | 主线程 | **主线程**（需自行开子线程） |
| 前台优先级 | 高 | 中（前台 Service 可提升） |

**代码落点 1：DemoService 的 Binder 内部类与公开方法**

源码：[`DemoService.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/DemoService.java#L36-L40>)　**L36–L40**

```java
    public class LocalBinder extends Binder {
        public DemoService getService() {
            return DemoService.this;
        }
    }
```

### 2.2 Started Service（startService）

**单选 6“开启 Service 的顺序/回调方法执行顺序”**：

- 首次 `startService(intent)`：**`onCreate()` → `onStartCommand(Intent intent, int flags, int startId)`**。
- 再次 `startService(intent)`：Service 已存在，**不会再调 `onCreate()`**，只再次调用 **`onStartCommand()`**（每次启动都调）。
- 停止：`stopService(intent)` 或 Service 内部 `stopSelf()` → **`onDestroy()`**。
- `onStartCommand` 返回值：`START_STICKY`（被杀后系统尝试重建，Intent 可能为 null）、`START_NOT_STICKY`（不重建）、`START_REDELIVER_INTENT`（重建并重传最后的 Intent）。示例返回 `START_STICKY`。
- Started Service 与启动组件生命周期独立，Activity 退出后仍可运行。

**代码落点 2：DemoService 生命周期（onCreate / onStartCommand / onDestroy）**

源码：[`DemoService.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/DemoService.java#L42-L81>)　**L42–L81**

```java
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Service被创建");
    }

    public static final String ACTION_TASK_FINISHED = "com.and01.chapter05.TASK_FINISHED";
    public static final String EXTRA_RESULT = "task_result";

    /**
     * startService方式启动时调用
     * START_STICKY: Service被杀后自动重启
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: Service开始工作，startId=" + startId);

        String action = intent != null ? intent.getStringExtra("action") : "默认任务";
        Log.d(TAG, "收到任务: " + action);

        new Thread(() -> {
            Log.d(TAG, "后台任务开始: " + action);
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            String result = "后台任务完成：" + action;
            Log.d(TAG, result);

            Intent broadcastIntent = new Intent(ACTION_TASK_FINISHED);
            broadcastIntent.putExtra(EXTRA_RESULT, result);
            broadcastIntent.setPackage(getPackageName());
            sendBroadcast(broadcastIntent);

            stopSelf();
        }).start();

        return START_STICKY;
    }
```

### 2.3 Bound Service（bindService）

**单选 7 / 填空 7**：

- **填空 7**：绑定 Service 时，Service 在 **`onBind(Intent intent)`** 中返回 `IBinder` 对象（返回 null 表示不提供绑定）。
- **生命周期**：首次 `bindService(intent, connection, BIND_AUTO_CREATE)` → `onCreate()` → **`onBind()`** → 客户端回调 **`ServiceConnection.onServiceConnected(ComponentName name, IBinder service)`**；解绑 `unbindService(connection)` → `onUnbind()` → 所有连接都解绑后 `onDestroy()`。
- **单选 7：绑定成功后获取 Service 实例的路径**：
  1. Activity 创建 `ServiceConnection` 对象，重写 **`onServiceConnected(ComponentName name, IBinder service)`**；
  2. 把 `IBinder` 强转为自定义 Binder（示例 `DemoService.LocalBinder`）；
  3. 调用 Binder 的 `getService()` 得到 Service 实例（示例 `demoService = binder.getService()`）；
  4. 之后可调用 Service 公开方法（如 `getRandomNumber()`、`getStatus()`）。
- `BIND_AUTO_CREATE`：绑定时若 Service 未创建则自动创建。
- 解绑：`unbindService(connection)`；Activity `onDestroy` 必须解绑，避免泄漏。`onServiceDisconnected` 只在服务异常断开（如崩溃/被杀）时回调，正常解绑不回调。

**代码落点 3：onBind 返回 binder**

源码：[`DemoService.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/DemoService.java#L83-L103>)　**L83–L103**

```java
    /**
     * bindService方式绑定时调用
     * 返回Binder给Activity
     */
    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "onBind: Service被绑定");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "onUnbind: Service解绑");
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Service被销毁");
    }
```

**代码落点 4：ServiceConnection.onServiceConnected 里获取 Service 实例**

源码：[`ServiceActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/ServiceActivity.java#L49-L63>)　**L49–L63**

```java
    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            DemoService.LocalBinder binder = (DemoService.LocalBinder) service;
            demoService = binder.getService();
            isBound = true;
            Toast.makeText(ServiceActivity.this, "✅ Service已绑定", Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            Toast.makeText(ServiceActivity.this, "❌ Service已断开", Toast.LENGTH_SHORT).show();
        }
    };
```

**代码落点 5：startService / bindService / 调用 Service 方法**

源码：[`ServiceActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/ServiceActivity.java#L78-L113>)　**L78–L113**

```java
        // 启动Service（Started方式）
        btnStartService.setOnClickListener(v -> {
            Intent intent = new Intent(this, DemoService.class); //类似Activity的启动
            intent.putExtra("action", "来自Activity的任务");
            startService(intent); //从当前的Activity调用startService方法启动服务
            Toast.makeText(this, "✅ Service已启动", Toast.LENGTH_SHORT).show();
        });

        // 绑定Service（Bound方式）
        btnBindService.setOnClickListener(v -> {
            if (!isBound) {
                Intent intent = new Intent(this, DemoService.class);
                bindService(intent, connection, BIND_AUTO_CREATE); //服务的生命周期与Activity相关 ，Activity销毁时服务也会被销毁
                Toast.makeText(this, "✅ Service已绑定", Toast.LENGTH_SHORT).show();
                btnBindService.setText("解绑Service");
            } else {
                unbindService(connection);
                isBound = false;
                btnBindService.setText("绑定Service");
                tvServiceInfo.setText("Service已解绑");
                Toast.makeText(this, "❌ Service已解绑", Toast.LENGTH_SHORT).show();
            }
        });

        // 调用Service方法
        btnCallService.setOnClickListener(v -> {
            if (isBound && demoService != null) {
                int number = demoService.getRandomNumber();
                String status = demoService.getStatus();
                tvServiceInfo.setText("📊 Service返回结果：\n"
                        + "随机数: " + number + "\n"
                        + "状态: " + status);
            } else {
                Toast.makeText(this, "⚠️ 请先绑定Service", Toast.LENGTH_SHORT).show();
            }
        });
```

**代码落点 6：Activity 销毁时解绑与注销**

源码：[`ServiceActivity.java`](<../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/chapter05/ServiceActivity.java#L116-L124>)　**L116–L124**

```java
    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(taskReceiver);
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }
```

**Manifest 注册（Service 与 ContentProvider）**

源码：[`AndroidManifest.xml`](<../课堂/android/08/unpacked/And01/app/src/main/AndroidManifest.xml#L111-L120>)　**L111–L120**

```xml
        <service android:name=".chapter05.DemoService" android:exported="false" >

        </service>

        <!-- 第06章：内容提供者与数据共享 -->
        <activity android:name=".chapter06.BookProviderActivity" android:exported="false" >

        </activity>
        <!--建立一个后台的内容提供者，用于提供数据给其他应用访问-->
        <provider android:name=".chapter06.BookProvider" android:authorities="com.and01.book.provider" android:exported="true" />
```

---

## 3. 速查表

| 问题 | 答案 |
|---|---|
| BroadcastReceiver 收到广播的方法 | `onReceive(Context context, Intent intent)`，**主线程**，≤10 秒（判断 7） |
| 动态注册方法 | `registerReceiver(receiver, filter)`（单选 8） |
| 描述接收广播类型的类 | **`IntentFilter`**（填空 8） |
| 动态注册步骤 | 创建 Receiver → 创建 IntentFilter（指定 Action）→ `registerReceiver` → `onReceive` 处理 → `unregisterReceiver` |
| 注销方法 | `unregisterReceiver(receiver)`（在 onStop/onDestroy） |
| 广播分类 | 静态/动态注册；标准/有序；全局/本地；系统/自定义；显式/隐式 |
| 有序广播特殊 | 可 `abortBroadcast()` 拦截，可按优先级传递 |
| startService 顺序 | 首次 `onCreate → onStartCommand`；再次仅 `onStartCommand`；停止 `onDestroy`（单选 6） |
| bindService 顺序 | `onCreate → onBind → onServiceConnected`；解绑 `onUnbind → onDestroy` |
| 绑定服务哪个方法返回 IBinder | **`onBind(Intent)`**（填空 7） |
| 获取 Service 实例的方法 | `onServiceConnected(ComponentName, IBinder)` → Binder 强转 → `getService()`（单选 7） |
| Service 运行线程 | 主线程，需自己开子线程（判断 6） |

## 4. 易错点与命题对照

- `onReceive` 在主线程，**不要做耗时操作**，10 秒限制。
- 动态注册必须与 `unregisterReceiver` 成对（常在 `onStart/onStop` 或 `onCreate/onDestroy`），否则泄漏或崩溃。
- `onBind()` 返回 `IBinder`；不是 `onCreate`，也不是 `onStartCommand`。
- `bindService` 的 `ServiceConnection.onServiceConnected` 的第二个参数是 `IBinder`，要强转为 `LocalBinder` 再 `getService()`。
- Service 默认仍在主线程，不是“自动后台线程”；`START_STICKY` 是返回值不是回调。
- 静态注册与动态注册区分：Manifest 里是静态永远有效；代码里是动态随组件。

**本文件对应题号**：单选 6、7、8、9；多选 5、6、7；填空 7、8；判断 6、7。

---

> 上一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · 下一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
