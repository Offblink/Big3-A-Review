<template>
	<view class="page">
		<view class="header">
			<text class="title">基础容器组件</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<view class="intro">
			<text class="intro-text">
				本页演示 uni-app 最常用的 5 个容器/文本类组件。每个示例下面都附了使用要点，包含属性、事件和跨端差异。
			</text>
		</view>

		<view class="section">
			<text class="section-title">1. view + text</text>
			<!-- view 是通用容器，相当于 HTML 的 div；flex 布局写在 view 的 class 上 -->
			<view class="row">
				<view class="box box-a" hover-class="box-hover">A</view>
				<view class="box box-b" hover-class="box-hover">B</view>
				<view class="box box-c" hover-class="box-hover">C</view>
			</view>
			<!-- text 内的文字才能被长按选中；selectable 开启选中 -->
			<text class="tip" selectable space="ensp">
				text 支持 selectable、space、decode 等属性，这段文本可以长按选中。
			</text>

			<view class="notes">
				<text class="notes-title">注解 · view</text>
				<view class="note-item" v-for="(line, i) in notes.view" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · text</text>
				<view class="note-item" v-for="(line, i) in notes.text" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">2. scroll-view 横向滚动</text>
			<!-- 横向滚动三要素：scroll-x、white-space: nowrap、子元素 inline-block -->
			<scroll-view class="scroll-x" scroll-x>
				<view v-for="item in chips" :key="item" class="chip">{{ item }}</view>
			</scroll-view>

			<view class="notes">
				<text class="notes-title">注解 · scroll-view（横向）</text>
				<view class="note-item" v-for="(line, i) in notes.scrollX" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section"> <!-- 纵向滚动 
			
			
			-->
			<text class="section-title">3. scroll-view 纵向滚动</text>
			<scroll-view
				class="scroll-y"
				scroll-y
				:scroll-into-view="targetId"
				:lower-threshold="40"
				@scrolltolower="onScrollToLower"
			>
				<view
					v-for="n in 12"
					:key="n"
					:id="'item-' + n"
					class="list-row"
				>
					列表项 {{ n }}
				</view>
			</scroll-view>
			<button size="mini" type="primary" @click="scrollToBottom">滚动到底部</button>

			<view class="notes">
				<text class="notes-title">注解 · scroll-view（纵向与事件）</text>
				<view class="note-item" v-for="(line, i) in notes.scrollY" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">4. swiper 轮播</text>
			<swiper
				class="swiper"
				:indicator-dots="true"
				:autoplay="true"
				:interval="2500"
				:duration="400"
				:circular="true"
				indicator-color="#d8d8d8"
				indicator-active-color="#2979ff"
				@change="onSwiperChange"
			>
				<swiper-item v-for="item in slides" :key="item">
					<view class="slide">{{ item }}</view>
				</swiper-item>
			</swiper>
			<text class="tip">当前轮播索引：{{ currentSlide }}</text>

			<view class="notes">
				<text class="notes-title">注解 · swiper / swiper-item</text>
				<view class="note-item" v-for="(line, i) in notes.swiper" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">5. rich-text 富文本</text>
			<rich-text :nodes="richNodes"></rich-text>

			<view class="notes">
				<text class="notes-title">注解 · rich-text</text>
				<view class="note-item" v-for="(line, i) in notes.richText" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'

	// 返回首页：navigator 组件在当前 H5 编译环境下点击无效，改用 reLaunch
	const goHome = () => uni.reLaunch({ url: '/pages/index/index' })

	// chips：横向 scroll-view 的内容，用 v-for 渲染
	const chips = ref(['view', 'text', 'scroll-view', 'swiper', 'rich-text', 'navigator'])

	// slides：swiper 的数据源，一个 swiper-item 对应一页
	const slides = ref(['轮播第一页', '轮播第二页', '轮播第三页'])
	const currentSlide = ref(0)

	// rich-text 可以直接传 HTML 字符串，也可以传节点数组
	const richNodes = ref(
		'<div style="color:#2979ff;font-size:28rpx;line-height:1.8">这是 rich-text 渲染的 <b>HTML 片段</b>，适合展示简单富文本。</div>'
	)

	// scroll-into-view 需要的是子元素的 id（不带 #）
	const targetId = ref('')

	function onSwiperChange(e) {
		// e.detail.current 是当前页索引，从 0 开始
		currentSlide.value = e.detail.current
	}

	function onScrollToLower() {
		uni.showToast({ title: '触底了，可在这里加载更多', icon: 'none' })
	}

	function scrollToBottom() {
		targetId.value = 'item-12'
		// 清空后再赋值，保证连续点击时仍能触发滚动
		setTimeout(() => { targetId.value = '' }, 300)
	}

	// 页面注解：拆成对象，模板里按组件名取用，避免每段重复写结构
	const notes = {
		view: [
			'view 是最通用的容器，跨端分别编译成 H5 的 div、App 的原生视图、小程序的 view。',
			'常用属性：hover-class 指定按下的样式类，hover-stay-time 控制按下态保持时间，hover-stop-propagation 阻止事件冒泡。',
			'布局完全依赖 CSS，推荐使用 flex；小程序端对部分 CSS 选择器支持有限，尽量用 class 而非标签选择器。',
			'view 内可嵌套任意组件；不要通过 document / DOM API 操作它，跨端会失效。'
		],
		text: [
			'text 用于包裹文字，只有 text 内的文字才能被长按选中（需加 selectable）。',
			'space 属性控制空格显示：ensp 半个中文字符、emsp 一个中文字符、nbsp 不换行空格。',
			'decode 为 true 时会解析 &nbsp;、&lt; 等 HTML 实体。',
			'text 内只能嵌套 text，不能放 view、image 等容器类组件。'
		],
		scrollX: [
			'横向滚动必须同时满足：scroll-x 为 true、容器 white-space: nowrap、子元素 display: inline-block。',
			'scroll-view 不会自动撑开父容器宽度，需要给容器一个明确宽度（通常 100%）。',
			'常用事件：@scroll 滚动时触发，@scrolltoupper 滚到顶部，@scrolltolower 滚到底部。',
			'上例没有监听事件，只演示布局；真实业务里常在 scrolltolower 里做分页加载。'
		],
		scrollY: [
			'纵向滚动必须给 scroll-view 一个固定高度，否则它会被内容撑开，看起来“没有滚动”。',
			'scroll-into-view 的值必须是子元素的 id（例如 item-12，不带 #），点击按钮后滚到对应位置。',
			'lower-threshold 表示距底部多少 px 触发 scrolltolower，这里是 40。',
			'小程序端滚动区域里节点过多会卡顿，建议配合虚拟列表或分页加载。'
		],
		swiper: [
			'swiper-item 必须是 swiper 的直接子节点，不能包一层 view 再放 swiper-item。',
			'swiper 必须设置高度（这里是 260rpx），宽高由父容器和 swiper 自身决定。',
			'indicator-dots 显示指示点；indicator-color / indicator-active-color 分别设置未选中和选中颜色。',
			'circular 开启无缝循环；interval 是自动切换间隔（毫秒），duration 是切换动画时长。',
			'@change 事件的 e.detail.current 是当前页索引，从 0 开始。'
		],
		richText: [
			'nodes 支持 HTML 字符串（如这里）或节点数组两种写法。',
			'组件会过滤 script、onclick 等危险标签和事件属性，因此不能渲染交互内容。',
			'图片宽度建议用内联 style（如 width:100%）控制，否则小程序端可能溢出。',
			'复杂富文本（含视频、表格、交互）建议改用 web-view 或专用插件。'
		]
	}
