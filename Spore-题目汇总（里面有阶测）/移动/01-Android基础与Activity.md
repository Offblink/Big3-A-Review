# Android 基础与 Activity（31 题）

> 篇目 1/6 · 上一篇：（已是第一篇） · 下一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · [返回索引](README.md)
> 范围：项目基础与加载布局、Activity 生命周期与状态、屏幕旋转、Intent 类型与数据传递/回传。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 1. Home键后Activity

![题目](../images/20261120-102335037.jpg)

**解答**：对

**解析**：按Home键回到桌面，Activity先失去焦点执行onPause，完全不可见后执行onStop，说法正确。

## 4. 第4题 Activity的onCre

![题目](../images/20261120-102401913.jpg)

**解答**：错（×）

**解析**：Activity生命周期中onCreate仅在创建时调用一次，不可多次调用。

## 6. 第6题 内存不足回收后恢复调用生命周 ⭐

![题目](../images/20261120-102425546.jpg)

**解答**：D（onCreate()）

**解析**：Activity被系统回收后重建，再次回到界面首先执行onCreate()。

- A ❌ “onResume()”：对象已被回收销毁，必须先重建才能走到 onResume
- B ❌ “onRestart()”：只在 Activity 实例仍存活、从停止态返回时调用
- C ❌ “onPause()”：这是失去焦点时的回调，不是重建入口
- D ✅ “onCreate()”：被系统回收后重新创建实例，最先执行 onCreate()

## 7. 第7题 隐式Intent匹配依据 ⭐

![题目](../images/20261120-102439822.jpg)

**解答**：B（intent-filter（action/category/data））

**解析**：隐式Intent通过action、category、data与清单文件中的intent-filter进行匹配。

- A ❌ “数据库表名”：数据库表名与组件匹配毫无关系
- B ✅ “目标组件在清单文件中注册的 intent-filter（action/category/data）”：隐式 Intent 正是靠这三要素匹配
- C ❌ “布局文件 id”：布局资源 id 不参与 Intent 匹配
- D ❌ “目标类的包名”：明确包名/类名属于显式 Intent 的指定方式

## 8. 第8题 线性布局子控件垂直排列设置

![题目](../images/20261120-102502593.jpg)

**解答**：C

**解析**：线性布局中，orientation属性设为vertical可使子控件垂直依次排列。

- A ❌ “android:gravity="left"”：gravity 控制控件内部内容的对齐，不决定子控件排列方向
- B ❌ “android:layout_gravity="top"”：这是控件在父容器中的位置，不改变 LinearLayout 的排列轴
- C ✅ “android:orientation="vertical"”：orientation 取 vertical 时子控件纵向依次排列
- D ❌ “android:vertical="true"”：LinearLayout 没有 vertical 属性

## 11. 第11题 Activity返回结果的方

![题目](../images/20261120-102555872.jpg)

**解答**：D（startActivityForResult()）

**解析**：startActivityForResult() 专用于启动新Activity并接收其返回结果。

- A ❌ “startActivity()”：只启动目标 Activity，无法接收其返回结果
- B ❌ “sendBroadcast()”：发送广播，不启动界面、也无返回值
- C ❌ “startService()”：启动服务，不涉及界面结果回传
- D ✅ “startActivityForResult()（或 Activity Result API 的 launch()）”：启动并等待返回结果的标准方法

## 12. 第12题 Intent传递多个值推荐的 ⭐

![题目](../images/20261120-102605339.jpg)

**解答**：D（Bundle）

**解析**：Intent传递数据时，Bundle可封装多个值或对象，是推荐的载体。

- A ❌ “LayoutInflater”：负责把 XML 加载成 View，不承载数据
- B ❌ “Cursor”：数据库结果集，与 Intent 传值无关
- C ❌ “ContentValues”：数据库增改用的键值容器，不用于 Intent
- D ✅ “Bundle”：Bundle 可封装多个键值及可序列化对象，经 putExtras 传递

