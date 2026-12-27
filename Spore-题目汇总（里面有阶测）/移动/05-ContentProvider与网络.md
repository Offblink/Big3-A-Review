# ContentProvider 与网络（19 题）

> 篇目 4/6 · 上一篇：[广播与 Service](04-广播与Service.md) · 下一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · [返回索引](README.md)
> 范围：ContentProvider/ContentResolver、URI/authority/UriMatcher；课程第 07 章网络编程（HTTP/OkHttp/JSON/Gson、子线程网络请求与 Handler 切主线程；本批无 ContentProvider 直接题）。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 57. 第1题 OkHttp 发起异步 GET 请求

![题目](../images/20261218-093234356.jpg)

**题目**：（单选）OkHttp 发起异步 GET 请求应调用的方法是（ ）。A. request.send()　B. client.get()　C. call.execute() 在主线程　D. client.newCall(request).enqueue(callback)

**解答**：D（client.newCall(request).enqueue(callback)）

**解析**：OkHttp 的异步请求需先通过 newCall(request) 创建 Call，再调用 enqueue(callback) 交给调度器在后台线程执行；execute() 是同步阻塞调用。

- A ❌ “request.send()”：Request 没有 send() 方法
- B ❌ “client.get()”：OkHttpClient 没有 get() 方法，GET 需用 Request.Builder 构造
- C ❌ “call.execute() 在主线程”：execute() 是同步请求，主线程调用会阻塞
- D ✅ “client.newCall(request).enqueue(callback)”：标准异步 GET 写法

## 58. 第2题 Handler 消息分发角色

![题目](../images/20261218-093241781.jpg)

**题目**：（单选）Handler 消息机制中，负责从消息队列取出消息并分发的角色是（ ）。A. ThreadLocal　B. Handler　C. Looper　D. Message

**解答**：C（Looper）

**解析**：Looper 负责循环从 MessageQueue 中取出消息并交给对应的 Handler 处理。

- A ❌ “ThreadLocal”：用于线程局部变量隔离，不是消息分发器
- B ❌ “Handler”：负责发送和处理消息，只处理自己关联的消息
- C ✅ “Looper”：从消息队列取出消息并分发
- D ❌ “Message”：消息载体，不负责分发

## 59. 第3题 HTTP 提交数据的请求方式

![题目](../images/20261218-093249917.jpg)

**题目**：（单选）HTTP 协议中，向服务器提交数据通常使用的请求方式是（ ）。A. DELETE　B. GET　C. HEAD　D. POST

**解答**：D（POST）

**解析**：POST 用于向服务器提交数据/表单；GET 一般用于获取资源，参数放在 URL 查询字符串中。

- A ❌ “DELETE”：删除资源
- B ❌ “GET”：主要用于查询获取资源
- C ❌ “HEAD”：只获取响应头
- D ✅ “POST”：向服务器提交数据

## 60. 第5题 OkHttp enqueue 异步请求

![题目](../images/20261218-093259953.jpg)

**题目**：（判断）OkHttp 的 enqueue() 是异步请求方式。

**解答**：对（√）

**解析**：OkHttp 的 enqueue() 会把请求提交给异步调度器，在后台线程执行，不阻塞当前线程，是异步请求方式。

## 65. 第13题 OkHttp POST 提交表单对象

![题目](../images/20261218-093407332.jpg)

**题目**：（单选）OkHttp POST 提交表单数据使用的对象是（ ）。A. RequestBody 无需创建　B. JsonObject 直接传　C. FormBody（FormEncodingBuilder 旧版）　D. MultipartBody 仅传文件

**解答**：C（FormBody）

**解析**：OkHttp 以 form-urlencoded 方式提交表单时，使用 FormBody（旧版为 FormEncodingBuilder）构造 RequestBody。

- A ❌ “RequestBody 无需创建”：表单数据仍需具体 RequestBody 实现
- B ❌ “JsonObject 直接传”：JsonObject 不是 RequestBody，需转成字符串再构建
- C ✅ “FormBody（FormEncodingBuilder 旧版）”：表单提交的标准对象
- D ❌ “MultipartBody 仅传文件”：MultipartBody 用于 multipart 上传，也可传文本字段

## 71. 第19题 Android 原生解析 JSON

![题目](../images/20261218-093506732.jpg)

**题目**：（单选）Android 原生解析 JSON 字符串常用的类是（ ）。A. SQLite　B. XmlPullParser　C. Gson 是唯一选择　D. JSONObject / JSONArray（org.json）

**解答**：D（JSONObject / JSONArray（org.json））

