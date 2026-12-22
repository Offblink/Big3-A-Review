<template>
	<!-- page-meta 必须作为页面根节点下的第一个元素 -->
	<page-meta :page-style="'background-color:' + bgColor"></page-meta>
	<view class="page">
		<view class="header">
			<text class="title">导航与跳转</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<view class="intro">
			<text class="intro-text">
				页面跳转有两种写法：模板里用 navigator 组件，逻辑里用 uni 路由 API。它们底层是同一套页面栈，只是使用场景不同。
			</text>
		</view>

		<view class="section">
			<text class="section-title">1. navigator 组件 open-type（H5 下改用等价 API）</text>
			<view class="intro" style="margin-bottom: 16rpx;">
				<text class="intro-text">
					当前 HBuilderX 编译出的 H5 版本里，navigator 渲染出的 &lt;a&gt; 链接是 history 形式，但页面跑的是 hash 路由，点击不会跳转。下面用 view + 等价的路由 API 演示相同效果，注解里仍保留 navigator 组件的用法说明。
				</text>
			</view>
			<view class="nav-card" hover-class="nav-hover" @click="goContainer">
				<text>navigateTo → 保留当前页，跳转到基础容器</text>
				<text class="arrow">›</text>
			</view>
			<view class="nav-card" hover-class="nav-hover" @click="replaceToForm">
				<text>redirectTo → 关闭当前页，跳转到表单</text>
				<text class="arrow">›</text>
			</view>
			<view class="nav-card" hover-class="nav-hover" @click="goUniui">
				<text>reLaunch → 关闭所有页，打开 uni-ui 页</text>
				<text class="arrow">›</text>
			</view>
			<view class="nav-card" hover-class="nav-hover" @click="back">
				<text>navigateBack → 返回上一页（delta=1）</text>
				<text class="arrow">›</text>
			</view>

			<view class="notes">
				<text class="notes-title">注解 · navigator</text>
				<view class="note-item" v-for="(line, i) in notes.navigator" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">2. 路由 API（逻辑中跳转）</text>
			<view class="btn-row">
				<button size="mini" type="primary" @click="goContainer">uni.navigateTo</button>
				<button size="mini" @click="replaceToForm">uni.redirectTo</button>
				<button size="mini" @click="relaunchHome">uni.reLaunch</button>
				<button size="mini" @click="back">uni.navigateBack</button>
				<button size="mini" @click="setTitle">修改标题</button>
				<button size="mini" @click="setNavColor">修改导航栏颜色</button>
			</view>
			<text class="tip">API 调用结果：{{ apiResult }}</text>

			<view class="notes">
				<text class="notes-title">注解 · 路由 API</text>
				<view class="note-item" v-for="(line, i) in notes.api" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">3. page-meta 动态页面样式</text>
			<view class="btn-row">
				<button size="mini" v-for="item in colors" :key="item.name" @click="changeBg(item.value)">
					{{ item.name }}
				</button>
			</view>
			<text class="tip">当前背景色：{{ bgColor }}</text>

			<view class="notes">
				<text class="notes-title">注解 · page-meta</text>
				<view class="note-item" v-for="(line, i) in notes.pageMeta" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">4. switchTab 为什么这里没有示例</text>
			<text class="tip">
				switchTab 只能跳转到 pages.json 中 tabBar.list 配置过的页面。本项目还没有配置 tabBar，所以这里只说明用法，不提供可点击示例。
			</text>
			<view class="notes">
				<text class="notes-title">注解 · tabBar 配置</text>
				<view class="note-item" v-for="(line, i) in notes.tabBar" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'

	// 返回首页：navigator 组件在当前 H5 编译环境下点击无效，改用 reLaunch
	const goHome = () => uni.reLaunch({ url: '/pages/index/index' })

	const bgColor = ref('#f7f8fa')
	const apiResult = ref('尚未调用路由 API')
	const colors = ref([
		{ name: '默认', value: '#f7f8fa' },
		{ name: '浅蓝', value: '#e8f3ff' },
		{ name: '浅绿', value: '#e8ffea' }
	])

	function showResult(name, res) {
		apiResult.value = `${name} 成功`
	}

	function showError(name, err) {
		apiResult.value = `${name} 失败：${err.errMsg || '未知原因'}`
	}

	function goContainer() {
		// navigateTo 保留当前页，目标页出栈后可返回
		uni.navigateTo({
			url: '/pages/container/container',
			success: () => showResult('navigateTo'),
			fail: err => showError('navigateTo', err)
		})
	}

	function replaceToForm() {
		// redirectTo 关闭当前页，再打开新页，因此没有返回按钮
		uni.redirectTo({
			url: '/pages/form/form',
			success: () => showResult('redirectTo'),
			fail: err => showError('redirectTo', err)
		})
	}

	function relaunchHome() {
		// reLaunch 清空整个页面栈，常用于退出登录、切换账号
		uni.reLaunch({
			url: '/pages/index/index',
			success: () => showResult('reLaunch'),
			fail: err => showError('reLaunch', err)
		})
	}

	function goUniui() {
		// 等价于 navigator 的 open-type="reLaunch" url="/pages/uniui/uniui"
		uni.reLaunch({
			url: '/pages/uniui/uniui',
			success: () => showResult('reLaunch'),
			fail: err => showError('reLaunch', err)
		})
	}

	function back() {
		// delta 表示返回几层，默认 1
		uni.navigateBack({
			delta: 1,
			fail: err => showError('navigateBack', err)
		})
	}

	function setTitle() {
		uni.setNavigationBarTitle({ title: '导航示例页' })
		apiResult.value = '导航栏标题已改为「导航示例页」'
	}

	function setNavColor() {
		uni.setNavigationBarColor({
			frontColor: '#ffffff',
			backgroundColor: '#2979ff'
		})
		apiResult.value = '导航栏颜色已修改'
	}

	function changeBg(value) {
		// page-meta 的 page-style 是响应式的，改 ref 即可生效
		bgColor.value = value
	}

	onMounted(() => {
		uni.setNavigationBarTitle({ title: '导航与跳转' })
	})

	const notes = {
		navigator: [
			'navigator 是声明式跳转组件，url 必须以 / 开头且页面已在 pages.json 注册，例如 /pages/container/container。',
			'open-type 决定跳转方式：navigateTo 保留当前页、redirectTo 关闭当前页、reLaunch 关闭所有页、navigateBack 返回、switchTab 跳 tabBar 页。',
			'navigateTo 会把页面压入页面栈，最多 10 层；超过后需要用 redirectTo 或 reLaunch。',
			'navigateTo 不能跳转到 tabBar 页面，跳 tabBar 页必须用 switchTab。',
			'delta 只对 navigateBack 有效，表示返回多少层；hover-class 设置点击时的样式类。',
			'组件适合模板里的静态跳转；逻辑里根据条件跳转时用 uni 路由 API。',
			'实测坑：当前 HBuilderX 编译出的 H5 版本中，navigator 渲染成 <a href="/pages/xxx">，而 H5 使用 hash 路由（#/pages/xxx），点击不会触发跳转；因此本项目所有入口都改用 @click + uni 路由 API，各端都能正常工作。'
		],
		api: [
			'uni.navigateTo / redirectTo / reLaunch 都接收 { url, success, fail, complete }，url 规则和 navigator 一致。',
			'fail 常见原因：目标页面未在 pages.json 注册、页面栈超过 10 层、用 navigateTo 跳了 tabBar 页。',
			'uni.navigateBack({ delta })：delta 默认 1；如果页面栈只有一层，调用会失败。',
			'uni.setNavigationBarTitle 只能改标题，uni.setNavigationBarColor 可以改前景色和背景色（frontColor 只支持 #ffffff / #000000）。',
			'这些 API 都是 uni 前缀，不能用 wx. 直接调用，否则无法跨端。'
		],
		pageMeta: [
			'page-meta 用于运行时动态修改页面属性，必须作为页面的第一个节点。',
			'常用属性：page-style、page-font-size、navigation-bar-title-text、navigation-bar-background-color 等。',
			'与 pages.json 里的 style 区别：pages.json 是静态配置，page-meta 可以在运行时用响应式数据修改。',
			'这里点击颜色按钮改的是 bgColor，page-style 会跟着重新计算。',
			'各端支持程度不同，小程序端部分属性无效，重要样式仍应写在 pages.json 或页面样式里。'
		],
		tabBar: [
			'tabBar 要在 pages.json 顶层配置，包含 color、selectedColor、list 等字段。',
			'list 中每一项至少要有 pagePath 和 text，iconPath / selectedIconPath 是可选图标。',
			'pagePath 对应的页面必须在 pages 数组中，且通常放在 pages 前几项。',
			'配置后跳转 tabBar 页面只能用 uni.switchTab({ url })，且 url 不能带查询参数。',
			'本项目目前没有配置 tabBar，因此没有可点击的 switchTab 示例。'
		]
	}
