# 广播与 Service（10 题）

> 篇目 3/6 · 上一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · 下一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · [返回索引](README.md)
> 范围：BroadcastReceiver 分类与注册、自定义广播；Service 特征、Started/Bound 生命周期、IBinder（本批题目集中在 Service）。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 62. 第9题 Service 说法判断

![题目](../images/20261218-093324911.jpg)

**题目**：（单选）关于 Service 的说法正确的是（ ）。A. Service 就是一个线程　B. Service 默认运行在主线程，耗时操作仍需开子线程　C. Service 运行在独立的子线程　D. Service 不能长期运行

**解答**：B（Service 默认运行在主线程，耗时操作仍需开子线程）

**解析**：Service 是 Android 组件而非线程，和调用它的组件运行在同一主线程；要做耗时操作必须自行开启子线程，且 Service 可以长期在后台运行。

- A ❌ “Service 就是一个线程”：Service 是组件，不是线程
- B ✅ “Service 默认运行在主线程，耗时操作仍需开子线程”：正确
- C ❌ “Service 运行在独立的子线程”：默认在主线程
- D ❌ “Service 不能长期运行”：started Service 可长期后台运行

## 63. 第10题 startService 与 Activity 生命周期

![题目](../images/20261218-093340625.jpg)

**题目**：（判断）startService 启动的服务与启动它的 Activity 生命周期绑定，Activity 退出服务即停止。

**解答**：错（×）

**解析**：startService 启动的 Service 生命周期独立于启动它的 Activity，Activity 退出后服务仍可运行，需调用 stopService 或 stopSelf 才会停止。

## 78. 第27题 startService 服务的停止方式

![题目](../images/20261218-093632840.jpg)

**题目**：（单选）startService 启动服务后，与服务交互/停止的方式是（ ）。A. 无法停止　B. 自动停止　C. 调用方无法直接控制，需 stopService 或服务自身 stopSelf()　D. 只能重启手机

**解答**：C（需 stopService 或服务自身 stopSelf()）

**解析**：startService 启动的服务与调用方无绑定关系，调用方一般通过 stopService(intent) 停止，服务内部可调用 stopSelf() 自行停止。

- A ❌ “无法停止”：可以显式停止
- B ❌ “自动停止”：启动后不会自动停止
- C ✅ “调用方无法直接控制，需 stopService 或服务自身 stopSelf()”：正确
- D ❌ “只能重启手机”：无此说法

## 88. 第37题 前台服务的特点

![题目](../images/20261218-093843126.jpg)

**题目**：（单选）前台服务（Foreground Service）的特点是（ ）。A. 只用于播放静音音频　B. 不可见且随时被杀　C. 必须在熄屏时启动　D. 以通知形式常驻状态栏，优先级高不易被杀

**解答**：D（以通知形式常驻状态栏，优先级高不易被杀）

**解析**：前台服务会在状态栏显示常驻通知，属于用户可见的高优先级服务，系统不易将其回收。

- A ❌ “只用于播放静音音频”：用途不限，播放音乐只是常见场景
- B ❌ “不可见且随时被杀”：前台服务可见且优先级高
- C ❌ “必须在熄屏时启动”：启动时机不受此限制
- D ✅ “以通知形式常驻状态栏，优先级高不易被杀”：前台服务特征

## 90. 第40题 bindService 与 IBinder

![题目](../images/20261218-093903795.jpg)

**题目**：（判断）bindService 可以通过 IBinder 调用服务中的方法。

**解答**：对（√）

**解析**：bindService 绑定服务后，客户端在 ServiceConnection 的 onServiceConnected 中拿到服务 onBind() 返回的 IBinder 对象，从而调用服务提供的方法。

## 92. 第42题 startService 首次启动生命周期

![题目](../images/20261218-093923202.jpg)

**题目**：（单选）startService 首次启动时生命周期方法的执行顺序是（ ）。A. onCreate → onStartCommand　B. onBind → onCreate　C. onDestroy → onCreate　D. 只执行 onStartCommand

**解答**：A（onCreate → onStartCommand）

**解析**：startService 首次启动服务时先调用 onCreate 创建服务实例，再调用 onStartCommand 处理启动意图。

- A ✅ “onCreate → onStartCommand”：首次启动顺序
- B ❌ “onBind → onCreate”：bindService 走 onBind，且顺序也不对
- C ❌ “onDestroy → onCreate”：销毁不会在创建之前
- D ❌ “只执行 onStartCommand”：首次启动仍会先执行 onCreate

## 94. 第44题 bindService 服务生命周期

![题目](../images/20261218-093944303.jpg)

**题目**：（单选）bindService 启动的服务，其生命周期与绑定者的关系是（ ）。A. 永远存活　B. 绑定者全部解绑后服务销毁　C. 与绑定者无关　D. 随系统启动

**解答**：B（绑定者全部解绑后服务销毁）

**解析**：bindService 启动的 Service 生命周期受绑定者约束，所有绑定者都解绑（unbindService）后服务通常会被销毁。

- A ❌ “永远存活”：失去所有绑定者后会销毁
- B ✅ “绑定者全部解绑后服务销毁”：正确
- C ❌ “与绑定者无关”：绑定模式生命周期与绑定者相关
- D ❌ “随系统启动”：不是开机自启服务

## 97. 第46题 服务与 Activity 双向通信

![题目](../images/20261218-094034356.jpg)

**题目**：（单选）实现服务与 Activity 双向通信，通常在服务的 onBind() 中返回（ ）。A. Bundle　B. Intent　C. Handler（不可）　D. IBinder 对象

**解答**：D（IBinder 对象）

**解析**：Service 的 onBind() 返回 IBinder 对象，Activity 在 ServiceConnection 中获取后即可通过该接口调用服务方法，实现双向通信。

- A ❌ “Bundle”：数据容器，不是通信接口
- B ❌ “Intent”：用于组件启动/传参
- C ❌ “Handler（不可）”：onBind 返回类型是 IBinder，不能直接返回 Handler
- D ✅ “IBinder 对象”：onBind 的标准返回值

## 99. 第50题 bindService 主要目的

![题目](../images/20261218-094051713.jpg)

**题目**：（单选）bindService 绑定服务的主要目的是（ ）。A. 只为启动服务　B. 发送通知　C. 获取服务的 IBinder 对象实现调用方与服务通信　D. 销毁服务

**解答**：C（获取服务的 IBinder 对象实现调用方与服务通信）

**解析**：bindService 绑定服务后可在 ServiceConnection 中拿到 onBind() 返回的 IBinder，用于调用方与服务之间的方法调用。

- A ❌ “只为启动服务”：启动服务是 startService 的语义
- B ❌ “发送通知”：与绑定服务目的无关
- C ✅ “获取服务的 IBinder 对象实现调用方与服务通信”：正确
- D ❌ “销毁服务”：解绑不是销毁服务的目的

## 101. 第51题 Service 运行线程

![题目](../images/20261218-094115160.jpg)

**题目**：（判断）Service 默认运行在独立的子线程中。

**解答**：错（×）

**解析**：Service 默认运行在主线程（与普通组件同在主线程），不会自动创建子线程，耗时操作需自行开启线程。

---

> 上一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · 下一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · [返回索引](README.md)
