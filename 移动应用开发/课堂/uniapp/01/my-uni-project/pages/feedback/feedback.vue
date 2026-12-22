<template>
	<view class="page">
		<view class="header">
			<text class="title">交互与反馈</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<view class="intro">
			<text class="intro-text">
				本页分两部分：可视组件（button、progress、slider）和反馈类 uni API（toast、loading、modal、actionSheet 等）。
			</text>
		</view>

		<view class="section">
			<text class="section-title">1. button 按钮</text>
			<button type="primary" @click="showToast">primary 主要按钮</button>
			<button type="default" plain @click="showModal">default 镂空按钮</button>
			<button type="warn" disabled>warn 禁用按钮</button>
			<button type="primary" :loading="loading" @click="toggleLoading">
				{{ loading ? '加载中' : 'loading 状态' }}
			</button>
			<button size="mini" hover-class="btn-hover" @click="showToast">mini + hover-class</button>

			<view class="notes">
				<text class="notes-title">注解 · button</text>
				<view class="note-item" v-for="(line, i) in notes.button" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">2. progress 进度条 + slider 联动</text>
			<progress
				:percent="percent"
				:active="true"
				:duration="20"
				:show-info="true"
				:stroke-width="10"
				activeColor="#2979ff"
				backgroundColor="#e5e6eb"
			></progress>
			<slider
				:value="percent"
				:min="0"
				:max="100"
				show-value
				activeColor="#2979ff"
				@changing="onPercentChanging"
				@change="onPercentChange"
			></slider>
			<text class="tip">拖动滑块改变 progress 的 percent，当前：{{ percent }}%</text>

			<view class="notes">
				<text class="notes-title">注解 · progress</text>
				<view class="note-item" v-for="(line, i) in notes.progress" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · slider（本页用法）</text>
				<view class="note-item" v-for="(line, i) in notes.slider" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">3. 反馈类 API</text>
			<view class="btn-row">
				<button size="mini" type="primary" @click="showLoadingApi">showLoading</button>
				<button size="mini" @click="showActionSheet">showActionSheet</button>
				<button size="mini" @click="vibrate">vibrateShort</button>
				<button size="mini" @click="copyText">复制文本</button>
				<button size="mini" @click="readClipboard">读取剪贴板</button>
				<button size="mini" @click="showNavLoading">导航栏 loading</button>
			</view>
			<text class="tip">最近一次回调：{{ apiLog }}</text>

			<view class="notes">
				<text class="notes-title">注解 · showToast / showLoading</text>
				<view class="note-item" v-for="(line, i) in notes.toastLoading" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · showModal / showActionSheet</text>
				<view class="note-item" v-for="(line, i) in notes.modalSheet" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · 设备与剪贴板 API</text>
				<view class="note-item" v-for="(line, i) in notes.device" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<view class="notes tip-notes">
				<text class="notes-title">重要区分：组件 vs API</text>
				<view class="note-item" v-for="(line, i) in notes.concept" :key="i">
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

	const percent = ref(60)
	const loading = ref(false)
	const apiLog = ref('尚未调用 API')

	function onPercentChanging(e) {
		// changing 在拖动过程中持续触发，适合实时联动
		percent.value = e.detail.value
	}

	function onPercentChange(e) {
		// change 在松手时触发，适合最终提交
		percent.value = e.detail.value
		apiLog.value = `slider 最终值：${e.detail.value}`
	}

	function showToast() {
		// icon 常用 success / loading / none；duration 单位毫秒
		uni.showToast({
			title: '操作成功',
			icon: 'success',
			duration: 1500,
			mask: true
		})
		apiLog.value = 'showToast 已调用'
	}

	function showModal() {
		uni.showModal({
			title: '提示',
			content: '确认要执行这个操作吗？',
			showCancel: true,
			confirmText: '确认',
			cancelText: '取消',
			editable: true,
			success(res) {
				apiLog.value = res.confirm
					? `已确认，输入内容：${res.content || '（空）'}`
					: '已取消'
			}
		})
	}

	function toggleLoading() {
		loading.value = !loading.value
		apiLog.value = loading.value ? 'button 进入 loading 状态' : 'button 退出 loading 状态'
	}

	function showLoadingApi() {
		uni.showLoading({ title: '加载中...', mask: true })
		apiLog.value = 'showLoading 已调用，1.5 秒后关闭'
		// showLoading 必须手动 hideLoading，否则遮罩一直存在
		setTimeout(() => {
			uni.hideLoading()
			apiLog.value = 'hideLoading 已调用'
		}, 1500)
	}

	function showActionSheet() {
		uni.showActionSheet({
			itemList: ['相册', '拍照', '取消选择'],
			success(res) {
				// tapIndex 从 0 开始
				apiLog.value = `选择了第 ${res.tapIndex + 1} 项`
			},
			fail() {
				apiLog.value = '用户关闭了 ActionSheet'
			}
		})
	}

	function vibrate() {
		uni.vibrateShort({
			success() {
				apiLog.value = '震动成功'
			},
			fail() {
				apiLog.value = '当前设备不支持震动'
			}
		})
	}

	function copyText() {
		uni.setClipboardData({
			data: 'uni-app 反馈组件示例',
			success() {
				apiLog.value = '已复制：uni-app 反馈组件示例'
			},
			fail() {
				apiLog.value = '复制失败'
			}
		})
	}

	function readClipboard() {
		uni.getClipboardData({
			success(res) {
				apiLog.value = `剪贴板内容：${res.data}`
			}
		})
	}

	function showNavLoading() {
		uni.showNavigationBarLoading()
		apiLog.value = '导航栏 loading 已显示，1.5 秒后关闭'
		setTimeout(() => {
			uni.hideNavigationBarLoading()
			apiLog.value = '导航栏 loading 已隐藏'
		}, 1500)
	}

	const notes = {
		button: [
			'button 的 type 支持 primary / default / warn；size 支持 default / mini；plain 是镂空样式。',
			'loading 为 true 时按钮内出现转圈图标；disabled 为 true 时禁止点击。',
			'hover-class 设置按下时的样式类；hover-stay-time 控制按下态保持时间。',
			'open-type 提供小程序开放能力：share、getUserProfile、getPhoneNumber、launchApp 等，需要配合对应事件。',
			'form-type 为 submit / reset 时，需要把 button 放在 form 组件内部才能触发表单提交/重置。',
			'小程序端 button 有默认圆角和边距，部分样式需要显式覆盖。'
		],
		progress: [
			'progress 的 percent 取 0–100；show-info 在右侧显示百分比文字。',
			'active 为 true 时进度条有从左往右的动画，duration 控制动画时长（毫秒）。',
			'stroke-width 设置线条粗细，activeColor 是已完成部分颜色，backgroundColor 是未完成部分颜色。',
			'progress 本身不产生数据，百分比来自外部状态；本页由 slider 驱动。'
		],
		slider: [
			'这里复用了 slider：:value="percent" 让滑块显示当前进度。',
			'@changing 在拖动过程中持续触发，@change 在松手时触发一次。',
			'如果只监听 @change，拖动过程中 progress 不会实时变化；本页同时监听两个事件。'
		],
		toastLoading: [
			'uni.showToast({ title, icon, duration, mask })：icon 常用 success / loading / none，duration 单位毫秒。',
			'mask 为 true 时显示透明遮罩，防止用户在提示期间继续点击。',
			'uni.showLoading({ title, mask }) 必须和 uni.hideLoading() 成对使用，否则遮罩不会消失。',
			'同一时间通常只显示一个 toast/loading，重复调用会互相覆盖。'
		],
		modalSheet: [
			'uni.showModal 的 success 回调里，res.confirm 表示点了确定，res.cancel 表示取消。',
			'editable 为 true 时弹窗里会出现输入框，用户输入的内容在 res.content 中。',
			'confirmText / cancelText 可以自定义按钮文字；showCancel 为 false 时只显示确定按钮。',
			'uni.showActionSheet 的 itemList 最多 6 项；res.tapIndex 从 0 开始。',
			'用户点击遮罩关闭 ActionSheet 时走 fail 回调，不是 success。'
		],
		device: [
			'uni.vibrateShort 让设备短震动，App 和小程序支持较好，H5 通常不支持，所以要写 fail 回调。',
			'uni.setClipboardData({ data }) 写入剪贴板，uni.getClipboardData 读取；都要在 success 回调里取结果。',
			'uni.showNavigationBarLoading / hideNavigationBarLoading 在原生导航栏上显示/隐藏转圈。',
			'所有反馈 API 都是异步回调风格，不能用同步返回值接收结果。'
		],
		concept: [
			'组件写在 template 里，负责界面展示和交互，例如 button、progress、slider。',
			'API 写在 script 里，负责调用系统能力，例如 showToast、showModal、navigateTo。',
			'很多反馈能力（toast、modal、actionSheet）没有对应组件，只有 uni API。',
			'判断依据：能在页面上“摆出来”的通常是组件；弹出系统层提示或调用设备能力的通常是 API。'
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
	button {
		margin-bottom: 16rpx;
	}
	button:last-child {
		margin-bottom: 0;
	}
	.btn-hover {
		opacity: 0.7;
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
	.tip-notes {
		border-left-color: #f7ba1e;
		background: #fffdf5;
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
