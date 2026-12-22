# 《UniApp 教学资源合集》内容总结

> 来源：`UniApp教学资源合集.html`（186.7 KB，正文当量约 5600 行），2026-12-11 静态阅读整理，原 HTML 未改动。
> 性质：自学型教材 + 操作手册，不是课程大纲（学时与考核见另一份《UniApp教学大纲》总结）。

## 1. 文档结构

一本书式排版：**6 章知识点 + 每章配套操作手册 + 开发工具使用指南 + 代码速查表**。

- 每章统一结构：本章目标、前置知识 → 若干节详解（每节都有表格与可运行代码）→ 常见问题 → 本章小结（学习要点 + 课后练习）。
- 操作手册统一结构：2～4 个"操作一/二/三"（带步骤）→ 验证任务（可勾选的任务清单）。
- 6 章主题与课程大纲的六个单元一一对应：

| 章 | 主题 | 知识点侧重 | 操作手册任务 |
|---|---|---|---|
| 1 | 开发环境搭建 | 框架对比、技术架构、四工具安装与配置、首个项目 | 装工具、建项目、配 pages.json、跑微信开发者工具 |
| 2 | 项目结构与配置 | 目录结构、pages.json（页面/全局/tabBar/condition/navigationStyle）、manifest.json（微信/H5/App）、应用与页面生命周期、App.vue、main.js | 认结构、读 pages.json、改标题、验证 |
| 3 | 页面路由与导航 | 5 个路由 API、4 种传参（URL/Storage/全局变量/EventChannel）、登录拦截、页面栈、权限控制 | 读路由配置、读跳转与接参代码、测试全部跳转 |
| 4 | 组件与 Flex | 11 个基础组件逐个详解、Flex 六属性与 5 种布局、props/events/slots、rpx、条件编译、新闻列表案例 | 读 news-card、分析 Flex、预览 |
| 5 | 存储与网络 | Storage 同步/异步与带过期封装、uni.request 与 Promise 封装、API 模块化、超时/全局错误、上传下载、网络监听、4 种缓存策略 | 读 storage.js、读 request.js、看首页数据加载 |
| 6 | 综合项目 | 资讯 App 需求与页面规划、项目结构、mock 数据、news-card、首页/详情代码、开发流程、调试、性能与规范 | 读全项目结构、逐页读代码、完整测试 |

## 2. 各章内容要点

### 第 1 章 环境搭建
- 框架对比表：UniApp / React Native / Flutter / 微信原生（语言、跨平台、小程序支持、学习曲线、性能、效率）。
- 五层技术架构：视图层（Vue3）、逻辑层、编译层（`#ifdef`）、运行时（`uni.*`）、原生层（Plus API/Bridge）。
- 平台清单 8 个：微信/支付宝/百度/字节/飞书/QQ 小程序、H5、App，标注 AppID 要求。
- 四工具：安装步骤、配置项表、快捷键表（13 条）、插件清单；第一个页面示例（模板 + `setup()` + `uni.showToast`）。
- 关键提醒：HBuilderX 不能装在中文路径；微信开发者工具需导入 `unpackage/dist/dev/mp-weixin/`；开发期可关域名校验。

### 第 2 章 结构与配置
- 目录结构含 `pages/components/static/uni_modules/store/utils/api`，逐项标注是否必填。
- `pages.json`：`pages`、`globalStyle`、`tabBar`（2～5 个、32×32 png、Tab 页不能 navigateTo）、`condition`（自定义编译模式）；页面 style 属性表（标题、颜色、`navigationStyle`、`enablePullDownRefresh`、`onReachBottomDistance`、`disableScroll` 等）。
- `manifest.json`：基础信息、`mp-weixin`（urlCheck/es6/postcss/minified/lazyCodeLoading/分包）、`h5`（hash/history 路由、devServer 代理）、`app-plus`（权限、启动页）。
- 生命周期：应用 5 个（onLaunch/onShow/onHide/onError/onPageNotFound），页面 10 个（onLoad/onShow/onReady/onHide/onUnload/onPullDownRefresh/onReachBottom/onShareAppMessage/onPageScroll/onTabItemTap），配一份完整的分页 + 下拉刷新 + 触底加载示例。
- `App.vue`（只放生命周期与全局样式）、`main.js`（Vue2/Vue3 条件编译、globalProperties、全局错误处理）。

