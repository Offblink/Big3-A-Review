# 移动应用开发 · Android 笔试知识点

> 按 2026-12-18 课堂录音 [《12月18日 安卓笔试题型解析》](../12月18日%20安卓笔试题型解析.md) 整理的 Android 笔试复习提纲。入口索引见 [知识点索引.md](../知识点索引.md)。

## 文件索引

| 文件 | 主题 | 主要内容 |
|---|---|---|
| [00-考试说明与命题清单.md](00-考试说明与命题清单.md) | 考试说明 | 老师原话、题型分值、转写纠错、40 道客观题 + 2 道简答清单、材料缺口与口径 |
| [01-Android基础与Activity.md](01-Android基础与Activity.md) | Android 基础与 Activity | 加载布局、四种状态、7 个生命周期回调、屏幕旋转与状态保存、Intent 显式/隐式、数据类型、返回数据 |
| [02-Fragment与页面通信.md](02-Fragment与页面通信.md) | Fragment | 宿主关系、11 个生命周期、动态 replace 核心（FragmentManager/Transaction/容器）、通信方式 |
| [03-数据存储与SQLite.md](03-数据存储与SQLite.md) | 数据存储 | 五种存储方式、SharedPreferences 写入顺序、文件存储、SQLiteOpenHelper、ContentValues 与原生 insert、Cursor 遍历 |
| [04-广播与Service.md](04-广播与Service.md) | 广播与 Service | 广播分类、动态注册步骤与注销、onReceive 线程、自定义广播接收器、Service 特征、Started/Bound 生命周期、Binder |
| [05-ContentProvider与网络.md](05-ContentProvider与网络.md) | ContentProvider 与网络 | ContentResolver、URI/authority、UriMatcher、六个核心方法、CRUD 对照、网络三前置条件、XML 三种解析 |
| [06-RecyclerView与MVVM.md](06-RecyclerView与MVVM.md) | RecyclerView 与 MVVM | RecyclerView 三要素、Adapter/ViewHolder、ViewModel/LiveData、AI 辅助安卓开发合理做法 |
| [07-简答源码精读.md](07-简答源码精读.md) | 简答源码精读 | `LifecycleDemoActivity` 与 SQLite 数据库代码逐点分析、答题模板 |

## 材料与路径口径

> **材料根目录**：`../课堂/`（`android/` 为 Android 课件与源码；`uniapp/` 为 UniApp 练习材料，本次笔试基本不考）。
> **整理日期**：2026-12-18（据当日《安卓笔试题型解析》课堂录音）。
> **行号口径**：一律指仓库里**真实源文件**的物理行。每个“代码落点”的文件名是链接：GitHub 上按 `#L起-L止` 高亮，本地编辑器按同一行号跳转。
>
> **路径口径**：
> - `../课堂/android/01/code/` ~ `04/code/`：各章随课源码文件。
> - **第 05 章（广播与 Service）、第 06 章（ContentProvider）、第 07 章（网络）、第 09/10 章（RecyclerView/MVVM）** 的 Java 源码在完整工程 `../课堂/android/08/unpacked/And01/app/src/main/java/com/and01/` 下（`chapter05`、`chapter06`、`chapter07`、`chapter09`、`chapter10`）；对应课件 HTML 在 `../课堂/android/05/`、`07/` 等目录。
> - `../课堂/android/06/code/`：XML 解析三种方式（DOM/SAX/PULL）源码（附加内容）。
> - `../课堂/android/09/code/chapter08.rar`：多媒体章源码压缩包（本次命题未提及，未展开）。
> - 课件 HTML 原文（如 `04-数据存储与持久化.html`）也在 `../课堂/android/N/`，当代码只在 HTML 中出现（例如“标准 insert”原生 SQL 片段）时，文中会明确注明来源，不谎称有独立 Java 文件。
> - md 里的代码块只是**摘录**，全文以链接指向的文件为准；两者不一致时以文件为准（个别摘录仅截取关键行，省略号以源码为准）。

## 附：考前 10 分钟只看这些

