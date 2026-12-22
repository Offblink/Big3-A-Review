# 教学知识点：Android 网络编程（HttpUrlActivity + GlideActivity）

---

## 一、网络编程全景 —— 架构速览

### 教学顺序说明

本章先建立**网络技术栈全景**，再按"怎么写代码 → 底层怎么跑 → 真机/模拟器 IP 踩坑"的顺序层层深入：

1. **核心架构速览** —— 先有全局认识
2. **HttpURLConnection 实操** —— GET/POST 四种请求，能看到效果
3. **底层原理揭秘** —— 主线程为什么不能联网？Handler 为什么能切主线程？
4. **Glide 图片加载** —— 为什么不用原生 BitmapFactory？
5. **⭐⭐⭐ 模拟器 IP vs 真机 IP** —— 90% 初学者的第一道鬼门关
6. **完整报错排查表**

### 🧩 Android 网络技术栈分层

```
┌─────────────────────────────────────────────────────────────┐
│  Layer 4  业务层     Retrofit + OkHttp（生产首选）          │
│                       ├─ 接口定义注解化 (@GET @POST)         │
│                       ├─ 自动 JSON 序列化/反序列化           │
│                       ├─ 内置连接池、重试、压缩、拦截器      │
├─────────────────────────────────────────────────────────────┤
│  Layer 3  封装层     Glide（图片专项）/ OkHttp（通用）       │
├─────────────────────────────────────────────────────────────┤
│  Layer 2  标准层     HttpURLConnection（本项目教学用）       │
│                       ├─ JDK 自带 java.net.*                │
│                       ├─ 无需任何三方依赖                    │
│                       └─ 能看到网络请求的完整流程（无封装）   │
├─────────────────────────────────────────────────────────────┤
│  Layer 1  原生层     Socket / ServerSocket                  │
└─────────────────────────────────────────────────────────────┘
```

### 🛠️ 本项目覆盖的两个案例

| 案例 | 技术定位 | 核心代码 |
|---|---|---|
| **HttpUrlActivity** | Layer 2 标准层 | HttpURLConnection 四种请求 + 手动 JSON 解析 + TableLayout 表格 |
| **GlideActivity** | Layer 3 封装层 | Glide 图片加载 + 缓存 + 变换 |

### ⚠️ 网络编程的三大前置条件（缺一不可）

> 任何 Android 网络请求代码，只要漏了这三条中的任何一条，**必定报错**。

| 序号 | 条件 | 在哪配 | 漏了会怎样 |
|---|---|---|---|
| ① | `INTERNET` 权限 | `AndroidManifest.xml` `<uses-permission>` | `SecurityException` |
| ② | `usesCleartextTraffic="true"` | `AndroidManifest.xml` `<application>` | Android 9+ 明文 HTTP 被拦截，抛 `CLEARTEXT communication not permitted` |
| ③ | 网络请求放子线程 | 代码里 `new Thread(...)` | `NetworkOnMainThreadException` |

**AndroidManifest 中的完整配置（已配好）：**

```xml
<!-- AndroidManifest.xml:5-9 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- AndroidManifest.xml:27-36 -->
<application
    android:usesCleartextTraffic="true"
    android:networkSecurityConfig="@xml/network_security_config"
    ...>
```

### 🔄 HTTP 请求的完整生命周期

```
┌──────────────────────────────────────────────────────────────────┐
│                                                                  │
│  ① new URL(str)          字符串 → URL 对象（无网络活动）          │
│  ② url.openConnection()  创建 HttpURLConnection 对象（无连接）    │
│  ③ setRequestMethod()    配置请求方法                            │
│     setConnectTimeout()  配置超时                                │
│     setRequestProperty() 配置请求头                              │
│     setDoOutput(true)    POST 必须开（允许写请求体）              │
│  ④ conn.getOutputStream()← 如果 POST，往服务器发请求体            │
│     os.write(json.getBytes(UTF_8))                               │
│  ⑤ conn.getResponseCode()← ⭐ 真正发起 HTTP 请求的时刻！          │
│     ├─ TCP 三次握手                                              │
│     ├─ 发送 HTTP 请求报文                                        │
│     ├─ 等待服务器响应                                            │
│     └─ 返回状态码 200 / 404 / 500 ...                            │
│  ⑥ conn.getInputStream() ← 2xx/3xx 成功响应体                    │
│     conn.getErrorStream() ← 4xx/5xx 错误响应体                    │
│  ⑦ conn.disconnect()     释放 TCP 连接                           │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

### 一句话总结

> Android 网络编程 = **三大前置条件**（权限 + 明文 + 子线程）+ **HttpURLConnection 标准七步**（建 URL → 开连接 → 配参数 → 写请求体 → 发请求 → 读响应 → 释放）+ **主线程切 Handler 显示 UI**。

---

## 二、HttpUrlActivity —— 原生 HTTP 请求实操

> 这一章我们直接跟代码死磕。
> 所有代码行号都指向 `HttpUrlActivity.java` 源文件，打开就能对照着看。

### 2.1 四个按钮、三种接口、四种请求

```
┌──────────────────────────────────────────────────────────────────────┐
│  界面布局：                                                          │
│                                                                      │
│  ┌────────────┬────────────┬────────────┐                           │
│  │ 🔗 GET 外网 │ 🔗 GET hello│ 🎬 GET list│  ← 三个 GET 按钮        │
│  └────────────┴────────────┴────────────┘                           │
│  ┌──────────────────────────────────────┐                           │
│  │ 📤 POST hello-servlet (带 name/age)   │  ← 一个 POST 按钮         │
│  └──────────────────────────────────────┘                           │
│                                                                      │
│  输入框：姓名 EditText / 年龄 EditText（GET hello 和 POST hello 用） │
│  下方：tvResult（原始 JSON 文本）+ TableLayout（表格展示）            │
└──────────────────────────────────────────────────────────────────────┘
```

**四个按钮的完整映射表：**

| 按钮 | 源方法 | URL 常量 | URL 实际值 | 传参方式 |
|---|---|---|---|---|
| 🔗 GET 外网 | `doHttpGetExternal():135` | `EXTERNAL_URL:56` | `https://httpbin.org/get` | 无 |
| 🔗 GET hello | `doHttpGetHello():179` | `HELLO_URL:59` | `http://192.168.1.3:8080/hello-servlet` | URL 查询串 `?name=&age=` |
| 🎬 GET list | `doHttpGetList():280` | `LIST_URL:61` | `http://192.168.1.3:8080/list-servlet` | 无 |
| 📤 POST hello | `doHttpPostHello():220` | `HELLO_URL:59` | `http://192.168.1.3:8080/hello-servlet` | JSON 请求体 `{"name":"","age":""}` |

