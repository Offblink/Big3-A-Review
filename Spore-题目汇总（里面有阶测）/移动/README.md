# 移动应用开发 · 题库索引

> Spore 搜题记录按知识点拆分（2026-12-27），原 `移动应用开发.md` 已删除，历史版本在 git 里。
> 共 **108 题**（旧批次 Android 数据存储与生命周期 56 题 + Mobile1218 补录 52 题；有截图 108 题），截图在 `../images/`，每题「解答 + 解析」原样保留。

## 文件索引

| 文件 | 题数 | 题号（原汇总全局编号） | 主题 |
|---|---|---|---|
| [01-Android基础与Activity.md](01-Android基础与Activity.md) | 31 | 1,4,6,7,8,11,12,15,17,21,22,26,27,29,30,32,33,36,38,40,41,42,45,48,49,51,52,53,54,55,56 | Activity 生命周期与状态、finish、Intent 显式/隐式与 extra、返回结果、线性布局/点击事件/对齐、Manifest 注册与四大组件 |
| [03-数据存储与SQLite.md](03-数据存储与SQLite.md) | 25 | 2,3,5,9,10,13,14,16,18,19,20,23,24,25,28,31,34,35,37,39,43,44,46,47,50 | 存储方式总览、SharedPreferences、文件存储 openFileOutput/MODE_APPEND、SQLite/SQLiteOpenHelper/onCreate/onUpgrade、ContentValues、Cursor |
| [04-广播与Service.md](04-广播与Service.md) | 10 | 62,63,78,88,90,92,94,97,99,101 | Service 特征与线程、startService/onStartCommand、bindService/IBinder、前台服务、服务停止与生命周期 |
| [05-ContentProvider与网络.md](05-ContentProvider与网络.md) | 19 | 57,58,59,60,65,71,72,73,74,77,79,80,84,85,86,89,102,103,104 | OkHttp/HTTP/JSON/Gson、INTERNET 权限与明文 HTTP、主线程网络异常、子线程与 Handler/Looper/UI 线程切换（本批无 ContentProvider 直接题） |
| [06-RecyclerView与MVVM.md](06-RecyclerView与MVVM.md) | 11 | 66,70,82,93,95,96,98,100,105,107,108 | RecyclerView 三要素/LayoutManager/优势、Adapter/ViewHolder、ListView/BaseAdapter/convertView/条目点击 |
| [08-uni-app.md](08-uni-app.md) | 12 | 61,64,67,68,69,75,76,81,83,87,91,106 | UniApp 页面生命周期（onLoad/onShow）、pages.json/manifest.json、uni.request/navigateTo、Vue 语法、条件编译、微信小程序打包 |

## 编号口径

- 文件内标题保留原导出的**全局编号** `1.–108.`，与原汇总一一对应，便于互查；不重排。
- 标题文本也保留原导出原样（原导出对题目文字做了截断，如「Activity的onCre」「SQLiteOpenHelp」），**没有补写或改写题干**，题目正文以截图为唯一依据。
- 「第 N 题」是**卷内**题号：旧批次与 Mobile1218 批次各自从 1 开始，所以会出现两个「第13题」等，看全局编号区分。
- 题号 1–56 来自旧批次 `## Android 数据存储与生命周期`；57–108 来自 `## Mobile1218（补录 2026-12-18）`（52 题）。
- 每题的「题目」行、解答、解析、逐项解析与改判记录均原样保留；仅将截图路径由 `images/` 改为 `../images/`。
- §72（Mobile1218 第 20 题）已按 `⚠️出入答案汇总⚠️.md` #33 改判为 **对（√）**，条目下保留改判记录行。

## 未单列的知识点

- `02-Fragment与页面通信.md`：本批 108 题没有以 Fragment 为主题的题目（仅在个别题的干扰项里出现）。
- `07-简答源码精读.md`：本批无老师那两道简答题的对应记录；源码精读见知识点文档本身。
- `08-uni-app.md`：uni-app 不在 `移动应用开发/知识点/`（老师口述笔试以 Android 为主），但 Mobile1218 批次有 12 道 uni-app 题，单列一篇收齐；UniApp 课堂材料见 `../../移动应用开发/课堂/uniapp/01/`。

## 用法提示

- 先按知识点通读「解析」，再回 `../../移动应用开发/知识点/` 对同一个点的正式讲义（如存储对应 `03-数据存储与SQLite.md`）。
- 判断题与选择题的答案行有 `（√）/（×）` 或选项文本，复习时遮住「解答」行自测。
- 图片是题目原文，导出时未 OCR 改写，题干缺失时以图为准。