### 第 3 章 路由
- 5 个 API 对比表（页面栈、场景、能否传参、能否返回），每个 API 单独一节，含成功/失败回调、带参跳转、对象转 query、`getCurrentPages()` 取上页。
- 4 种传参：URL（只支持字符串，微信约 1024 字符）、Storage（任意类型、持久化）、全局变量（刷新丢失）、EventChannel（双向通信）。
- 登录拦截与登录后回跳（`redirect` 参数 + `redirectTo`）、页面栈 10 层限制与规避、权限码表（`user:edit` 等）与 `checkPermission`。

### 第 4 章 组件与 Flex
- 组件逐个讲：view（hover-class、`.stop/.prevent/.self/.once`、longpress）、text（selectable/space/decode、单行与两行省略）、image（mode 五种、lazy-load、@error）、button（type/size/loading/open-type）、input（type/v-model/事件/清除按钮）、scroll-view（横向/纵向/滚动监听/下拉刷新，必须给高度）、swiper（指示器/自动播放/自定义 dots）。
- Flex：六属性表 + 5 个布局配方（水平垂直居中、两端对齐、等分、固定+自适应、换行）。
- 通信：props（类型/默认值/对象默认工厂）、events（`$emit`）、slots（默认/具名/作用域）。
- 多端：`rpx` 换算（750rpx = 屏宽，布局与字号用 rpx、边框阴影用 px）、条件编译 5 种写法、平台差异表。
- 综合案例：新闻列表页（搜索栏 + scroll-view + news-item Flex 卡片 + 两行省略）。

### 第 5 章 存储与网络
- Storage：同步/异步 API 表、对象/数组/布尔存取、`getStorageInfoSync` 容量信息；封装 `utils/storage.js`（统一前缀、JSON 序列化、过期时间、`has/getInfo/clear`）。
- 网络：GET/POST/PUT/DELETE 示例；`request.js`（BASE_URL、Token、状态码分支 200/401/403/404/500）；导出 `get/post/put/del` 与 `api/user.js`、`api/news.js` 模块化，页面用 `Promise.all` 并行请求。
- 异常：`manifest.json` 的 `networkTimeout`、单请求 `timeout`、`Promise.race` 式超时封装、全局错误处理与微信 `reportAnalytics`。
- 上传下载：`chooseImage + uploadFile`（formData、进度）、`downloadFile + openDocument`。
- 网络监听：`onNetworkStatusChange`、`getNetworkType`、封装 `checkNetwork`。
- 缓存策略：网络优先/缓存优先/仅缓存/仅网络四种 + `requestWithCache` + 过期缓存清理。
- 章末给出移动端常见问题：Invalid URL、abort、跨域、Storage 空间不足。

### 第 6 章 综合项目（简易资讯 App）
- 5 个页面：首页（轮播 + 分类横向滚动 + 列表 + 下拉刷新/触底加载）、列表、详情（点赞/收藏/分享 + Storage 收藏）、我的、登录。
- 项目结构带行数：index 265、list 168、detail 280、mine 285、login 306、news-card 152、mock.js 279、request.js 71、storage.js 74、pages.json 67。
- 核心代码：pages.json（5 页 + tabBar 3 项）、mock.js（banner/news/category/getNewsList/getNewsDetail/login，setTimeout 模拟延迟）、news-card（props + `$emit('click')`）、首页（swiper + 分类 + scroll-view + news-card + refresher）、详情页（onLoad 接 id、`setNavigationBarTitle`、收藏写 Storage）。
- 工程方法：开发流程图（需求→设计→规划→组件→功能→接口→测试→发布）、四工具协作图、微信开发者工具六个面板的调试用法、性能优化（懒加载、虚拟列表、防抖、缓存、分包）与 ESLint/Prettier/husky 规范。

## 3. 附录：开发工具使用指南

一页速查：四工具定位与分工表、协作流程（Pixso 设计 → VS Code 编码 → HBuilderX 编译 → 微信开发者工具调试）、项目结构示例、常见问题与快捷键。