### 2.2 目标接口真实返回格式

**hello-servlet**（GET/POST 都支持）

```json
{
  "code": 0,
  "data": [
    {"id":1,"name":"张三","age":20,"city":"北京"},
    {"id":2,"name":"李四","age":21,"city":"上海"},
    {"id":3,"name":"王五","age":22,"city":"广州"}
  ]
}
```

**list-servlet**（⚠️ 只支持 GET，POST 返回 405 Method Not Allowed）

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"id":1,"title":"肖申克的救赎","year":"1994","rating":"9.7","genre":"剧情/犯罪"},
    {"id":2,"title":"霸王别姬","year":"1993","rating":"9.6","genre":"剧情/爱情"},
    {"id":3,"title":"阿甘正传","year":"1994","rating":"9.5","genre":"剧情/爱情"}
  ]
}
```

> ⚠️ 注意两个 Servlet 用了**不同的业务成功码**：hello-servlet 用 `code=0`，list-servlet 用 `code=200`。本项目 `parseJsonToTable():344` 里做了双兼容处理，同时识别这两种码。

### 2.3 GET 请求完整代码走读

以 `doHttpGetExternal():135` 为标准模板，四种请求的骨架完全一致：

```java
// HttpUrlActivity.java:135-174  doHttpGetExternal()
HttpURLConnection conn = null;
try {
    // ① new URL(str) —— 字符串 → URL 对象（仅解析，不联网）
    URL url = new URL(EXTERNAL_URL);

    // ② openConnection() —— 创建连接管道对象（仍未联网）
    //    返回值需强转成 HttpURLConnection（基类是 URLConnection）
    conn = (HttpURLConnection) url.openConnection();

    // ③ 配置参数（全部是内存操作，不产生网络流量）
    conn.setRequestMethod("GET");            // 默认就是 GET，但显式写更清晰
    conn.setConnectTimeout(5000);            // TCP 握手超时 5s → SocketTimeoutException
    conn.setReadTimeout(5000);               // 等待服务器响应超时 5s → SocketTimeoutException
    conn.setRequestProperty("Accept", "application/json");  // 请求头：告诉服务器我要 JSON

    // ④ ⭐ getResponseCode() —— 这里才真正发起网络请求！
    //    内部流程：TCP 三次握手 → 发送 HTTP 请求 → 等待服务器响应 → 解析状态行
    int responseCode = conn.getResponseCode();

    // ⑤ 读响应体（封装成 readResponse():315，自动分流 getInputStream / getErrorStream）
    String rawResponse = readResponse(conn, responseCode);

    // ⑥ Handler 切主线程更新 UI —— 见第三章底层原理
    mainHandler.post(() -> {
        tvResult.setText(sb.toString());
        renderTable(parseJsonToTable(rawResponse));
    });

} catch (Exception e) {
    // 网络异常统一处理：MalformedURLException / IOException / SocketTimeoutException ...
    Log.e(TAG, "GET 外网失败", e);
    mainHandler.post(() -> tvResult.setText("❌ GET 外网失败：" + e.getMessage()));
} finally {
    // ⑦ disconnect() —— 无论成功失败，必须释放连接
    if (conn != null) conn.disconnect();
}
```

### 2.4 GET 带查询参数 —— URLEncoder 必转义

`doHttpGetHello():179` 中把 `name` 和 `age` 拼到 URL 查询串里：

```java
// HttpUrlActivity.java:186-188
String query = "?name=" + URLEncoder.encode(name, "UTF-8")
             + "&age="  + URLEncoder.encode(age,  "UTF-8");