**解析**：Android SDK 自带 org.json 包，原生解析 JSON 常用 JSONObject 与 JSONArray。

- A ❌ “SQLite”：数据库组件，与 JSON 解析无关
- B ❌ “XmlPullParser”：解析 XML 的类
- C ❌ “Gson 是唯一选择”：Gson 是第三方库，不是唯一选择
- D ✅ “JSONObject / JSONArray（org.json）”：Android 原生 JSON 类

## 72. 第20题 网络请求必须在子线程执行

![题目](../images/20261218-093519123.jpg)

**题目**：（判断）Android 中网络请求必须放在子线程中执行。

**解答**：对（√）

**解析**：Android 主线程（UI 线程）不允许直接发起网络请求，否则会抛出 NetworkOnMainThreadException，因此网络请求必须放在子线程执行；异步框架（如 OkHttp 的 enqueue）最终也是在后台线程池完成网络 I/O。

> 记录：Spore 原判「错」，已更正，见根目录 `⚠️出入答案汇总⚠️.md` #33。

## 73. 第21题 子线程直接更新 UI 的后果

![题目](../images/20261218-093528876.jpg)

**题目**：（单选）子线程调用 Toast/TextView.setText 直接更新会（ ）。A. 正常运行　B. 自动切主线程　C. 可能崩溃 CalledFromWrongThreadException　D. 仅警告

**解答**：C（可能崩溃 CalledFromWrongThreadException）

**解析**：Android 的 View 只能在创建它的 UI 线程访问，子线程直接更新 UI 会抛出 CalledFromWrongThreadException。

- A ❌ “正常运行”：违反 UiThread 约束
- B ❌ “自动切主线程”：系统不会自动切换线程
- C ✅ “可能崩溃 CalledFromWrongThreadException”：典型异常
- D ❌ “仅警告”：会直接抛异常导致崩溃

## 74. 第22题 OkHttp onResponse 更新 UI

![题目](../images/20261218-093535362.jpg)

**题目**：（判断）OkHttp 的 onResponse 回调中可以直接更新 UI 控件。

**解答**：错（×）

**解析**：OkHttp 异步请求的 onResponse 回调运行在后台子线程，不能直接操作 UI，需要切回主线程（如 Handler/runOnUiThread）再更新控件。

## 77. 第26题 JSON 数组字符串解析

![题目](../images/20261218-093622065.jpg)

**题目**：（单选）服务器返回 JSON 数组字符串，解析第一步通常使用（ ）。A. JSON.toList()　B. new JSONArray(jsonStr)　C. Xml.fromHtml()　D. new JSONObject(jsonStr)

**解答**：B（new JSONArray(jsonStr)）