**注意：此附录写的是外卖项目** `takeout-client` / `takeout-rider`（含商家、购物车、订单、骑手接单等目录），与正文第 6 章的"资讯 App"不是同一个项目，属于素材拼接残留。

## 4. 教学法特征

- "知识点 + 操作手册"双轨：先讲原理与属性表，再用固定步骤的手册落地，最后给验证任务，适合学生自学。
- 代码示例密度高，但多为**讲解型片段**，不是完整可运行工程；只有第 6 章给了成体系的页面代码。
- 表格化程度高（属性表、API 对比表、问题表），便于当速查手册用。

## 5. 核对出的问题（均有代码位置）

| 位置 | 问题 | 影响 |
|---|---|---|
| 第 6 章 `api/mock.js` `getNewsList` | 过滤条件写 `item.categoryId === categoryId`，但 `newsList` 的字段只有 `category: '技术'` 字符串，没有 `categoryId` | 点任意分类，列表恒为空（`filter` 永远不命中） |
| 第 6 章 `pages/index/index.vue` `initData` | `categories = [{id:0,name:'全部'}, ...categoryRes.data]`，而 `categoryList` 本身已含 `{id:0,name:'全部'}` | 分类栏出现两个"全部" |
| 第 6 章首页 `loadMore` | 只做 `this.page++` 后请求，没有 `hasMore` 判断、没有 loading 守卫、没有"到底停止" | 滑到底会持续请求空页；快速连续触底会重复请求同一页；无"没有更多了"反馈 |
| 第 3 章 5.1 `utils/interceptor.js` | 直接引用 `whiteList`，但该变量定义在另一个文件的 `setupRouter` 里，未 import | 运行即 `ReferenceError: whiteList is not defined`；另外用中文变量名 `列表`，能跑但不规范 |
| 第 4 章 swiper 自定义指示器 | 把 `<view class="custom-dots">` 直接写在 `<swiper>` 内 | swiper 的直接子节点应为 `swiper-item`，该节点不会按预期渲染；指示器应放在 swiper 外层并绝对定位 |
| 第 4 章 button | 示例用 `open-type="getUserInfo"` | 微信已废弃该能力（改用 `getUserProfile`/头像昵称填写），照抄拿不到用户信息 |
| 第 5 章 4.2 下载封装 | 用 `wx.env.USER_DATA_PATH` 与 `wx.getFileSystemManager()` | 仅微信小程序可用，与全书"跨端"定位冲突，H5/App 直接报错 |
| 第 2 章 API 表 | 列了 `uni.preloadPage` | 仅部分平台支持，H5 不支持，未注明 |
| 附录 | 外卖项目 `takeout-client/rider` 与正文资讯 App 混排 | 学生按附录找目录会对不上 |
| 第 6 章末尾 | 写"完整项目代码请参考 `E:\UniAppCode\项目\news-app`" | 该路径是作者机器上的，交付包里没有这个工程 |

## 6. 与已收到工程的关系

- 本合集第 4 章讲的组件，在 `1211\UniAppCode.rar` 的 `my-uni-project/pages/*` 里有对应示例页；但工程额外用了 `uni-ui` 组件库，合集里完全没提 easycom 与 `uni-ui/lib`。
- 合集第 3 章主张用 `<navigator>`，而交付工程的注释明确记录"HBuilderX 编出的 H5 是 hash 路由，`navigator` 点击不跳转"，已统一改成 `uni.navigateTo`——两份材料口径相反，实际以工程为准。
- 合集第 5 章的请求封装与工程 `spring.vue` 的 `request()` 思路一致（Promise + 双层判错），但工程多了"业务 code"这一层；可作为扩展阅读。
- 合集第 6 章的 `news-app` 源码不在压缩包里，只有片段。

## 7. 使用建议

1. 作为配套讲义可直接发，但先修第 5 节的 5 处代码硬伤（分类筛选、重复"全部"、触底守卫、拦截器作用域、swiper 指示器），否则学生照抄必踩。
2. 附录的外卖项目要么删掉，要么改成资讯 App 的目录，避免误导。
3. 与《UniApp教学大纲》同时使用时，指定本合集为"知识讲解"、大纲为"进度与考核"，并统一 `navigator` 与路由守卫两处口径。
