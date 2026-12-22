<template>
	<view class="page">
		<!--
			导语：本页把「Vue 页面 ↔ Spring 后台」的交互拆成三块。
			每一块下面都有独立的注解卡片，说明这段代码为什么这样写、对应后台哪个接口。
		-->
		<view class="intro">
			<text class="intro-text">
				本页演示 uni-app（Vue3）如何与 Spring MVC 后台交互：① 发送/接收单值；② 接收集合；③ 可滑动、可编辑、可分页的表格。每个功能下方都有注解卡片，讲解对应的前端写法与后台接口。
			</text>
		</view>

		<view class="header">
			<text class="title">Vue ↔ Spring 交互</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<!-- 连接状态：显示后台地址，并给出健康检查结果 -->
		<view class="conn-bar">
			<view class="conn-dot" :class="healthOk ? 'ok' : 'bad'"></view>
			<text class="conn-text">后台 {{ baseUrl }}</text>
			<button size="mini" class="conn-btn" @click="checkHealth">测试连接</button>
		</view>
		<text class="health-msg">{{ healthMsg }}</text>

		<!-- ============ 功能 1：发送接收单值数据 ============ -->
		<view class="section">
			<text class="section-title">1. 发送 / 接收单值数据</text>
			<text class="tip">输入一个值发给后台，后台回显并加工（长度、大写）。GET 走 query，POST 走 JSON body。</text>
			<input
				class="single-input"
				v-model="singleInput"
				placeholder="输入一个值，例如 hello"
				confirm-type="done"
			/>
			<view class="btn-row">
				<button size="mini" type="primary" @click="sendSingleGet">GET 发送</button>
				<button size="mini" type="default" @click="sendSinglePost">POST 发送</button>
				<button size="mini" type="warn" @click="singleResult = ''">清空结果</button>
			</view>
			<view class="result-box">
				<text class="result-label">返回结果：</text>
				<text class="result-value">{{ singleResult }}</text>
			</view>

			<!-- 注解卡片：解释单值收发的两个按钮分别走什么请求 -->
			<view class="notes">
				<text class="notes-title">注解 · 单值收发</text>
				<view class="note-item" v-for="(line, i) in notesSingle" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<!-- ============ 功能 2：接收集合数据 ============ -->
		<view class="section">
			<text class="section-title">2. 接收集合数据</text>
			<text class="tip">后台用内存模拟 12 条用户数据，data 是一个数组。点按钮加载，列表展示姓名/城市。</text>
			<view class="btn-row">
				<button size="mini" type="primary" @click="loadUsers">加载集合</button>
				<button size="mini" @click="users = []">清空</button>
			</view>
			<view class="user-list">
				<view class="user-chip" v-for="u in users" :key="u.id">
					<text>{{ u.name }} · {{ u.city }}</text>
				</view>
				<text v-if="users.length === 0" class="empty">暂无数据，点「加载集合」</text>
			</view>
			<text class="collection-msg">{{ collectionMsg }}</text>

			<!-- 注解卡片：解释数组如何渲染、集合接口怎么用 -->
			<view class="notes">
				<text class="notes-title">注解 · 集合接收</text>
				<view class="note-item" v-for="(line, i) in notesList" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<!-- ============ 功能 3：表格（滑动 / 编辑 / 分页） ============ -->
		<view class="section">
			<text class="section-title">3. 表格：滑动 · 编辑 · 分页 · 懒加载</text>
			<text class="tip">横向滑动看全部列；点「编辑」改这一行，保存后写回后台内存；滑到表格底部自动加载下一页，底部分页按钮仍可精确跳页。</text>

			<!-- 纵向滚动容器：固定高度，滑到底触发 @scrolltolower 懒加载；
			     内层仍是原来的 scroll-x 横向表格，两层互不干扰 -->
			<scroll-view
				class="table-body"
				scroll-y
				:lower-threshold="20"
				@scrolltolower="onReachTableBottom"
			>
				<!-- scroll-x 让表格可以横向滑动；table 固定宽度，列多时超出可视区 -->
				<scroll-view class="table-scroll" scroll-x>
				<view class="table">
					<view class="tr th">
						<text class="td c-id">ID</text>
						<text class="td c-name">姓名</text>
						<text class="td c-age">年龄</text>
						<text class="td c-gender">性别</text>
						<text class="td c-city">城市</text>
						<text class="td c-phone">手机</text>
						<text class="td c-op">操作</text>
					</view>

					<view class="tr" v-for="row in pageData.list" :key="row.id">
						<template v-if="editingId === row.id">
							<text class="td c-id">{{ row.id }}</text>
							<input class="td c-name cell-input" v-model="draft.name" />
							<input class="td c-age cell-input" type="number" v-model="draft.age" />
							<input class="td c-gender cell-input" v-model="draft.gender" />
							<input class="td c-city cell-input" v-model="draft.city" />
							<input class="td c-phone cell-input" v-model="draft.phone" />
							<view class="td c-op op-cell">
								<text class="op save" @click="saveRow(row)">保存</text>
								<text class="op cancel" @click="cancelEdit">取消</text>
							</view>
						</template>
						<template v-else>
							<text class="td c-id">{{ row.id }}</text>
							<text class="td c-name">{{ row.name }}</text>
							<text class="td c-age">{{ row.age }}</text>
							<text class="td c-gender">{{ row.gender }}</text>
							<text class="td c-city">{{ row.city }}</text>
							<text class="td c-phone">{{ row.phone }}</text>
							<view class="td c-op op-cell">
								<text class="op edit" @click="startEdit(row)">编辑</text>
							</view>
						</template>
					</view>

					<view class="tr" v-if="!pageData.loading && pageData.list.length === 0">
						<text class="td empty-row">暂无数据，点「刷新表格」</text>
					</view>
				</view>
				</scroll-view>

				<view class="load-tip">{{ loadTip }}</view>
			</scroll-view>

			<!-- 分页控件 -->
			<view class="pager">
				<button size="mini" :disabled="pageData.page <= 1" @click="goPage(pageData.page - 1)">上一页</button>
				<text class="pager-info">
					第 {{ pageData.page }} / {{ pageData.totalPages || 1 }} 页 · 共 {{ pageData.total }} 条
				</text>
				<button size="mini" :disabled="pageData.page >= pageData.totalPages" @click="goPage(pageData.page + 1)">下一页</button>
			</view>
			<view class="btn-row">
				<button size="mini" type="primary" @click="loadPage(1)">刷新表格</button>
				<button size="mini" @click="editingId = null">退出编辑</button>
			</view>
			<text class="table-msg">{{ pageData.error ? '加载失败：' + pageData.error : tableMsg }}</text>

			<view class="notes">
				<text class="notes-title">注解 · 交互要点</text>
				<view class="note-item" v-for="(line, i) in notes" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive, computed } from 'vue'
	import { useLazyList } from '@/utils/useLazyList.js'

	// 后台地址。H5 在 localhost:5174 打开，请求 localhost:8080 属跨域，
	// 已在 Spring 的 CorsConfig 里放行。真机/小程序需改成电脑局域网 IP。
	const baseUrl = 'http://localhost:8080/api'

	const healthOk = ref(false)
	const healthMsg = ref('尚未测试连接，点「测试连接」检查后台是否启动')

	/**
	 * 统一请求封装：把回调式的 uni.request 变成 Promise，页面里就能用 async/await。
	 * options: { url, method?, data? }，url 会自动拼上 baseUrl 前缀。
	 * 两层错误检查：
	 *   1) HTTP 层 res.statusCode —— 网络/服务器错误（如 404、500）
	 *   2) 业务层 body.code —— 后台 ApiResult 里的 code（200 成功）
	 * 成功时只 resolve(body.data)，调用方拿到的直接是数据，不用层层拆包。
	 */
	function request(options) {
		return new Promise((resolve, reject) => {
			uni.request({
				url: baseUrl + options.url,
				method: options.method || 'GET',   // 不传 method 默认 GET
				data: options.data,                // GET 会拼成 query；POST 作为 body
				header: { 'Content-Type': 'application/json' },
				success: (res) => {
					const body = res.data
					if (res.statusCode === 200 && body && body.code === 200) {
						resolve(body.data)         // 只把 data 交给调用方
					} else {
						// 优先显示后台返回的 message，没有就用 HTTP 状态码
						reject(new Error((body && body.message) || ('HTTP ' + res.statusCode)))
					}
				},
				fail: (err) => reject(new Error(err.errMsg || '网络错误')) // 断网/跨域失败走这里
			})
		})
	}

	function goHome() {
		uni.reLaunch({ url: '/pages/index/index' })
	}

	async function checkHealth() {
		healthMsg.value = '正在连接...'
		try {
			const data = await request({ url: '/health' })
			healthOk.value = true
			healthMsg.value = '连接成功：' + data
		} catch (e) {
			healthOk.value = false
			healthMsg.value = '连接失败：' + e.message + '（请先启动 UniappSpring）'
		}
	}

	// ---------- 功能 1：单值发送接收 ----------
	const singleInput = ref('hello uni-app')  // 输入框的值，默认值方便直接点按钮测试
	const singleResult = ref('')              // 显示后台返回结果的文本
	const singleMethod = ref('GET')           // 记录最近一次用的方法（数据里会带 method 字段）

	// 模板里两个按钮分别调用下面两个函数，内部复用 sendSingle
	function sendSingleGet() { return sendSingle('GET') }
	function sendSinglePost() { return sendSingle('POST') }

	async function sendSingle(method) {
		singleMethod.value = method
		singleResult.value = '请求中...'
		try {
			let data
			if (method === 'GET') {
				// GET：参数拼在 url 上，后台用 @RequestParam 接收
				data = await request({ url: '/single', data: { value: singleInput.value } })
			} else {
				// POST：参数放在 body 里，后台用 @RequestBody 接收
				data = await request({ url: '/single', method: 'POST', data: { value: singleInput.value } })
			}
			singleResult.value =
				`原样回显：${data.value}\n字符长度：${data.length}\n转为大写：${data.upper}` +
				(data.method ? `\n请求方式：${data.method}` : `\n服务端时间：${data.serverTime}`)
		} catch (e) {
			singleResult.value = '请求失败：' + e.message
		}
	}

	// ---------- 功能 2：接收集合数据 ----------
	const users = ref([])
	const collectionMsg = ref('')

	async function loadUsers() {
		collectionMsg.value = '加载中...'
		try {
			// 后台返回 data 是数组，直接赋给 ref 即可
			users.value = await request({ url: '/users' })
			collectionMsg.value = '收到 ' + users.value.length + ' 条数据'
		} catch (e) {
			collectionMsg.value = '加载失败：' + e.message
		}
	}

	// ---------- 功能 3：表格（滑动 / 编辑 / 分页 + 触底懒加载） ----------
	// 分页与懒加载的公共逻辑抽到 utils/useLazyList.js：
	// 页面只负责“怎么请求一页”，追加/页码/结束判断/并发守卫都由模块处理。
	const lazy = useLazyList({
		pageSize: 5,
		// fetchPage 只要返回 { list, total, page, pageSize, totalPages }
		fetchPage: (page, pageSize) => request({
			url: '/users/page',
			data: { page: page, pageSize: pageSize }
		})
	})
	// reactive 包一层：模板里继续写 pageData.list / pageData.page，
	// 同时 list/loading/hasMore 这些 ref 会被自动解包，改动仍然响应式。
	const pageData = reactive(lazy)

	const editingId = ref(null)
	const draft = reactive({ id: null, name: '', age: '', gender: '', city: '', phone: '' })
	const tableMsg = ref('')

	// 表格底部状态：加载中 / 还能加载 / 没有更多
	const loadTip = computed(() => {
		if (pageData.loading) return '加载中...'
		return pageData.hasMore ? '上滑加载更多' : '没有更多了'
	})

	// 刷新 / 精确跳页：替换模式（列表变成目标页，不追加）
	async function loadPage(page) {
		tableMsg.value = ''
		editingId.value = null
		await lazy.loadPage(page)
	}

	function goPage(page) {
		if (page < 1 || (pageData.totalPages && page > pageData.totalPages)) return
		loadPage(page)
	}

	// 滑到表格底部：追加下一页（loading 与 hasMore 双守卫在模块内部）
	function onReachTableBottom() {
		lazy.loadMore()
	}

	function startEdit(row) {
		editingId.value = row.id
		// 拷贝一份到草稿，编辑时不直接改表格原数据
		draft.id = row.id
		draft.name = row.name
		draft.age = String(row.age)
		draft.gender = row.gender
		draft.city = row.city
		draft.phone = row.phone
	}

	function cancelEdit() {
		editingId.value = null
	}

	async function saveRow(row) {
		tableMsg.value = '保存中...'
		try {
			const payload = {
				id: row.id,
				name: draft.name,
				age: Number(draft.age),
				gender: draft.gender,
				city: draft.city,
				phone: draft.phone
			}
			// 写回后台内存；成功后只就地更新这一行。
			// 追加模式下列表可能已有多页，整页重拉会塌回“只有当前页”。
			await request({ url: '/users/update', method: 'POST', data: payload })
			lazy.patchItem(row.id, payload)
			editingId.value = null
			tableMsg.value = '保存成功'
		} catch (e) {
			tableMsg.value = '保存失败：' + e.message
		}
	}

	// ===== 以下三组注解会显示在页面上，分别对应三个功能区 =====
	// 注解组 1：单值收发
	const notesSingle = [
		'请求封装 request()：把 uni.request 包成 Promise，统一拼 baseUrl、统一判断 res.statusCode（HTTP 状态）和 body.code（业务状态），成功只返回 data，失败抛 Error。页面里用 try/catch 接住错误。',
		'GET 发送：参数放在 options.data 里，uni.request 会把它拼到 URL 查询串（/api/single?value=xxx），后台用 @RequestParam String value 接收。',
		'POST 发送：指定 method: POST，参数作为 JSON body 发出，后台用 @RequestBody Map 接收。header 设 Content-Type: application/json 才能被正确解析。',
		'v-model="singleInput" 实现输入框和变量的双向绑定：用户输入 → singleInput 变化；代码改 singleInput → 输入框同步显示。',
		'后台对单值做了加工：原样回显 value、计算 length、转 upper 大写，证明数据确实到了服务端并被处理，而不是前端自己算的。',
		'点击按钮调用 sendSingleGet / sendSinglePost 两个包装函数，内部复用 sendSingle(method)，减少重复代码。'
	]

	// 注解组 2：集合接收
	const notesList = [
		'集合接口 GET /api/users 的 data 是数组（后台内存里的 12 条 User），拿到后直接赋给 users.value。',
		'模板用 v-for="u in users" :key="u.id" 把数组渲染成一排标签；:key 用唯一 id，方便 Vue 复用节点、提高更新效率。',
		'v-if="users.length === 0" 处理空状态：没数据时显示提示文字，避免页面空白让用户困惑。',
		'collectionMsg 显示加载状态（加载中/收到几条/失败原因），这是接口调试时最直观的反馈。',
		'后台每次收到请求都会在命令行打印接口名和参数（ApiController 里的 logReceive），可以同时观察前台页面和后台控制台。'
	]

	// 注解组 3：表格（滑动 / 编辑 / 分页）
	const notes = [
		'表格横向滑动用 <scroll-view scroll-x>，内部 .table 设固定宽度 1080rpx；列数多时超出可视区即可左右滑动，这是 uni-app 里做宽表格的通用做法。',
		'表头 .th 和数据行 .tr 都是 flex 布局，每列用固定宽度（.c-id/.c-name/...），保证表头和数据列对齐。',
		'行编辑用 editingId 判断当前行是否处于编辑态：相等时该行渲染 input 输入框，否则渲染普通文本；同一时刻只允许编辑一行。',
		'草稿放 draft 而不是直接改原数据：点「编辑」时把该行拷贝到 draft，点「取消」不动原数据，点「保存」才提交，避免误改。',
		'保存走 POST /api/users/update，把整个 User 对象发回后台；后台按 id 在内存集合里替换，前端用 patchItem 就地更新这一行，追加模式下列表不会塌回第一页。',
		'分页由后台 /api/users/page 完成：前端传 page 和 pageSize，后台返回 { list, total, page, pageSize, totalPages }；上一页/下一页按钮根据边界自动禁用。',
		'懒加载在 utils/useLazyList.js：表格套一层纵向 scroll-view，滑到底触发 @scrolltolower → loadMore() 追加下一页；loading 与 hasMore 双守卫，页码以服务端返回为准。',
		'跨域：H5 从 5174 请求 8080 属跨域，后台 CorsConfig 已放行；真机或小程序需把 baseUrl 改成电脑局域网 IP 并关闭电脑防火墙。',
		'注意：数据是内存模拟的，后台重启后会还原成初始 12 条；表格的编辑保存只对当前运行的服务有效。'
	]

	// 进页面先测试连接并加载表格第一页
	checkHealth()
	loadPage(1)