## 15. 第16题 Activity 完全不可见 ⭐

![题目](../images/20261120-102639041.jpg)

**解答**：D（onStop()）

**解析**：在 Android 生命周期中，Activity 从可见变为完全不可见被遮挡时会调用 onStop() 方法。

- A ❌ “onRestart()”：是从停止态重新可见时回调，属于返回流程
- B ❌ “onPause()”：只是部分不可见（如被对话框半遮挡）时回调
- C ❌ “onDestroy()”：销毁实例时回调，不是单纯被遮挡
- D ✅ “onStop()”：Activity 完全不可见时调用 onStop()

## 17. 第18题 onCreate方法的作用

![题目](../images/20261120-102652922.jpg)

**解答**：C（调用 setContentView() 加载布局并初始化控件）

**解析**：onCreate中通常调用setContentView加载布局并初始化控件，属于Activity生命周期基础知识。

- A ❌ “发送广播”：属于组件间通信，不是 onCreate 的职责
- B ❌ “关闭数据库”：资源释放一般在 onDestroy/onStop 进行
- C ✅ “调用 setContentView() 加载布局并初始化控件”：onCreate 的典型工作
- D ❌ “销毁界面”：由 finish()/onDestroy 完成，不可能在建界面时销毁

## 21. 第22题 获取启动Intent的方法

![题目](../images/20261120-102731265.jpg)

**解答**：正确

**解析**：在Android开发中，目标页面确实是通过getIntent()方法来获取启动它的Intent及数据的。

## 22. 第23题 Activity启动是否必须 ⭐

![题目](../images/20261120-102740979.jpg)

**解答**：对

**解析**：Activity必须在AndroidManifest.xml中注册才能启动，未注册会抛出异常。

## 26. 第27题 为Button设置点击事件监

![题目](../images/20261120-102832831.jpg)

**解答**：B（setOnClickListener(new View.OnClickListener(){...})）

**解析**：在Android开发中，为按钮设置点击事件监听器的标准方法是调用setOnClickListener。

- A ❌ “bindClick()”：View 没有这个方法
- B ✅ “setOnClickListener(new View.OnClickListener(){...})”：设置点击监听的标准 API
- C ❌ “setOnClick()”：没有这个方法
- D ❌ “addClick()”：没有这个方法

## 27. 第28题 putExtra传递对象

![题目](../images/20261120-102839444.jpg)

**解答**：正确

**解析**：putExtra支持传递基本类型、String以及实现了Serializable或Parcelable接口的对象。

## 29. 第30题 Activity与用户界面关

![题目](../images/20261120-102854763.jpg)

**解答**：正确（✓）

**解析**：Activity是Android四大组件之一，通常一个Activity对应一个屏幕界面。

## 30. 第31题 Android退出当前Act ⭐

![题目](../images/20261120-102901595.jpg)

**解答**：B（finish()）

**解析**：finish() 方法用于结束当前 Activity 并将其从栈中移除。

- A ❌ “close()”：关闭资源的方法，不结束 Activity
- B ✅ “finish()”：结束当前 Activity 并把自己从任务栈中移除
- C ❌ “stop()”：Activity 没有 stop() 方法，onStop() 才是回调
- D ❌ “exit()”：无此方法；System.exit() 会终止整个进程，不是退出单个 Activity

## 32. 第33题 页面返回结果的方法 ⭐

![题目](../images/20261120-102927149.jpg)

**解答**：C（setResult(RESULT_OK, intent)）

**解析**：在Android中，B页面设置返回结果给上一个页面需调用setResult方法，并传入结果码和携带数据的Intent。

- A ❌ “putResult()”：Activity 没有这个方法
- B ❌ “backResult()”：没有这个方法
- C ✅ “setResult(RESULT_OK, intent)”：设置结果码与数据，配合 finish() 回传给上一页面
- D ❌ “setExtra()”：Intent 用的是 putExtra，且它不设置结果码

