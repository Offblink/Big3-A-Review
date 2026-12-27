# uni-app（课程补充）（12 题）

> 篇目 6/6 · 上一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
> 范围：UniApp 页面生命周期、pages.json / manifest.json、uni.request 与页面跳转、Vue 语法、条件编译与多端打包（Mobile1218 批次补充；知识点材料见 `../../移动应用开发/课堂/uniapp/01/`）。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 61. 第7题 uni-app 页面显示生命周期

![题目](../images/20261218-093314623.jpg)

**题目**：（单选）uni-app 中页面显示/进入前台时触发的生命周期是（ ）。A. onLoad（仅一次）　B. onShow　C. onBackPress　D. onUnload

**解答**：B（onShow）

**解析**：onShow 在页面每次显示/进入前台时触发；onLoad 只在页面加载时触发一次。

- A ❌ “onLoad（仅一次）”：只负责页面加载初始化
- B ✅ “onShow”：页面显示/进入前台时触发
- C ❌ “onBackPress”：返回键按下时触发
- D ❌ “onUnload”：页面卸载时触发

## 64. 第11题 uni-app onLoad 触发时机

![题目](../images/20261218-093349759.jpg)

**题目**：（判断）uni-app 的 onLoad 生命周期在每次页面显示时都会触发。

**解答**：错（×）

**解析**：onLoad 只在页面首次加载时触发一次；每次页面显示都会触发的是 onShow。

## 67. 第15题 uni.request 网络请求 API

![题目](../images/20261218-093424479.jpg)

**题目**：（判断）uni.request() 是 uni-app 提供的网络请求 API。

**解答**：对（√）

**解析**：uni.request() 是 uni-app 内置的发起网络请求的标准 API。

## 68. 第16题 pages.json 的作用

![题目](../images/20261218-093431228.jpg)

**题目**：（判断）uni-app 的 pages.json 用于配置页面路径与窗口表现。

**解答**：对（√）

**解析**：pages.json 用于配置页面路由、导航栏/窗口样式、tabBar 等全局页面配置。

## 69. 第17题 uni-app 全局配置位置

![题目](../images/20261218-093444775.jpg)

**题目**：（单选）uni-app 应用全局配置（应用名称、appid、图标）在（ ）中设置。A. index.html　B. uni.scss　C. pages.json　D. manifest.json

**解答**：D（manifest.json）

**解析**：manifest.json 是 uni-app 的应用配置清单，应用名称、appid、图标及各平台打包配置都在其中设置。

- A ❌ “index.html”：模板入口文件
- B ❌ “uni.scss”：全局样式变量文件
- C ❌ “pages.json”：页面路由与窗口配置
- D ✅ “manifest.json”：应用级全局配置

## 75. 第23题 uni-app 页面路由配置文件

![题目](../images/20261218-093551489.jpg)

**题目**：（单选）uni-app 项目中配置页面路由（页面路径与窗口样式）的文件是（ ）。A. main.js　B. pages.json　C. manifest.json　D. App.vue

**解答**：B（pages.json）

**解析**：pages.json 专门配置页面路径、窗口样式、tabBar 等路由信息。

- A ❌ “main.js”：应用入口，负责初始化 Vue
- B ✅ “pages.json”：页面路由与窗口样式配置
- C ❌ “manifest.json”：应用全局配置（名称、appid、图标等）
- D ❌ “App.vue”：根组件，管全局样式与生命周期

## 76. 第24题 uni-app 发起网络请求 API

![题目](../images/20261218-093606613.jpg)

**题目**：（单选）uni-app 中发起网络请求的 API 是（ ）。A. uni.request()　B. uni.http()　C. axios 原生内置　D. fetch()（原生不可直接用）

**解答**：A（uni.request()）

**解析**：uni.request() 是 uni-app 提供的跨端网络请求 API；axios 是第三方库，uni-app 中没有 uni.http()。

- A ✅ “uni.request()”：uni-app 标准网络请求 API
- B ❌ “uni.http()”：不存在该 API
- C ❌ “axios 原生内置”：axios 是第三方库，非内置
- D ❌ “fetch()（原生不可直接用）”：多端兼容性受限，不是 uni-app 推荐 API