**解析**：JSON 数组字符串以 [ 开头，使用 new JSONArray(jsonStr) 构造数组对象后再逐项遍历。

- A ❌ “JSON.toList()”：org.json 没有该方法
- B ✅ “new JSONArray(jsonStr)”：解析 JSON 数组的标准入口
- C ❌ “Xml.fromHtml()”：解析 XML/HTML，不是 JSON
- D ❌ “new JSONObject(jsonStr)”：只能解析 JSON 对象，数组会抛异常

## 79. 第28题 GET 请求参数位置

![题目](../images/20261218-093642431.jpg)

**题目**：（判断）HTTP 的 GET 请求参数放在请求体中。

**解答**：错（×）

**解析**：GET 请求参数通常拼接在 URL 的查询字符串（query string）中，而不是放在请求体中。

## 80. 第29题 Android 访问网络权限

![题目](../images/20261218-093654908.jpg)

**题目**：（单选）Android 中访问网络必须声明的权限是（ ）。A. android.permission.INTERNET　B. RECORD_AUDIO　C. ACCESS_FINE_LOCATION　D. android.permission.CAMERA

**解答**：A（android.permission.INTERNET）

**解析**：应用访问网络必须在 AndroidManifest.xml 中声明 android.permission.INTERNET 权限。

- A ✅ “android.permission.INTERNET”：网络访问权限
- B ❌ “RECORD_AUDIO”：录音权限
- C ❌ “ACCESS_FINE_LOCATION”：精确定位权限
- D ❌ “android.permission.CAMERA”：相机权限

## 84. 第33题 Android 9.0 明文 HTTP

![题目](../images/20261218-093735362.jpg)

**题目**：（单选）Android 9.0 以后默认禁止的请求是（ ）。A. 本地回环请求　B. 明文 HTTP 流量（需 networkSecurityConfig 放行）　C. HTTPS 请求　D. 所有网络请求

**解答**：B（明文 HTTP 流量（需 networkSecurityConfig 放行））

**解析**：Android 9.0（API 28）起默认禁止明文 HTTP 流量（usesCleartextTraffic 默认为 false），如需使用需通过 networkSecurityConfig 配置放行。

- A ❌ “本地回环请求”：不是默认禁止对象
- B ✅ “明文 HTTP 流量（需 networkSecurityConfig 放行）”：正确
- C ❌ “HTTPS 请求”：HTTPS 是加密流量，默认允许
- D ❌ “所有网络请求”：仅禁止明文 HTTP，不是全部

## 85. 第34题 JSONObject 获取字符串默认值

![题目](../images/20261218-093803772.jpg)

**题目**：（单选）JSONObject 中获取字符串字段且可给默认值的方法是（ ）。A. findValue()　B. getString 必然抛异常版　C. readString()　D. optString(key, defValue)

**解答**：D（optString(key, defValue)）

**解析**：org.json 的 JSONObject.optString(key, defValue) 在字段不存在或类型不匹配时返回默认值；getString 在缺少字段时会抛出 JSONException。

- A ❌ “findValue()”：不是获取字符串字段的默认值方法
- B ❌ “getString 必然抛异常版”：getString 缺字段时抛异常，不支持默认值
- C ❌ “readString()”：JSONObject 没有该方法
- D ✅ “optString(key, defValue)”：获取字符串并提供默认值

## 86. 第35题 OkHttp 异步回调执行线程

![题目](../images/20261218-093812935.jpg)

**题目**：（单选）OkHttp 异步请求的回调 onResponse() 执行在（ ）。A. 任意线程　B. UI 线程　C. 子线程　D. 主线程

**解答**：C（子线程）

**解析**：OkHttp 的 enqueue() 在后台线程池执行网络请求，onResponse()/onFailure() 回调默认运行在子线程，不能直接操作 UI。

- A ❌ “任意线程”：回调线程由调度器决定，不是任意
- B ❌ “UI 线程”：不会自动回到主线程
- C ✅ “子线程”：异步回调默认在子线程
- D ❌ “主线程”：同 B，需自行切换

## 89. 第39题 主线程网络请求异常

![题目](../images/20261218-093855990.jpg)

**题目**：（单选）Android 4.0 之后，在主线程直接执行网络请求会（ ）。A. 被静默忽略　B. 自动切换子线程　C. 正常执行　D. 抛出 NetworkOnMainThreadException 异常

**解答**：D（抛出 NetworkOnMainThreadException 异常）

**解析**：Android 4.0（API 11）起，主线程直接进行网络访问会抛出 NetworkOnMainThreadException。

- A ❌ “被静默忽略”：不会静默忽略，而是抛异常
- B ❌ “自动切换子线程”：系统不会替应用切线程
- C ❌ “正常执行”：主线程被禁止做网络请求
- D ✅ “抛出 NetworkOnMainThreadException 异常”：正确

## 102. 第53题 Gson 转换 Java 对象

![题目](../images/20261218-094126948.jpg)

**题目**：（判断）Gson 可以把服务器返回的 JSON 字符串直接转换为 Java 实体对象。

**解答**：对（√）

**解析**：Gson 通过 fromJson(jsonStr, Entity.class) 可把 JSON 字符串反序列化为对应的 Java 实体对象。

## 103. 第54题 Handler 消息机制组成

![题目](../images/20261218-094133065.jpg)

**题目**：（判断）Handler 消息机制包含 Handler、Message、MessageQueue 与 Looper。

**解答**：对（√）

**解析**：Android 的 Handler 消息机制由 Handler、Message、MessageQueue、Looper 四个核心部分组成。

## 104. 第55题 子线程更新 UI 正确方式

![题目](../images/20261218-094145548.jpg)

**题目**：（单选）子线程中更新 UI 的正确方式是（ ）。A. 用子线程刷新任意控件　B. 直接在子线程 setText　C. 无需处理　D. 通过 Handler 发送消息切换到主线程更新

**解答**：D（通过 Handler 发送消息切换到主线程更新）

**解析**：UI 操作必须在主线程执行，子线程可通过 Handler 发送消息、runOnUiThread 或 View.post 切回主线程更新。

- A ❌ “用子线程刷新任意控件”：子线程不能直接刷新 UI
- B ❌ “直接在子线程 setText”：会抛 CalledFromWrongThreadException
- C ❌ “无需处理”：必须切回主线程
- D ✅ “通过 Handler 发送消息切换到主线程更新”：正确方式

---

> 上一篇：[广播与 Service](04-广播与Service.md) · 下一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · [返回索引](README.md)