## 33. 第34题 Android四大组件不包括

![题目](../images/20261120-102940773.jpg)

**解答**：B（SQLiteOpenHelper）

**解析**：SQLiteOpenHelper是数据库辅助类，非四大组件（Activity、Service、BroadcastReceiver、ContentProvider）。

- A ❌ “Activity”：四大组件之一，题目问的是“不包括”
- B ✅ “SQLiteOpenHelper”：数据库辅助类，不属于四大组件
- C ❌ “Service”：四大组件之一
- D ❌ “ContentProvider”：四大组件之一

## 36. 第37题 显式Intent启动Acti

![题目](../images/20261120-103024728.jpg)

**解答**：C（正确）

**解析**：显式Intent需指定上下文和目标类，C项使用new Intent(this, SecondActivity.class)后调用startActivity()是标准写法。

- A ❌ “new Intent("android.intent.action.VIEW")”：这是用 action 构造的隐式 Intent，未指定目标类
- B ❌ “startActivity("SecondActivity")”：startActivity 需要 Intent 参数，传字符串不合法
- C ✅ “new Intent(this, SecondActivity.class) 后调用 startActivity()”：显式指定组件类的标准写法
- D ❌ “Intent.load(SecondActivity)”：Intent 没有 load() 静态方法

## 38. 第49题 LinearLayout排列

![题目](../images/20261120-103048940.jpg)

**解答**：正确

**解析**：LinearLayout确实通过orientation属性（取值为horizontal或vertical）来控制子控件的排列方向，说法正确。

## 40. 第42题 Intent中putExtr ⭐

![题目](../images/20261120-103122076.jpg)

**解答**：B（getIntExtra("age", 0)）

**解析**：存入的是int类型数据，应使用getIntExtra("age", 默认值)方法获取。

- A ❌ “getInt("age")”：Intent 没有单参 getInt() 方法
- B ✅ “getIntExtra("age", 0)”：按 int 类型取 extra 并给默认值，与存入类型一致
- C ❌ “getStringExtra("age")”：存入的是 int 20，用取字符串的方法类型不匹配
- D ❌ “getAge()”：Intent 没有按业务字段命名的方法

## 41. 第44题 显式Intent的特点 ⭐

![题目](../images/20261120-103143942.jpg)

**解答**：D（明确指定要启动的组件类名或包名）

**解析**：显式Intent通过明确指定组件类名或包名来启动目标组件。

- A ❌ “只能跨应用启动”：显式 Intent 更常用于应用内页面跳转，不受跨应用限制
- B ❌ “通过 action/category 匹配组件”：这是隐式 Intent 的匹配依据
- C ❌ “不需要任何参数”：构造显式 Intent 至少要给 context 与目标类
- D ✅ “明确指定要启动的组件类名或包名”：显式 Intent 的核心特点

## 42. 第46题 启动Activity需在清单 ⭐

![题目](../images/20261120-103158494.jpg)

**解答**：B（注册<activity>标签）

**解析**：Android中启动新的Activity必须在AndroidManifest.xml中注册该Activity标签。

- A ❌ “配置签名”：签名在构建配置中，与 Activity 能否启动无关
- B ✅ “注册 <activity> 标签”：未在清单注册会抛 ActivityNotFoundException
- C ❌ “申请网络权限”：uses-permission 与组件启动无关
- D ❌ “创建数据库”：建库不是清单文件的职责

## 45. 第48题 获取Intent字符串参数写 ⭐

![题目](../images/20261120-103250691.jpg)

**解答**：A（getIntent().getStringExtra("key")）

**解析**：在Android中获取Intent携带的字符串参数需调用getStringExtra方法。

