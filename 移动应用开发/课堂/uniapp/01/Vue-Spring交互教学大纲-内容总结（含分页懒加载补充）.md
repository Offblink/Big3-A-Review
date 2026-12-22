# 《Vue ↔ Spring 交互 教学大纲》内容总结（含分页懒加载补充）

> 来源：`Vue-Spring交互教学大纲.html`（24.6 KB），2026-12-11 静态阅读整理，原 HTML 未改动。
> 说明：第 1～6 节是对原文内容的总结；**第 7 节（§5.5 分页懒加载）是本次新增的补充内容，原 HTML 里没有**，文件名的"含分页懒加载补充"即指此节。该功能同时已落地到 `1211/my-uni-project`：新增 `utils/useLazyList.js`，并在 `pages/spring/spring.vue` 接线（见 §7.0）。

## 1. 文档定位

| 项目 | 内容 |
|---|---|
| 标题 | Vue ↔ Spring 交互 |
| 建议学时 | 4 学时（理论 1.5 + 实验 2.5） |
| 前置知识 | HTML/CSS、JavaScript、Vue3 组合式 API、Java 基础 |
| 配套工程 | `my-uni-project`（前台）+ `UniappSpring`（后台） |
| 结构 | 九节：概述 / 环境 / 交互流程 / 后台 / 前台 / 实操 / 常见问题 / 练习 / 自查 |

这份大纲与另外两份材料的分工很清楚：UniApp 大纲讲整体课程，资源合集讲知识点，**这一份只讲"页面怎么调 Spring 接口"这一条线**，并且与 `1211\UniAppCode.rar` 里的代码逐段对应。

## 2. 章节结构与要点

| 节 | 内容 | 关键结论 |
|---|---|---|
| 一、课程概述 | 教学目标 5 条；重点难点表 | 重点：request 封装、GET/POST 传参、v-for、分页与编辑状态；难点：draft 草稿隔离、CORS、Windows 中文编码 |
| 二、环境准备 | JDK 17+、Maven 3.9+、IDEA、HBuilderX；端口约定 | 后台 8080，H5 预览 5174（5173 被占则顺延），端口不同必然跨域 |
| 三、整体交互流程 | 页面 → uni.request → Controller → ApiResult → 渲染 | 统一响应 `{code,message,data}`，前台只判 `code===200` |
| 四、后台 Spring 项目 | 4.1 项目结构、4.2 接口清单、4.3 统一响应与跨域 | 7 个接口；内存 `CopyOnWriteArrayList` 12 条；CORS 全放行；pom 必须 UTF-8 编码 |
| 五、前台 Vue 页面 | 5.1 请求封装、5.2 单值、5.3 集合、5.4 表格 | 请求封装双层判错；GET/POST 参数位置差异；表格四能力（滑动/编辑/草稿/分页） |
| 六、实操步骤 | 8 步 | 启动后台 → 浏览器验 health → HBuilderX 跑 H5 → 逐项验证 |
| 七、常见问题 | 4 条 | 方法名未定义、请求失败、中文乱码、页面跳转失效 |
| 八、练习任务 | 5 题 | 新增 sum 接口、新增行、按姓名搜索、pageSize 可选、baseUrl 抽配置 |
| 九、自查清单 | 8 项可勾选 | 后台健康、进入交互页、GET/POST、集合、滑动、编辑保存、分页边界、双层判错 |

## 3. 后端部分的要点

- 结构：启动类、`CorsConfig`、`ApiController`（全部接口 + 命令行日志）、`User`/`ApiResult`/`PageResult`、`application.properties`。
- 接口清单与工程代码一致（7 个）：

| 接口 | 方法 | 参数 | data |
|---|---|---|---|
| `/api/health` | GET | 无 | 运行状态字符串 |
| `/api/single` | GET | `value`（query） | `{value,length,upper,serverTime}` |
| `/api/single` | POST | `value`（JSON body） | 同上 + `method:POST` |
| `/api/users` | GET | 无 | 12 条 User 数组 |
| `/api/users/page` | GET | `page,pageSize` | `{list,total,page,pageSize,totalPages}` |
| `/api/users/update` | POST | User | 更新后的 User |
| `/api/users/add` | POST | User | 新增的 User（含生成 id） |