## 81. 第30题 uni-app 接收页面参数

![题目](../images/20261218-093701009.jpg)

**题目**：（单选）uni-app 页面接收上一页传递的参数，通常在（ ）中获取。A. onShow()　B. mounted() 直接拿　C. onLoad(options)　D. created()

**解答**：C（onLoad(options)）

**解析**：uni-app 页面通过 onLoad(options) 接收上一页通过 url 查询参数传递的值，options 中即为参数对象。

- A ❌ “onShow()”：页面每次显示都会触发，不专门接收首次参数
- B ❌ “mounted() 直接拿”：Vue 生命周期，不提供页面路由参数
- C ✅ “onLoad(options)”：页面加载时接收参数的标准回调
- D ❌ “created()”：Vue 实例创建钩子，不提供页面参数

## 83. 第32题 uni-app 打包微信小程序

![题目](../images/20261218-093728675.jpg)

**题目**：（单选）uni-app 打包为微信小程序时，项目代码主要被编译为（ ）。A. Python 脚本　B. H5 网页　C. 微信小程序原生结构（wxml/wxss/js）　D. Android APK 安装包

**解答**：C（微信小程序原生结构（wxml/wxss/js））

**解析**：uni-app 发布到微信小程序平台时，会把 Vue 页面编译成微信小程序原生的 wxml、wxss、js、json 结构。

- A ❌ “Python 脚本”：与小程序无关
- B ❌ “H5 网页”：H5 是另一个发布平台
- C ✅ “微信小程序原生结构（wxml/wxss/js）”：正确
- D ❌ “Android APK 安装包”：App 平台产物

## 87. 第36题 uni-app 页面跳转 API

![题目](../images/20261218-093821894.jpg)

**题目**：（单选）uni-app 页面跳转使用的 API 是（ ）。A. openPage()　B. uni.navigateTo({url: 'pages/detail/detail?id=1'})　C. router.push()（vue-router 原生）　D. Intent + startActivity

**解答**：B（uni.navigateTo({url: 'pages/detail/detail?id=1'})）

**解析**：uni-app 使用 uni.navigateTo 等路由 API 进行页面跳转，参数通过 url 查询字符串传递。

- A ❌ “openPage()”：不是 uni-app 的跳转 API
- B ✅ “uni.navigateTo({url: 'pages/detail/detail?id=1'})”：正确写法
- C ❌ “router.push()（vue-router 原生）”：uni-app 路由不使用 vue-router
- D ❌ “Intent + startActivity”：Android 原生页面跳转方式

## 91. 第41题 uni-app 开发语法

![题目](../images/20261218-093915015.jpg)

**题目**：（判断）uni-app 使用 Vue.js 语法进行开发。

**解答**：对（√）

**解析**：uni-app 基于 Vue.js 语法（支持 Vue 2/Vue 3），页面使用 .vue 单文件组件开发。

## 106. 第57题 uni-app 平台差异编译

![题目](../images/20261218-094205895.jpg)

**题目**：（单选）uni-app 处理各平台差异的编译方式是（ ）。A. 全部代码各端通用无需处理　B. 只能一端一码　C. 条件编译（#ifdef H5 / MP-WEIXIN 等）　D. 使用 if(SDK) 判断

**解答**：C（条件编译（#ifdef H5 / MP-WEIXIN 等））

**解析**：uni-app 支持条件编译指令（如 #ifdef H5、#ifdef MP-WEIXIN），在编译期按目标平台裁剪代码，处理各端差异。

- A ❌ “全部代码各端通用无需处理”：各平台 API 存在差异
- B ❌ “只能一端一码”：uni-app 支持一套代码多端发布
- C ✅ “条件编译（#ifdef H5 / MP-WEIXIN 等）”：处理平台差异的编译方式
- D ❌ “使用 if(SDK) 判断”：运行期判断不是编译期条件编译

---

> 上一篇：[RecyclerView 与 MVVM](06-RecyclerView与MVVM.md) · 下一篇：（已是最后一篇） · [返回索引](README.md)