- A ✅ “getIntent().getStringExtra("key")”：取 String 型 extra 的标准写法
- B ❌ “getIntent().getParam("key")”：Intent 没有 getParam() 方法
- C ❌ “findViewById("key")”：findViewById 按控件 id 找 View，不是取 extra
- D ❌ “getExtra().toString()”：Intent 没有无参 getExtra() 方法

## 48. 第52题 界面返回生命周期 ⭐

![题目](../images/20261120-103340222.jpg)

**解答**：B（onRestart → onStart → onResume）

**解析**：界面B销毁后，A从后台回到前台依次执行onRestart、onStart、onResume。

- A ❌ “直接 onResume”：Activity 从停止态返回必先经过 onRestart/onStart
- B ✅ “onRestart → onStart → onResume”：实例仍存活时回到前台的正确顺序
- C ❌ “onCreate → onStart → onResume”：只有实例被回收后才重新走 onCreate
- D ❌ “onPause → onStop”：这是离开前台时的回调顺序

## 49. 第53题 生命周期只执行一次的方法

![题目](../images/20261120-103353888.jpg)

**解答**：A（onCreate() 与 onDestroy()）

**解析**：onCreate在创建时调用一次，onDestroy在销毁时调用一次，二者均仅执行一次。

- A ✅ “onCreate() 与 onDestroy()”：分别对应创建与销毁，各只调用一次
- B ❌ “onResume()”：每次回到前台都会调用，可多次
- C ❌ “onPause()”：每次失去焦点都会调用，可多次
- D ❌ “onRestart()”：每次从停止态返回都会调用，可多次

## 51. 第56题 Activity的onRes

![题目](../images/20261120-103422468.jpg)

**解答**：B（前台可见且可获得焦点）

**解析**：onResume()表示Activity不仅可见，而且位于前台并获得焦点，可与用户交互。

- A ❌ “后台不可见”：onResume 表示已回到前台
- B ✅ “前台可见且可获得焦点”：可以接收并响应用户交互
- C ❌ “已销毁”：销毁对应的是 onDestroy
- D ❌ “仅可见不可交互”：那是 onPause 之后的状态

## 52. 第57题 Activity生命周期状态 ⭐

![题目](../images/20261120-103434890.jpg)

**解答**：×

**解析**：onPause时Activity仅部分不可见，onStop时才完全不可见。

## 53. 第58题 Intent传递基本类型参数

![题目](../images/20261120-103450979.jpg)

**解答**：D（putExtra(key, value)）

**解析**：putExtra(key, value) 是 Intent 传递基本类型数据的标准方法，A、B、C 均非正确 API。

- A ❌ “addExtra()”：Intent 没有 addExtra() 方法
- B ❌ “sendValue()”：没有这个方法
- C ❌ “setParam()”：没有这个方法
- D ✅ “putExtra(key, value)”：传基本类型 extra 的标准方法

## 54. 第60题 控件水平居中属性

![题目](../images/20261120-103503789.jpg)

**解答**：C（android:layout_gravity="center_horizontal"）

**解析**：layout_gravity属性用于设置控件相对于父容器的对齐方式，center_horizontal表示水平居中。

- A ❌ “android:text”：设置文本内容，与位置无关
- B ❌ “android:layout_weight="0"”：权重为 0 不参与剩余空间分配，不产生居中
- C ✅ “android:layout_gravity="center_horizontal"”：相对父容器水平居中
- D ❌ “android:id”：只是给控件设置标识

## 55. 第59题 显式Intent匹配方式 ⭐

![题目](../images/20261120-103512977.jpg)

**解答**：错

**解析**：显式Intent通过指定组件名（ComponentName）来匹配，action属性用于隐式Intent。

## 56. 第13题 finish 方法的作用

![题目](../images/20261120-103636234.jpg)

**解答**：正确

**解析**：在Android开发中，调用finish()方法确实会结束并关闭当前的Activity。

---

> 上一篇：（已是第一篇） · 下一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · [返回索引](README.md)