- 教学解释到位的地方：为什么用内存数据（聚焦交互、避开数据库配置）、`logReceive` 的作用（前台点一下、后台打一行，便于对照）、泛型 `ApiResult<T>` 如何同时包单值/集合/分页。
- 强调的两个工程坑：CORS 必须放行 5174→8080；`project.build.sourceEncoding=UTF-8` 否则 Windows 下 Maven 用 GBK 读源码，中文在编译期变乱码。

## 4. 前台部分的要点

- **5.1 请求封装**：`uni.request` 包 Promise，统一拼 `baseUrl`；两层校验——HTTP `statusCode` 与业务 `body.code`；成功只 resolve `data`；失败抛 `Error(message)`；调用方 `async/await + try/catch`。
- **5.2 单值收发**：GET 用 `data:{value}` 由 uni.request 拼成 query，后台 `@RequestParam`；POST 用 `method:'POST'` + JSON body，后台 `@RequestBody Map`；后台做回显/长度/大写，证明数据到了服务端。
- **5.3 集合接收**：`/api/users` 的 `data` 直接赋给 `users`，`v-for` + `:key="u.id"`，`v-if` 空态，`collectionMsg` 反馈条数。
- **5.4 表格**：
  - 横向滑动：`scroll-view scroll-x` + `.table{width:1080rpx}`；
  - 列对齐：表头与数据行都用 flex，每列固定宽；
  - 行编辑：`editingId` 标记当前行，命中时渲染 input；
  - 草稿隔离：`startEdit` 把行拷进 `draft`，取消不动原数据；
  - 保存：POST `/users/update` → 成功后 `loadPage(当前页)`；
  - 分页：后台按 `page/pageSize` 切片，按钮按 `page`/`totalPages` 禁用。
  - 另附"一次编辑保存的完整时序"五步，适合课上照着讲。

## 5. 实操、FAQ、练习

- 实操 8 步：IDEA Run → 浏览器 `/api/health` → HBuilderX 运行到浏览器 → 第 07 项 → 测试连接 → GET/POST → 加载集合 → 表格滑动/编辑/翻页。
- FAQ 四条都来自真实踩坑，其中第一条记录了"模板写 `sendSingleGet` 但脚本只有 `sendSingle`，点击完全无效"的经过——当前代码已经用两个包装函数修好，可作为"模板绑定名必须存在"的案例。
- 练习 5 题与代码现状匹配：`/api/users/add` 后端已提供但前端未调用，正好作为"新增行"练习；`pageSize` 可选与 `baseUrl` 抽配置都是真实可做的改造。
- 自查清单 8 项可直接当实验验收表。

## 6. 与本机/原工程的核对

| 项 | 文档写的 | 实际 |
|---|---|---|
| 工程路径 | `E:\UniAppCode\...` | 本机在 `C:\Users\37549\Desktop\mobile\uni(vue)+spring\1211\`（解压后），`E:` 不存在 |
| JDK | "本机 JDK 21，`C:\Program Files\Java\latest\jdk-21`" | 本机默认 `java` 是 1.8，另有 `jdk-17`、`jdk-24`；工程 `pom.xml` 声明 17，class 版本 61 |
| Maven | `D:\apache-maven-3.9.6` | 本机在 `C:\Program Files\Java\apache-maven-3.9.11` |
| HBuilderX | 打开 `my-uni-project` | 本机未安装 HBuilderX（仅配置残留），前端当前无法运行 |
| 接口与代码 | 7 个接口 | 与 `ApiController.java` 完全一致 |
| 端口中 5174 | "5173 被占时顺延" | 合理，属经验值 |

结论：文档主体与工程代码对得上，**只有"环境准备"一节是作者机器上的路径**，换机上课前必须改。

## 7. 新增补充：分页懒加载（滑动到页底才加载）

> 本节为本次 md 新增，原 HTML 无此内容。目标：把 §5.4 的"点按钮翻页"扩展成"滑到底自动加载下一页"，并保持与现有 `spring.vue` 的变量、接口、错误处理风格一致。

### 7.0 已落地的文件与接线

| 文件 | 变更 | 作用 |
|---|---|---|
| `my-uni-project/utils/useLazyList.js` | 新增 | 通用分页懒加载模块，不依赖具体页面；负责追加、页码、`hasMore`、并发守卫、错误、行更新 |
| `my-uni-project/pages/spring/spring.vue` | 修改 | 表格外套纵向 `scroll-view`；用 `reactive(useLazyList(...))` 接管列表；保存改用 `patchItem` |
| `UniappSpring` | 未改 | `/api/users/page` 已返回 `page/totalPages`，天然支持 |

模块 API（`useLazyList.js`）：

```js
const lazy = useLazyList({
	pageSize: 5,
	fetchPage: (page, pageSize) => request({ url: '/users/page', data: { page, pageSize } })
})
const pageData = reactive(lazy)   // 模板继续写 pageData.list / pageData.page