</script>

<style scoped lang="scss">
	.page {
		min-height: 100vh;
		padding: 24rpx;
		box-sizing: border-box;
		background: #f7f8fa;
	}
	.intro {
		background: #fff8e8;
		border-radius: 16rpx;
		padding: 20rpx;
		margin-bottom: 20rpx;
	}
	.intro-text {
		font-size: 24rpx;
		color: #6b4a00;
		line-height: 1.7;
	}
	.header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
	}
	.title {
		font-size: 38rpx;
		font-weight: 600;
		color: #1f2329;
	}
	.back {
		font-size: 26rpx;
		color: #2979ff;
		padding: 10rpx 18rpx;
		background: #e8f3ff;
		border-radius: 12rpx;
	}
	.conn-bar {
		display: flex;
		align-items: center;
		background: #fff;
		border-radius: 16rpx;
		padding: 18rpx 20rpx;
	}
	.conn-dot {
		width: 16rpx;
		height: 16rpx;
		border-radius: 50%;
		margin-right: 14rpx;
	}
	.conn-dot.ok { background: #00b42a; }
	.conn-dot.bad { background: #f53f3f; }
	.conn-text {
		flex: 1;
		font-size: 24rpx;
		color: #4e5969;
	}
	.conn-btn { margin: 0; }
	.health-msg {
		display: block;
		font-size: 22rpx;
		color: #86909c;
		margin: 12rpx 4rpx 0;
	}
	.section {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx 20rpx;
		margin-top: 20rpx;
	}
	.section-title {
		display: block;
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2329;
		margin-bottom: 12rpx;
	}
	.tip {
		display: block;
		font-size: 22rpx;
		color: #86909c;
		line-height: 1.6;
		margin-bottom: 18rpx;
	}
	.btn-row {
		display: flex;
		flex-wrap: wrap;
		gap: 14rpx;
		margin: 16rpx 0;
	}
	.btn-row button { margin: 0; }
	.single-input {
		width: 100%;
		height: 76rpx;
		background: #f7f8fa;
		border-radius: 12rpx;
		padding: 0 20rpx;
		box-sizing: border-box;
		font-size: 28rpx;
	}
	.result-box {
		background: #f2f8ff;
		border-radius: 12rpx;
		padding: 18rpx;
	}
	.result-label {
		display: block;
		font-size: 22rpx;
		color: #86909c;
		margin-bottom: 8rpx;
	}
	.result-value {
		display: block;
		font-size: 26rpx;
		color: #1f2329;
		white-space: pre-line;
		line-height: 1.6;
	}
	.user-list {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}
	.user-chip {
		background: #e8ffea;
		color: #00a870;
		font-size: 24rpx;
		padding: 10rpx 16rpx;
		border-radius: 999rpx;
	}
	.empty {
		font-size: 24rpx;
		color: #c9cdd4;
	}
	.collection-msg {
		display: block;
		font-size: 22rpx;
		color: #86909c;
		margin-top: 12rpx;
	}

	/* ---------- 表格 ---------- */
	/* 纵向滚动容器：必须给固定高度，scroll-view 才会真的滚动并触发 scrolltolower */
	.table-body {
		/* 320rpx 下首屏 5 行 + 表头会略微超出，用户必须真的滑动才会触底，
		   不会因为内容不足一屏而在挂载时就触发 scrolltolower */
		height: 320rpx;
		margin: 12rpx 0;
	}
	.load-tip {
		padding: 20rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: #86909c;
	}
	.table-scroll {
		width: 100%;
		white-space: nowrap;
		margin: 0;
	}
	.table {
		display: inline-block;
		min-width: 100%;
		width: 1080rpx;
		border: 2rpx solid #e5e6eb;
		border-radius: 12rpx;
		overflow: hidden;
	}
	.tr {
		display: flex;
		align-items: stretch;
		border-bottom: 2rpx solid #f2f3f5;
	}
	.tr:last-child { border-bottom: none; }
	.th {
		background: #f7f8fa;
	}
	.td {
		font-size: 24rpx;
		color: #4e5969;
		padding: 16rpx 10rpx;
		border-right: 2rpx solid #f2f3f5;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
	}
	.th .td {
		color: #1f2329;
		font-weight: 600;
	}
	.c-id { width: 90rpx; }
	.c-name { width: 150rpx; }
	.c-age { width: 110rpx; }
	.c-gender { width: 110rpx; }
	.c-city { width: 150rpx; }
	.c-phone { width: 220rpx; }
	.c-op { width: 140rpx; border-right: none; }
	.cell-input {
		width: 100%;
		height: 56rpx;
		background: #fff;
		border: 2rpx solid #2979ff;
		border-radius: 8rpx;
		padding: 0 8rpx;
		box-sizing: border-box;
		font-size: 24rpx;
	}
	.op-cell {
		gap: 8rpx;
	}
	.op {
		font-size: 24rpx;
		color: #2979ff;
	}
	.empty-row {
		width: 100%;
		justify-content: center;
		color: #c9cdd4;
		padding: 30rpx;
	}
	.pager {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 10rpx;
		margin: 18rpx 0;
	}
	.pager button { margin: 0; }
	.pager-info {
		font-size: 24rpx;
		color: #4e5969;
	}
	.table-msg {
		display: block;
		font-size: 22rpx;
		color: #2979ff;
		margin-top: 8rpx;
	}

	/* ---------- 注解卡片 ---------- */
	.notes {
		background: #fff8e8;
		border-radius: 12rpx;
		padding: 18rpx;
		margin-top: 20rpx;
	}
	.notes-title {
		display: block;
		font-size: 26rpx;
		font-weight: 600;
		color: #cb8700;
		margin-bottom: 12rpx;
	}
	.note-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 10rpx;
	}
	.note-index {
		width: 40rpx;
		height: 40rpx;
		line-height: 40rpx;
		text-align: center;
		border-radius: 50%;
		background: #ffb400;
		color: #fff;
		font-size: 20rpx;
		margin-right: 12rpx;
		flex-shrink: 0;
	}
	.note-line {
		flex: 1;
		font-size: 23rpx;
		color: #6b4a00;
		line-height: 1.6;
	}
</style>