URL url = new URL(HELLO_URL + query);
```

**URLEncoder.encode 解决什么问题？**

| 输入 | 不转义（❌ 错误） | 转义后（✅ 正确） |
|---|---|---|
| `name = "张三"` | `?name=张三` → 服务器收到乱码或解析失败 | `?name=%E5%BC%A0%E4%B8%89` |
| `name = "a&b"` | `?name=a&b` → 服务器把 `b` 当成另一个参数 | `?name=a%26b` |
| `name = "空格"` | `?name= a b` → URL 非法 | `?name=a+b` 或 `?name=a%20` |

> 🔴 **硬性规则**：GET 查询串中**所有**来自用户输入或变量的值，**必须**用 `URLEncoder.encode(str, "UTF-8")` 转义。不转义在中文、空格、特殊字符场景下必挂。

### 2.5 POST 请求 —— setDoOutput(true) 是硬性要求

`doHttpPostHello():220` 是 POST 的完整写法，对比 GET 有三处关键区别：

```java
// HttpUrlActivity.java:220-275  doHttpPostHello()

// 区别一：URL 不带查询串 —— 参数放请求体
URL url = new URL(HELLO_URL);
conn = (HttpURLConnection) url.openConnection();

// 区别二：🔴 setDoOutput(true) —— POST 必须开！！！
//   不写这行，第 248 行 conn.getOutputStream() 会直接抛 ProtocolException
//   语义上就是：告诉 HttpURLConnection "我要往服务器写数据了，请准备输出流"
conn.setRequestMethod("POST");
conn.setDoOutput(true);

// 区别三：Content-Type 请求头 —— 告诉服务器请求体是什么格式
conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
conn.setRequestProperty("Accept", "application/json");

// 组装 JSON 请求体
JSONObject jsonBody = new JSONObject();
jsonBody.put("name", name);
jsonBody.put("age", age);
String body = jsonBody.toString();   // {"name":"张三","age":"20"}

// ⭐ try-with-resources 自动关闭 OutputStream（Java 7+ 语法糖）
//    StandardCharsets.UTF_8 —— 硬编码 UTF-8 防乱码（不要写 "UTF-8" 字符串，
//    它会抛 UnsupportedEncodingException；StandardCharsets 是常量不会抛）
try (OutputStream os = conn.getOutputStream()) {
    os.write(body.getBytes(StandardCharsets.UTF_8));
    os.flush();
}