await lazy.loadFirst()   // 首屏（替换）
lazy.loadPage(2)         // 精确跳页（替换）
lazy.loadMore()          // 触底（追加，内部有 loading/hasMore 守卫）
lazy.patchItem(id, row)  // 编辑保存后就地更新一行
lazy.reset()             // 清空并回到第一页
```

`reactive(lazy)` 会把 `list/page/total/totalPages/loading/error/hasMore` 这些 ref 自动解包，所以模板里的旧写法（`pageData.list`、`pageData.page`）一行都不用改。

### 7.1 先区分两种"到底"

| 语义 | 触发点 | 适用 |
|---|---|---|
| 页面到底 | 整个页面滚动到最底部（`onReachBottom`） | 列表就是整页主体时 |
| 容器到底 | 某个固定高度的 `scroll-view` 滚到底（`@scrolltolower`） | 列表只占页面一块时 |

`spring.vue` 当前的结构是：页面本身在滚，表格外面只有一层**横向** `scroll-view`，表格下方还有三组很长的"注解卡片"。如果用页面级 `onReachBottom`，用户要滑过所有注解才会触发加载，体验不对。所以：

- **本页推荐方案 B（纵向 scroll-view + `@scrolltolower`）**；
- 方案 A 作为通用写法一并给出，换到"列表即整页"的页面时直接用。

### 7.2 与现有按钮分页的区别

| 项 | 现有按钮分页 | 懒加载 |
|---|---|---|
| 列表赋值 | `pageData.list = data.list`（替换） | `pageData.list = pageData.list.concat(data.list)`（追加） |
| 页码来源 | 用户点上一页/下一页 | `pageData.page + 1`，以服务端返回的 `page` 为准 |
| 结束条件 | 按钮 `disabled` | `hasMore = page < totalPages` |
| 并发保护 | 无（按钮点了就发） | 必须有 `loading` 守卫 |

后端 `/api/users/page` 已经返回 `page`、`totalPages`，并在 `page` 越界时自动收敛，**接口不用改**。

### 7.3 方案 A：页面级 `onReachBottom`

如果不想抽模块，页面级写法如下（`@dcloudio/uni-app` 由 HBuilderX 编译器提供，无需 npm 安装）；工程实际已把这段逻辑收进 `useLazyList`，见 §7.0：

```js
import { onReachBottom } from '@dcloudio/uni-app'

const loadingMore = ref(false)
const hasMore = computed(() => pageData.page < pageData.totalPages)

// 替换原来的 loadPage：append 为 true 时追加而不是替换
async function loadPage(page, append = false) {
	if (loadingMore.value) return
	loadingMore.value = true
	tableMsg.value = append ? '加载更多...' : '加载中...'
	try {
		const data = await request({
			url: '/users/page',
			data: { page, pageSize: pageData.pageSize }
		})
		pageData.list = append ? pageData.list.concat(data.list) : data.list
		pageData.page = data.page              // 用服务端返回的页码，避免本地自增错位
		pageData.total = data.total
		pageData.totalPages = data.totalPages
		pageData.pageSize = data.pageSize
		if (!append) editingId.value = null    // 追加时不要打断正在编辑的行
		tableMsg.value = ''
	} catch (e) {
		tableMsg.value = '加载失败：' + e.message
	} finally {
		loadingMore.value = false
	}
}