| 主题 | 一句话 |
|---|---|
| 加载布局 | `setContentView(R.layout.xxx)` |
| Activity 四状态 | Running（可见可交互）、Paused（可见不可交互）、Stopped（不可见但可能在内存）、Destroyed（销毁） |
| Activity 7 回调 | `onCreate → onStart → onResume → onPause → onStop → onDestroy`；回前台 `onRestart → onStart → onResume` |
| A→B→A | A：`onPause → onStop`；B：`onCreate → onStart → onResume`；B 返回：B `onPause → onStop → onDestroy`，A `onRestart → onStart → onResume` |
| 屏幕旋转 | 默认销毁重建：旧 `onPause → onSaveInstanceState → onStop → onDestroy` → 新 `onCreate(savedInstanceState) → onStart → onResume` |
| 状态保存 | `onSaveInstanceState(Bundle)` 存，`onCreate(savedInstanceState)` 取；大数据用 ViewModel |
| Intent 两种 | 显式（指定类）/ 隐式（Action 匹配）；启动 Activity 都用 `startActivity(intent)` |
| Intent 传数据 | `putExtra` / `getIntent().getStringExtra("key")` / `getIntExtra("key", 0)`；可传基本类型、String、Bundle、Serializable、Parcelable 及其数组/ArrayList |
| 返回数据 | `setResult(RESULT_OK, intent)` + `finish()`；新 API `registerForActivityResult(...).launch(intent)` |
| Fragment 能否独立 | 不能，必须依附 Activity；无需在 Manifest 注册 |
| Fragment 11 回调 | `onAttach → onCreate → onCreateView → onActivityCreated → onStart → onResume → onPause → onStop → onDestroyView → onDestroy → onDetach` |
| Fragment 动态替换核心 | `getSupportFragmentManager()` → `beginTransaction()` → `replace(R.id.container, f)` → `addToBackStack` → `commit()` |
| 存储方式 | SharedPreferences、内部/外部文件、SQLite、Room（课件）；ContentProvider、网络存储（教材常列） |
| SharedPreferences 写入 | `getSharedPreferences → edit() → putXxx → apply()`（异步）/ `commit()`（同步） |
| SharedPreferences 位置/卸载 | `/data/data/<包名>/shared_prefs/`；卸载后清除（不存在） |
| SQLite 位置 | `/data/data/<包名>/databases/xxx.db`，私有目录 |
| SQLiteOpenHelper | 第一次 `getWritableDatabase/getReadableDatabase` 触发 `onCreate`（一次）；版本号升级触发 `onUpgrade(db, old, new)` |
| insert 返回值 | `db.insert(table, null, ContentValues)` 成功返回 **rowId（long）**，失败返回 **-1** |
| 标准 insert | `db.execSQL("INSERT INTO ...")`；推荐 `?` + 参数数组防注入 |
| ContentValues | 键值对容器，`put(列名, 值)`；也可用于 update |
| Cursor | `db.query(...)` 返回 Cursor；`while(cursor.moveToNext())` 遍历；`getColumnIndexOrThrow` + `getString/getInt`；总记录数 `getCount()`；用完 `close()` |
| 广播分类 | 静态/动态注册；标准/有序；全局/本地；系统/自定义；显式/隐式 |
| 动态注册步骤 | `new Receiver` → `new IntentFilter(action)` → `registerReceiver(receiver, filter)` → `onReceive` → `unregisterReceiver` |
| onReceive 线程 | 主线程，≤10 秒；耗时另起线程/Service |
| 自定义广播接收器 | 类 `extends BroadcastReceiver`，重写 `onReceive(context, intent)`；`IntentFilter` 匹配 Action |
| Service 特征 | 无界面、后台、**运行在主线程**（耗时需自己开子线程）、生命周期独立（Started）、需 Manifest 注册 |
| startService 顺序 | 首次 `onCreate → onStartCommand`；再次只 `onStartCommand`；停止 `onDestroy`；可返回 `START_STICKY` |
| bindService 顺序 | `onCreate → onBind(返回 IBinder) → onServiceConnected(ComponentName, IBinder)`；解绑 `onUnbind → onDestroy` |
| 获取 Service 实例 | `onServiceConnected` 里 `(LocalBinder) service` → `binder.getService()` → 调 Service 方法 |
| ContentProvider 入口 | **ContentResolver**（`getContentResolver()`）；Provider 是服务端 |
| authority | `<provider android:authorities="...">`，**全局唯一** |
| UriMatcher | 静态块 `addURI(AUTHORITY, "book", BOOK_DIR)`、`"book/#"` → `BOOK_ITEM`；`match(uri)` + switch；default 抛异常（getType 返回 null） |
| Provider 必须方法 | `onCreate/query/insert/update/delete`（抽象）+ `getType`（课程六方法口径） |
| Provider 返回契约 | query→Cursor（close）；insert→带 id 的 Uri；update/delete→影响行数 |
| RecyclerView 三要素 | **LayoutManager + Adapter + ViewHolder**（+ 复用池）；`onCreateViewHolder/onBindViewHolder/getItemCount` |
| Adapter 作用 | 数据与列表条目的桥梁：创建 ViewHolder、绑定数据 |
| ViewModel 通知 UI | **LiveData**（`MutableLiveData` + `observe(this, ...)`；主线程 `setValue`，子线程 `postValue`） |
| AI 辅助开发 | 审查/理解/测试后才用；不上传密钥隐私；查官方文档；编译通过≠正确（课件有 AI 赋能教学提示词） |
| 简答一 | `onCreate` 场景（首启/旋转重建/进程回收恢复）；旋转销毁重建顺序 + `onSaveInstanceState`；销毁后 Destroyed 不可见不可交互 |
| 简答二 | ContentValues + `db.insert`（成功 rowId、失败 -1） vs 原生 `execSQL`；Cursor `moveToNext`/`getColumnIndexOrThrow`/`getCount`/`close` |