// 写完请求体之后再调 getResponseCode() —— 服务器这时才开始处理 POST
int responseCode = conn.getResponseCode();
```

### 2.6 通用 readResponse —— 成功/错误分流

`readResponse():315` 封装了一个关键分支，解决很多初学者会踩的坑：

```java
// HttpUrlActivity.java:315-337
private String readResponse(HttpURLConnection conn, int responseCode) throws Exception {
    BufferedReader reader;
    // 🔴 硬规则：
    //   2xx/3xx 成功 → getInputStream()
    //   4xx/5xx 失败 → getErrorStream()
    //
    // ❌ 如果状态码 404/405 还调 getInputStream() —— 会抛 FileNotFoundException！
    // ❌ 如果永远只调 getInputStream() —— 服务器返回错误时 App 直接 crash！
    if (responseCode >= 200 && responseCode < 300) {
        reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
    } else {
        reader = new BufferedReader(
                new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
    }

    StringBuilder sb = new StringBuilder();
    String line;
    while ((line = reader.readLine()) != null) sb.append(line);
    reader.close();
    return sb.toString();
}
```

**为什么要分两个流？**

HTTP 协议规定：状态码非 2xx 时，响应体（通常是错误描述 HTML 或 JSON）走一条独立的"错误流"。如果你硬去读 `getInputStream()`，Java 会认为"连接成功但没数据"或直接抛异常。正确的错误响应体（比如 Tomcat 返回的 405 错误页面）只能从 `getErrorStream()` 拿到。

### 2.7 JSON 解析 → TableLayout 表格

`parseJsonToTable():344` 把任意 JSON 响应转成二维数组（第一行为表头），`renderTable():429` 动态渲染成 TableLayout。

**parseJsonToTable 的容错策略（三级 fallback）：**

```java
// HttpUrlActivity.java:344-424

// Level 1：判断是纯数组还是对象
if (trimmed.startsWith("[")) {
    arr = new JSONArray(trimmed);       // 纯数组直接用
} else if (trimmed.startsWith("{")) {
    JSONObject obj = new JSONObject(trimmed);

    // Level 2：业务 code 双兼容（0 和 200 都算成功）
    if (obj.has("code")) {
        int code = obj.getInt("code");
        if (code != 0 && code != 200) {
            // 业务失败，Logcat 警告但不中断流程
        }
    }

    // Level 3：data → list → 整个对象 三级字段 fallback
    if (obj.has("data"))       arr = obj.getJSONArray("data");
    if (arr == null && obj.has("list")) arr = obj.getJSONArray("list");
    if (arr == null) {
        arr = new JSONArray();
        arr.put(obj);  // httpbin 原始响应当一行
    }
}

// 表头策略：取第一条的所有 key 作为列名
JSONObject first = arr.getJSONObject(0);
List<String> keys = new ArrayList<>();
Iterator<String> it = first.keys();
while (it.hasNext()) keys.add(it.next());
```

**renderTable 的视觉设计：**

- 第 0 行（表头）：橙色底 `#FFE0B2` + 黑色字
- 数据行：白色底 + 深灰字 `#333333`
- 每行之间：1px 灰色分割线 `Color.LTGRAY`

---

## 三、底层原理揭秘

> 前两章你已经能写代码、能看到效果了。
> 这一章我们追问 **"为什么"** —— 为什么网络请求不能在主线程？Handler 为什么能切主线程？一次 HTTP 请求底层发生了什么？

### 3.1 为什么主线程不能联网 —— NetworkOnMainThreadException 的本质

```
Android 的线程模型：
═══════════════════════════════════════════════════════════

主线程（UI 线程）          子线程（你的 new Thread）
─────────────────          ────────────────────────────────
· 唯一能操作 View 的线程    · 不能操作 View
· 负责触摸事件分发          · 做耗时工作
· 负责 View 绘制            · 网络请求、IO、数据库、计算

主线程被阻塞 5 秒 → ANR 弹窗（App 无响应）
主线程被阻塞 > 1 秒 → 掉帧（用户能感知卡顿）
```

**网络请求为什么会阻塞？**

```
conn.getResponseCode() 内部：

发送 HTTP 请求 → 等待服务器响应
                  │
                  ├─ 服务器快：几十 ms
                  ├─ 服务器慢（弱网）：几秒
                  └─ 服务器挂了：一直等到超时（我们设了 5s）

如果这 5 秒发生在主线程 → 主线程被卡住 → ANR！
```

**Android 为什么不允许主线程联网？**

| Android 版本 | 行为 |
|---|---|
| Android 1.0 ~ 2.2 | 允许，但**容易 ANR**（很多 App 因此崩溃） |
| Android 2.3 (API 10) | 首次禁止主线程联网，抛 `NetworkOnMainThreadException` |
| Android 4.0 (API 14) | 强化执行，Debug 版更严格 |

> 这是 Android 设计哲学的体现：**宁可强制你写正确的代码，也不允许你写出能跑但体验差的 App。**

### 3.2 Handler 切主线程的底层原理

```
┌───────────────────────────────────────────────────────────────────┐
│  Android 线程通信的核心机制：Handler + Looper + MessageQueue       │
│                                                                   │
│  ═════════════════════════════════════════════════════════════   │
│  每个线程（包括主线程）启动时，都可以绑定一个 Looper：              │
│                                                                   │
│  Looper 的职责：                                                  │
│    内部维护一个 MessageQueue（消息队列）                          │
│    进入 for(;;) 无限循环，不断从队列取消息执行                     │
│    如果队列为空，线程进入休眠（native 层 epoll_wait）              │
│                                                                   │
│  主线程的 Looper 是 ActivityThread.main() 里自动创建的             │
│  子线程默认没有 Looper（除非你手动 prepare + loop）                │
│                                                                   │
│  ═════════════════════════════════════════════════════════════   │
│  Handler 的本质：                                                 │
│    构造时绑定到"创建它的线程"的 Looper                            │
│    post(Runnable) 往那个 Looper 的 MessageQueue 里塞一个 Runnable │
│    那个线程在它的消息循环里取出来执行                              │
│                                                                   │
│  本项目的写法：                                                    │
│    private final Handler mainHandler = new Handler(Looper.getMainLooper());
│    ⭐ 显式绑定主线程 Looper，不依赖"Handler 在哪个线程创建"         │
│    ⭐ 任何地方都能用（Service、BroadcastReceiver、工具类）          │
│                                                                   │
└───────────────────────────────────────────────────────────────────┘
```

**为什么不用 runOnUiThread？**

| 方式 | 优点 | 缺点 |
|---|---|---|
| `Handler(Looper.getMainLooper())` | 显式绑定、通用、任何地方能用 | 需要手动创建字段 |
| `runOnUiThread(Runnable)` | Activity 里一行搞定 | **只有 Activity 有这个方法**，Fragment/Service/工具类用不了 |
| `view.post(Runnable)` | 任何 View 都能调 | 依赖具体 View 对象，没 View 就不行 |
| 协程 `MainScope.launch` | 最简洁 | 需要 Kotlin + Coroutines 依赖 |

### 3.3 一次 HTTP 请求的完整调用链（9 层展开）

以 `doHttpGetExternal()` 为例，从你的代码一路下钻到 TCP 层：

```
HttpUrlActivity 子线程
  │
  │ ① URL url = new URL("https://httpbin.org/get")
  │    │
  │    ▼ （java.net 包内）
  │ ② URL 构造器：解析字符串 → 解析协议(https) → 解析主机(httpbin.org) → 解析路径(/get)
  │    │
  │    ▼
  │ ③ url.openConnection()
  │    返回 HttpsURLConnection 实例（继承 HttpURLConnection，后者继承 URLConnection）
  │    此时**还没有任何网络活动**，只是创建了连接管道对象
  │    │
  │    ▼
  │ ④ conn.setRequestMethod("GET") / setConnectTimeout(5000) / ...
  │    全部是 set 字段，不联网
  │    │
  │    ▼
  │ ⑤ conn.getResponseCode()  ⭐ 真正开始联网！
  │    │
  │    ├─ 5a) 解析主机名 httpbin.org → DNS 查询
  │    │      → 向系统 DNS 服务器发 UDP 53 号端口请求
  │    │      → 得到 httpbin.org 的 IP（比如 34.192.0.2）
  │    │
  │    ├─ 5b) TCP 三次握手
  │    │      SYN → 对方
  │    │      SYN-ACK ← 对方
  │    │      ACK → 对方  ← 握手完成，TCP 连接建立
  │    │
  │    ├─ 5c) HTTPS 握手（TLS 协商 + 证书验证）
  │    │      因为协议是 https://
  │    │
  │    ├─ 5d) 发送 HTTP 请求报文
  │    │      GET /get HTTP/1.1
  │    │      Host: httpbin.org
  │    │      Accept: application/json
  │    │      Connection: keep-alive
  │    │
  │    ├─ 5e) 等待服务器响应（这里会阻塞，直到超时）
  │    │      ← 服务器返回：
  │    │      HTTP/1.1 200 OK
  │    │      Content-Type: application/json
  │    │      ...
  │    │      { "args": {}, "url": "https://httpbin.org/get", ... }
  │    │
  │    └─ 5f) 解析状态行 → 返回 200
  │           │
  │           ▼
  │ ⑥ conn.getInputStream()  ← 拿到响应体的输入流
  │    BufferedReader 逐行 readLine() → StringBuilder 拼接
  │    │
  │    ▼
  │ ⑦ mainHandler.post(runnable)
  │    往主线程 MessageQueue 里塞一个 Runnable
  │    子线程任务完成，退出
  │    │
  │    ▼ （切换到主线程 MessageQueue）
  │ ⑧ 主线程 Looper 取出这个 Runnable，执行里面的代码
  │    tvResult.setText(...)
  │    renderTable(...)
  │    │
  │    ▼
  │ ⑨ ViewRootImpl.requestLayout() → 触发 View 重绘 → 用户看到结果
```

### 3.4 HttpURLConnection 内部的连接复用

```
默认行为（HTTP/1.1 Keep-Alive）：
════════════════════════════════════════════════════════

conn.disconnect() 调用后：
  如果设了 Connection: keep-alive（默认就是）
  → TCP 连接不会真正关闭，放入连接池
  → 下次 new URL + openConnection 同一主机时复用这个 TCP 连接
  → 省掉 DNS + TCP 三次握手的开销

如果服务器没开 Keep-Alive 或设了 Connection: close：
  → 一次请求完 TCP 就关闭
  → 下次请求重新建连
```

### 一句话总结

> 主线程不能联网是因为主线程要负责 UI 渲染和事件分发，任何耗时 I/O 都会导致 ANR。Handler 切主线程的本质是**往主线程的 MessageQueue 里 post 一个 Runnable**，让主线程空闲时执行它。

---

## 四、GlideActivity —— 图片加载框架

### 为什么原生加载图片不行

| 原生方式 | 痛点 |
|---|---|
| `BitmapFactory.decodeStream` | 需要自己开子线程 + 手动处理 OOM |
| `BitmapFactory.decodeResource` | 大图直接加载到内存 → OOM 崩溃 |
| 缓存 | 没有自动缓存机制，每次都走网络 |
| 占位图 | 需要自己实现加载中/加载失败的状态切换 |
| 圆角/圆形 | 需要手动写 Canvas + Paint，几十行代码 |
| 生命周期 | Activity/Fragment 销毁时没取消加载 → 内存泄漏 |

### Glide 一句话加载（对比原生几十行）

```java
// GlideActivity.java:73-76
Glide.with(this)                              // ① 绑定生命周期
    .load(imageUrl)                           // ② 指定图片源
    .placeholder(R.drawable.ic_placeholder)   // ③ 加载中占位图
    .error(R.drawable.ic_error)               // ④ 加载失败图
    .into(imageView);                         // ⑤ 显示到哪个 ImageView
```

### Glide 完整链式 API

```
Glide.with(context)
     │
     ├── .load(source)          ← 数据源：URL / resource / file / byte[] / URI
     │
     ├── .placeholder(drawable) ← 加载中显示
     ├── .error(drawable)       ← 加载失败显示
     ├── .fallback(drawable)    ← URL 为 null 时显示
     │
     ├── .centerCrop()          ← 裁剪模式
     ├── .centerInside()
     ├── .circleCrop()          ← 一行代码实现圆形头像
     │
     ├── .override(w, h)       ← 强制加载尺寸（避免加载超大图 OOM）
     ├── .skipMemoryCache(true) ← 跳过内存缓存
     ├── .diskCacheStrategy()   ← 磁盘缓存策略
     │
     ├── .listener()            ← 加载回调（成功/失败）
     │
     └── .into(imageView)       ← 最终目标
```

### Glide 三级缓存机制

```
图片请求发起
    │
    ▼
内存缓存（LruCache）
    │ 命中 → 直接返回 → into(imageView)
    │
    │ 未命中
    ▼
磁盘缓存（LruDiskCache）
    │ 命中 → 解码 Bitmap → 存入内存缓存 → 返回
    │
    │ 未命中
    ▼
发起网络请求
    │ 下载原始数据 → 存磁盘缓存 → 解码 → 存内存缓存 → 返回
    │
    ▼
最终：缓存 + 显示
```

| 缓存层 | 说明 | 默认开启 |
|---|---|---|
| 内存缓存 | LruCache，最近最少使用算法，防 OOM | ✅ |
| 磁盘缓存 | LruDiskCache，存原始数据 + 解码后图 | ✅ |

### Glide.with() 的生命周期绑定 —— 核心设计哲学

```java
Glide.with(this);           // Activity → Activity 销毁时自动取消请求
Glide.with(fragment);       // Fragment → Fragment 销毁时取消
Glide.with(getContext());   // Application → 直到 App 结束（不会自动取消）
Glide.with(view);           // View → 自动从 View 找所属 Activity
```

**为什么重要？** 假设你在 Activity 里加载一张大图，用户快速滑动退出这个 Activity。如果 Glide 不绑生命周期，它会继续在后台下载 + 解码 + 尝试显示——但 ImageView 已经随 Activity 一起销毁了，这不仅浪费流量和 CPU，还可能导致内存泄漏。

### 本项目 Gradle 依赖

```groovy
// chapter07 使用
implementation 'com.github.bumptech.glide:glide:4.16.0'
annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
```

### 一句话总结

> Glide 把图片加载的**子线程切换、内存管理、三级缓存、生命周期绑定、变换**全部封装成了一条链式调用。生产环境 Android 加载图片的事实标准。

---

## 五、⭐⭐⭐ 重点：模拟器 IP vs 真机 IP —— 90% 初学者踩的坑

> 这一章是**所有 Android 初学者的第一道鬼门关**。
> 你代码写对了、权限加了、子线程开了，但就是连不上本地 Tomcat —— 99% 的情况是 IP 地址搞反了。

### 5.1 问题起源：localhost 在 Android 上是什么？

先搞死一个概念——**localhost（127.0.0.1）永远指向"当前设备自己"**。

```
┌─────────────────────────────────────────────────────────┐
│                                                         │
│  你的电脑上启动了 Tomcat，监听 8080 端口                  │
│                                                         │
│  浏览器（Chrome）在电脑上访问  localhost:8080  ✅ 能通    │
│  Android 模拟器访问             localhost:8080  ❌ 不通！│
│  Android 真机   访问            localhost:8080  ❌ 不通！│
│                                                         │
│  为什么？                                                │
│  Android 模拟器 / 真机上的 localhost = Android 自己       │
│  Android 自己根本没跑 Tomcat —— Tomcat 在电脑上！         │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### 5.2 Android 模拟器的网络模型

模拟器不是一个真正的物理设备，它是 QEMU 在你的电脑上虚拟化出来的一个 Linux 系统。所以模拟器有自己的虚拟网卡、自己的 IP、自己的 localhost。

```
┌──────────────────────────────────────────────────────────────────┐
│                        电脑 Host                                 │
│                                                                  │
│   IP: 192.168.1.3 (ipconfig 查到的)                              │
│   Tomcat: localhost:8080  (也就是 192.168.1.3:8080)              │
│                                                                  │
│   ┌──────────────────────────────────────────────────────┐       │
│   │  Android 模拟器（QEMU 虚拟机）                        │       │
│   │                                                      │       │
│   │  模拟器内部有自己的虚拟网卡（eth0）：                  │       │
│   │                                                      │       │
│   │  模拟器 IP       : 10.0.2.15   （模拟器自己的 IP）    │       │
│   │  模拟器网关      : 10.0.2.1    （NAT 网关 = 你的电脑）│       │
│   │  ★ 10.0.2.2     : 特殊保留地址                       │       │
│   │                  → 硬编码 NAT 到宿主机 localhost      │       │
│   │                                                      │       │
│   │  所以模拟器要访问电脑 Tomcat，正确地址是：             │       │
│   │  ✅ http://10.0.2.2:8080/hello-servlet   ← 最稳     │       │
│   │  ✅ http://192.168.1.3:8080/hello-servlet  ← 也可以  │       │
│   │  ❌ http://localhost:8080                 ← 模拟器自己 │       │
│   └──────────────────────────────────────────────────────┘       │
│                                                                  │
│  ⚠️ 如果是 Genymotion 模拟器（非 Android Studio 自带）：          │
│     映射地址是 10.0.3.2，不是 10.0.2.2                          │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

**`10.0.2.2` 为什么能通？**

这是 Android 模拟器启动时自动写入的一条 **NAT（Network Address Translation）规则**：所有从模拟器内部发往 `10.0.2.2` 的 TCP/UDP 数据包，都会被宿主机自动改写目标地址为 `127.0.0.1`（宿主机的 localhost）。

这条规则写死在 QEMU 的网络配置里，**不需要你电脑上有 Wi-Fi、不需要你插网线、不需要任何网络——完全本地就能用**。这也是为什么我们强烈推荐模拟器用 `10.0.2.2` 而不是电脑的局域网 IP。

### 5.3 真机的网络模型

真机没有 `10.0.2.2` 这种神奇地址。真机是一台物理设备，要访问你电脑上的 Tomcat，必须走真实的网络通信。

```
┌─────────────────────────────────────────────────────────────────────┐
│                       路由器 192.168.1.1                           │
│                                                                    │
│   ┌─────────────────────┐           ┌─────────────────────┐        │
│   │  你的电脑            │           │  Android 真机        │        │
│   │                     │           │                     │        │
│   │  Wi-Fi IP: 192.168.1.3    ←──┘│  Wi-Fi IP: 192.168.1.5 │        │
│   │ Tomcat 监听 :8080    │  同网段！  │                     │        │
│   └─────────────────────┘           └─────────────────────┘        │
│                                                                    │
│  ✅ 真机访问电脑 Tomcat：                                            │
│     http://192.168.1.3:8080/hello-servlet                          │
│                                                                    │
│  ❌ 错误写法：                                                      │
│     http://localhost:8080    （真机自己没有 Tomcat）                  │
│     http://10.0.2.2:8080     （真机不认这个地址，这是模拟器专用）     │
└─────────────────────────────────────────────────────────────────────┘
```

**真机的三种场景：**

| 场景 | 真机怎么访问电脑 Tomcat | 前提条件 |
|---|---|---|
| 同一 Wi-Fi | `http://电脑局域网IP:8080` | 手机和电脑在同一网段 + 电脑防火墙放行 8080 |
| USB 调试（无 Wi-Fi） | 先执行 `adb reverse tcp:8080 tcp:8080`，然后 App 里用 `http://localhost:8080` | USB 线连着 + adb reverse |
| 不同网络（手机流量） | 做不到 ❌ | 手机流量和电脑局域网物理隔离 |

### 5.4 adb reverse —— 真机没有 Wi-Fi 时的救命稻草

```bash
# 在终端执行这条命令（一次会话有效，重启电脑或拔 USB 线后要重新执行）：
adb reverse tcp:8080 tcp:8080
```

**含义与流向图：**

```
真机 App → localhost:8080
               │
               ▼
         adb reverse 端口转发（通过 USB 数据线）
               │
               ▼
电脑 localhost:8080 → Tomcat ✅
```

真机上 App 写 `http://localhost:8080/...`，流量通过 USB 线被 adb 反向转发到电脑的 localhost:8080。**这条路径完全不依赖 Wi-Fi**，是 USB 调试时最稳的方案。

**adb reverse 常用命令：**

```bash
adb reverse tcp:8080 tcp:8080       # 真机 8080 → 电脑 8080（最常用）
adb reverse tcp:9090 tcp:8080       # 真机 9090 → 电脑 8080（端口不一样时）
adb reverse --list                  # 查看当前所有反向映射
adb reverse --remove tcp:8080       # 取消某个映射
adb reverse --remove-all            # 取消所有映射
```

### 5.5 四种环境完整对照表

| 运行环境 | App 里应该写什么 URL | 前提条件 | 获取电脑 IP |
|---|---|---|---|
| **Android 模拟器（AVD）** | `http://10.0.2.2:8080/hello-servlet` | 电脑 Tomcat 运行中，**不需要网络** | 硬编码就行 |
| **Genymotion 模拟器** | `http://10.0.3.2:8080/hello-servlet` | 同上 | 硬编码就行 |
| **真机 + adb reverse** | `http://localhost:8080/hello-servlet` | USB 连着 + `adb reverse tcp:8080 tcp:8080` | 不需要 IP |
| **真机 + 同 Wi-Fi** | `http://电脑局域网IP:8080/hello-servlet` | 手机电脑同网段 + 电脑防火墙放行 | `ipconfig`（Windows） |

### 5.6 本项目当前 URL 配置

```java
// HttpUrlActivity.java:56-61
private static final String EXTERNAL_URL = "https://httpbin.org/get";
private static final String HELLO_URL    = "http://192.168.1.3:8080/hello-servlet";
private static final String LIST_URL     = "http://192.168.1.3:8080/list-servlet";
```

⚠️ `192.168.1.3` 是运行时探测到的本机当前 Wi-Fi IP。**如果你主要跑模拟器，把 `192.168.1.3` 改成 `10.0.2.2` 更稳**——它走宿主机 NAT 映射，不依赖 Wi-Fi 连通性。

### 一句话总结

> **模拟器用 `10.0.2.2`（Genymotion 用 `10.0.3.2`），真机用电脑局域网 IP（或 `adb reverse` 后用 `localhost`）。永远不要在 Android 上用 `localhost` 指向电脑——那是 Android 自己。**

---

## 六、完整报错排查表

> 遇到网络问题直接对着这个表查，90% 的情况能在 30 秒内定位。

### 6.1 异常/错误现象 → 原因 → 解决方案

| 报错现象 | 90% 的原因 | 解决方案 |
|---|---|---|
| `NetworkOnMainThreadException` | 网络请求写在了主线程 | 开子线程：`new Thread(() -> {...}).start()` |
| `CLEARTEXT communication not permitted by network security policy` | Android 9+ 明文 HTTP 被拦截 | Manifest 加 `android:usesCleartextTraffic="true"` |
| `Connection refused` | 电脑 Tomcat 没启动，或端口不是 8080 | 浏览器访问 `localhost:8080` 确认 |
| `UnknownHostException` / `No route to host` | URL 里用了 `localhost`，真机/模拟器找不到 Tomcat | 改成 `10.0.2.2`（模拟器）或电脑局域网 IP（真机） |
| `SocketTimeoutException` | 电脑防火墙拦了 8080，或手机电脑不在同网段 | 临时关防火墙测试；`ping 电脑IP` 验证连通 |
| `ProtocolException` on `getOutputStream()` | POST 没写 `conn.setDoOutput(true)` | 加上这行 |
| `FileNotFoundException` on `getInputStream()` | 状态码 4xx/5xx 还调了 `getInputStream()` | 改用 `getErrorStream()` 读错误响应体 |
| `CalledFromWrongThreadException` | 子线程直接操作了 View | `mainHandler.post(() -> { tvResult.setText(...) })` |
| `SecurityException` on `HttpURLConnection` | 缺 `INTERNET` 权限 | Manifest 加 `<uses-permission android:name="android.permission.INTERNET" />` |
| 模拟器访问 `192.168.x.x` 不通 | 模拟器 Wi-Fi 和电脑不在同网段（少见） | 改用 `10.0.2.2`，它走宿主机 loopback |
| 真机 USB 调试 + localhost 不通 | 没执行 `adb reverse` | 执行 `adb reverse tcp:8080 tcp:8080` |

### 6.2 排查步骤（按优先级）

```
连不上本地 Tomcat？按这个顺序查：

Step 1：电脑浏览器能不能访问 localhost:8080？
         ├─ 不能 → Tomcat 没启动，先把 Tomcat 跑起来
         └─ 能 → 继续 Step 2

Step 2：模拟器还是真机？
         ├─ 模拟器 → URL 里用 10.0.2.2:8080
         └─ 真机 → URL 里用 电脑IP:8080（同 Wi-Fi）或 localhost:8080（adb reverse）

Step 3：Android Studio Logcat 搜 "NetworkOnMainThread" 或 "CLEARTEXT"
         ├─ 搜到 NetworkOnMainThread → 把请求移到子线程
         └─ 搜到 CLEARTEXT → Manifest 加 usesCleartextTraffic="true"

Step 4：Logcat 搜 SecurityException
         └─ 搜到 → 检查 INTERNET 权限有没有加

Step 5：真机场景下 ping 电脑 IP 通不通
         ├─ 不通 → 不同网段，改 adb reverse 或换同一 Wi-Fi
         └─ 通 → 检查电脑防火墙是否拦了 8080
```

---

## 七、HttpURLConnection 方法速查表

| 方法 | 所属阶段 | 说明 |
|---|---|---|
| `new URL(str)` | 建连前 | 字符串 → URL 对象 |
| `url.openConnection()` | 建连前 | 创建连接管道，返回 URLConnection |
| `conn.setRequestMethod("GET"/"POST")` | 配置 | 设置请求方法 |
| `conn.setConnectTimeout(ms)` | 配置 | TCP 握手超时，抛 `SocketTimeoutException` |
| `conn.setReadTimeout(ms)` | 配置 | 等服务器响应超时，抛 `SocketTimeoutException` |
| `conn.setRequestProperty(k, v)` | 配置 | 添加/覆盖请求头 |
| `conn.setDoOutput(true)` | 配置 | **POST/PUT 必须开**，否则 `getOutputStream()` 抛 `ProtocolException` |
| `conn.getOutputStream()` | 写请求体 | POST 往服务器写数据，配合 `setDoOutput(true)` |
| `conn.getResponseCode()` | **⭐ 发请求** | **这里才真正发起 HTTP 请求**，之前全部是配置 |
| `conn.getInputStream()` | 读响应 | 2xx/3xx 成功响应体 |
| `conn.getErrorStream()` | 读响应 | 4xx/5xx 错误响应体 |
| `conn.disconnect()` | 释放 | 关闭连接（Keep-Alive 时放入连接池复用） |

---

## 八、chapter07 文件一览

| 文件 | 主题 |
|---|---|
| `HttpUrlActivity.java` | HttpURLConnection 四种请求 + 手动 JSON 解析 + TableLayout 表格 |
| `GlideActivity.java` | Glide 四种图片源加载 + 缓存 + 变换 |
| `activity_http_url.xml` | 三个 GET 按钮 + 一个 POST 按钮 + 两个输入框 + ScrollView + TableLayout |
| `activity_glide.xml` | 四个 ImageView 展示四种图片源 |
| `NetworkNotes.md` | 本文档 |