function loadMore() {
	if (loadingMore.value || !hasMore.value) return
	loadPage(pageData.page + 1, true)
}

onReachBottom(loadMore)   // 页面滚到底时触发
```

`pages.json` 里给该页加触底距离（默认 50px，可按需调大提前加载）：

```json
{
	"path": "pages/spring/spring",
	"style": {
		"navigationBarTitleText": "Vue ↔ Spring 交互",
		"onReachBottomDistance": 100
	}
}
```

> 注意：页面级触底要求页面自身可滚（不能 `disableScroll: true`，内容高度要超过一屏）。本页内容足够长，条件满足；但触发点在"注解卡片之后"，这就是 7.1 推荐方案 B 的原因。

### 7.4 方案 B：表格区纵向 `scroll-view`（本页推荐）

把原来的横向表格包进一个**固定高度**的纵向滚动容器，触底只针对表格：

```html
<scroll-view
	class="table-body"
	scroll-y
	:lower-threshold="20"
	@scrolltolower="onReachTableBottom"
>
	<scroll-view class="table-scroll" scroll-x>
		<!-- 表格内容保持不变：.table / .tr / .td 等 -->
	</scroll-view>

	<view class="load-tip">{{ loadTip }}</view>
</scroll-view>
```

```js
// 页面只留一行转发，守卫都在模块里
function onReachTableBottom() {
	lazy.loadMore()
}
const loadTip = computed(() => {
	if (pageData.loading) return '加载中...'
	return pageData.hasMore ? '上滑加载更多' : '没有更多了'
})
```

```scss
.table-body {
	/* 必须给固定高度；320rpx 下首屏 5 行会略微超出，
	   用户要真的滑一下才触底，不会挂载即触发 */
	height: 320rpx;
	margin: 12rpx 0;
}
.load-tip {
	padding: 20rpx 0;
	text-align: center;
	font-size: 24rpx;
	color: #86909c;
}
```

注意两点：`lower-threshold` 单位是 px（20 即距底 20px 触发）；容器高度要略小于「表头 + 一页行数 + 提示」的总高，否则内容不足一屏时 `scrolltolower` 会在挂载时直接触发，一进来就连着加载到最后一页。

### 7.5 配套改造清单（不做会出错的地方）

1. **`hasMore` 与 `loading` 必须同时判**：只判一个时，快速连续滑动会重复请求同一页。
2. **页码不要用 `pageData.page++` 再请求**：请求失败时页码已被改掉，下次会跳页；用 `pageData.page + 1` 传参，成功后由服务端返回值回写。
3. **保存行后不能直接 `loadPage(pageData.page)`**：追加模式下这会把列表重置成"只有当前页"。两种改法任选：
   - 本地补丁（推荐，快）：

     ```js
     const payload = { id: row.id, name: draft.name, age: Number(draft.age), gender: draft.gender, city: draft.city, phone: draft.phone }
     await request({ url: '/users/update', method: 'POST', data: payload })
     lazy.patchItem(row.id, payload)   // 就地更新，追加模式下列表不会塌回
     editingId.value = null
     tableMsg.value = '保存成功'
     ```
   - 或从第 1 页重新加载到当前页（请求次数多，但状态最干净）。
4. **切换 `pageSize` / 点"刷新表格"时**：`loadPage(1)` 走替换分支，同时把 `hasMore` 复位（它由 `page/totalPages` 推导，赋值后自动正确）。
5. **保留原来的"上一页/下一页"按钮**：懒加载是增量能力，按钮负责精确跳页；两条路都走同一个 `loadPage`，只是 `append` 不同。
6. **空态判断**：原来 `pageData.list.length === 0` 仍成立；加载中再追加"加载中"提示，避免误显示"暂无数据"。
7. **如果改用方案 A**：把 `onReachBottomDistance` 加上，并确认页面没有 `disableScroll`；若页面被 `scroll-view` 包住，`onReachBottom` 不会触发，必须改用 `@scrolltolower`。

### 7.6 后端是否需要改

不需要。`/api/users/page` 已经具备懒加载所需的全部信息：

- 入参 `page/pageSize`，`page < 1` 自动纠正，`page > totalPages` 自动收敛；
- 返回 `page`（收敛后的真实页码）与 `totalPages`（结束判据）；
- 每次返回的是**新对象**（`USERS.subList(...).map(new User(...))`），追加到前端列表不会和内存对象共享引用。

如果要更严谨，可以在 `PageResult` 加一个 `hasMore` 字段，但前端用 `page < totalPages` 已经等价，教学上不必增加字段。

### 7.7 验收步骤（12 条数据、pageSize=5 时）

1. 进入交互页，表格显示第 1 页 5 条，页码"第 1 / 3 页"。
2. 在表格区滑到底：应只发一次 `page=2`，列表变成 10 条，页码"第 2 / 3 页"，底部提示仍是"上滑加载更多"。
3. 再滑到底：发一次 `page=3`，列表 12 条，页码"第 3 / 3 页"，底部变"没有更多了"。
4. 继续滑：**不再发请求**（Network 面板/后台控制台都不应出现第 4 次 `/users/page`）。
5. 快速连续滑两次：只应有一次请求在进行，第二次被 `loading` 挡掉。
6. 在第 3 页编辑并保存某行：列表仍保持 12 条、停留在当前页，不塌回第 1 页。
7. 点"刷新表格"：回到第 1 页 5 条，`hasMore` 恢复。
8. 后台停掉后再滑：底部显示"加载失败"，`loading` 复位，可以重试。

### 7.8 常见坑

| 现象 | 原因 | 处理 |
|---|---|---|
| `@scrolltolower` 不触发 | `scroll-view` 没给高度，或被内容撑开 | 设固定高度/`calc(100vh - …)` |
| `onReachBottom` 不触发 | 页面被 `scroll-view` 包住、`disableScroll: true`、内容不足一屏 | 改用 `@scrolltolower` 或放开滚动 |
| 同一页请求两次 | 无 loading 守卫，触底事件连续触发 | `if (loading \|\| !hasMore) return` |
| 翻到中间某页后数据错乱 | 先 `page++` 再请求，失败后页码已变 | 传 `page + 1`，成功后用服务端 `page` 回写 |
| 加载更多后编辑保存，列表只剩 5 条 | 保存后调用了替换模式的 `loadPage` | `patchItem` 就地更新或按页重载（见 7.5-3） |
| 一直请求空页 | 只判 `loading`，没判 `hasMore` | 用 `page < totalPages` 收口 |

### 7.9 本次落地的验证范围

| 检查 | 方法 | 结果 |
|---|---|---|
| 模块逻辑 | Node + Vue 3.5 直接跑 `useLazyList`，假 `fetchPage` 模拟 12 条 / 每页 5 条 | 14 项断言全过：首屏、追加、到底停止、并发只发一次、越界不发请求、错误复位、旧响应丢弃、`patchItem`、`reset` |
| 页面接线 | `vue/compiler-sfc` 解析并编译 `spring.vue` | `parse` / `compileScript` / `compileTemplate` 均无错误 |
| 响应式 | `reactive(lazy)` 后读 `pageData.list/loading/hasMore` | ref 自动解包，`loading/hasMore` 变化能触发 `computed` |
| 页面实际运行 | 本机无 HBuilderX，未执行 | **未真机/浏览器验证**；装好 HBuilderX 后按 §7.7 走一遍 |

---

## 8. 文档本身的问题（不影响使用，但换机前要知道）

| 位置 | 问题 |
|---|---|
| 二、环境准备 | 所有路径（`E:\UniAppCode`、`D:\apache-maven-3.9.6`、`latest\jdk-21`）都是作者机器上的；本机不存在，且工程要求 JDK 17 |
| 5.4 表格宽度 | 文档照抄 `.table{width:1080rpx}`，但七列宽度合计只有 970rpx，实际右侧会空 110rpx；讲课可顺带说明"表格宽度应与列宽和一致" |
| 5.4 保存时序 | 只写"成功后重新拉当前页"，未提"若改成追加模式要避免列表塌回"——本次补充 §7.5-3 已补上 |
| 九、自查清单 | 是交互式勾选（浏览器记住状态），打印/截图时不保留勾选 |