</script>

<style scoped lang="scss">
	.page {
		min-height: 100vh;
		padding: 24rpx;
		box-sizing: border-box;
		background: #f7f8fa;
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
	.row {
		display: flex;
		gap: 16rpx;
	}
	.box {
		flex: 1;
		height: 90rpx;
		line-height: 90rpx;
		text-align: center;
		color: #fff;
		border-radius: 12rpx;
		font-size: 28rpx;
	}
	.box-hover {
		opacity: 0.75;
	}
	.box-a { background: #5470c6; }
	.box-b { background: #91cc75; }
	.box-c { background: #fac858; }
	.tip {
		display: block;
		margin-top: 18rpx;
		font-size: 24rpx;
		color: #86909c;
		line-height: 1.6;
	}
	.scroll-x {
		white-space: nowrap;
		width: 100%;
	}
	.chip {
		display: inline-block;
		padding: 12rpx 24rpx;
		margin-right: 16rpx;
		background: #e8f3ff;
		color: #2979ff;
		border-radius: 32rpx;
		font-size: 24rpx;
	}
	.scroll-y {
		height: 240rpx;
	}
	.list-row {
		padding: 18rpx 0;
		font-size: 26rpx;
		color: #4e5969;
		border-bottom: 2rpx solid #f2f3f5;
	}
	.swiper {
		height: 260rpx;
		border-radius: 12rpx;
		overflow: hidden;
	}
	.slide {
		height: 100%;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #e8f3ff;
		color: #2979ff;
		font-size: 32rpx;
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