</script>

<style scoped lang="scss">
	.page {
		min-height: 100vh;
		padding: 24rpx;
		box-sizing: border-box;
	}
	.header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 24rpx;
	}
	.title {
		font-size: 36rpx;
		font-weight: 600;
		color: #1f2329;
	}
	.back {
		font-size: 26rpx;
		color: #2979ff;
		padding: 8rpx 16rpx;
		border: 2rpx solid #2979ff;
		border-radius: 28rpx;
	}
	.intro {
		background: #fff8e6;
		border-left: 6rpx solid #f7ba1e;
		padding: 18rpx 20rpx;
		border-radius: 8rpx;
		margin-bottom: 24rpx;
	}
	.intro-text {
		font-size: 24rpx;
		color: #6b4a00;
		line-height: 1.7;
	}
	.section {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 24rpx;
	}
	.section-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #1f2329;
		margin-bottom: 20rpx;
	}
	.nav-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 22rpx 0;
		border-bottom: 2rpx solid #f2f3f5;
		font-size: 26rpx;
		color: #4e5969;
	}
	.nav-hover {
		background: #f2f3f5;
	}
	.arrow {
		font-size: 36rpx;
		color: #c9cdd4;
	}
	.btn-row {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}
	.tip {
		display: block;
		margin-top: 14rpx;
		font-size: 22rpx;
		color: #86909c;
		line-height: 1.6;
	}
	.notes {
		margin-top: 24rpx;
		padding: 18rpx 20rpx;
		background: #f7f9fc;
		border-left: 6rpx solid #2979ff;
		border-radius: 8rpx;
	}
	.notes-title {
		display: block;
		font-size: 24rpx;
		font-weight: 600;
		color: #1f2329;
		margin-bottom: 12rpx;
	}
	.note-item {
		display: flex;
		align-items: flex-start;
		margin-bottom: 10rpx;
	}
	.note-index {
		flex-shrink: 0;
		width: 32rpx;
		height: 32rpx;
		line-height: 32rpx;
		text-align: center;
		margin-right: 12rpx;
		border-radius: 50%;
		background: #2979ff;
		color: #fff;
		font-size: 20rpx;
	}
	.note-line {
		flex: 1;
		font-size: 22rpx;
		color: #4e5969;
		line-height: 1.7;
	}
</style>
