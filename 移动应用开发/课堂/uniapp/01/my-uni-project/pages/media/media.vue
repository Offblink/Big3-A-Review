<template>
	<view class="page">
		<view class="header">
			<text class="title">图片与媒体组件</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<view class="intro">
			<text class="intro-text">
				本页演示 image、video、camera、canvas。媒体组件在小程序端大多是原生组件，存在层级和域名白名单限制，注解里会逐条说明。
			</text>
		</view>

		<view class="section">
			<text class="section-title">1. image 的三种常用 mode</text>
			<view class="image-row">
				<view class="image-item">
					<image class="pic" src="/static/logo.png" mode="aspectFit" lazy-load></image>
					<text class="image-label">aspectFit</text>
					<text class="image-desc">完整显示，可能留白</text>
				</view>
				<view class="image-item">
					<image class="pic" src="/static/logo.png" mode="aspectFill" lazy-load></image>
					<text class="image-label">aspectFill</text>
					<text class="image-desc">铺满裁切，不变形</text>
				</view>
				<view class="image-item">
					<image class="pic" src="/static/logo.png" mode="widthFix" lazy-load></image>
					<text class="image-label">widthFix</text>
					<text class="image-desc">宽度固定，高度自适应</text>
				</view>
			</view>

			<view class="notes">
				<text class="notes-title">注解 · image</text>
				<view class="note-item" v-for="(line, i) in notes.image" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">2. video 视频</text>
			<video
				class="video"
				:src="videoUrl"
				poster="/static/logo.png"
				:controls="true"
				:autoplay="false"
				:loop="false"
				:show-fullscreen-btn="true"
				:show-play-btn="true"
				@play="onVideoPlay"
				@pause="onVideoPause"
				@ended="onVideoEnded"
				@timeupdate="onTimeUpdate"
			></video>
			<text class="tip">示例视频来自网络，离线时可能无法显示。当前播放：{{ videoTime }} 秒</text>

			<view class="notes">
				<text class="notes-title">注解 · video</text>
				<view class="note-item" v-for="(line, i) in notes.video" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">3. camera 相机（真机 / 小程序可用）</text>
			<view class="btn-row">
				<button size="mini" type="primary" @click="toggleCamera">
					{{ showCamera ? '关闭相机' : '打开相机' }}
				</button>
				<button size="mini" v-if="showCamera" @click="switchCamera">切换前/后摄像头</button>
				<button size="mini" type="primary" v-if="showCamera" @click="takePhoto">拍照</button>
			</view>
			<camera
				v-if="showCamera"
				class="camera"
				:device-position="devicePosition"
				flash="auto"
				@error="onCameraError"
			></camera>
			<image v-if="photoPath" class="photo" :src="photoPath" mode="aspectFit"></image>
			<text v-if="cameraError" class="tip error">当前环境不支持相机，请在真机或小程序中查看。</text>

			<view class="notes">
				<text class="notes-title">注解 · camera</text>
				<view class="note-item" v-for="(line, i) in notes.camera" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">4. canvas 画布</text>
			<canvas class="canvas" canvas-id="demoCanvas" id="demoCanvas"></canvas>
			<button size="mini" type="primary" @click="drawCanvas">重新绘制</button>
			<text class="tip">绘制顺序：背景 → 矩形 → 文字 → draw()。</text>

			<view class="notes">
				<text class="notes-title">注解 · canvas</text>
				<view class="note-item" v-for="(line, i) in notes.canvas" :key="i">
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

	const videoUrl = ref('https://www.w3schools.com/html/mov_bbb.mp4')
	const videoTime = ref(0)

	const showCamera = ref(false)
	const devicePosition = ref('back')
	const photoPath = ref('')
	const cameraError = ref(false)

	function onVideoPlay() {
		uni.showToast({ title: '开始播放', icon: 'none' })
	}

	function onVideoPause() {
		// 暂停时不弹 toast，避免干扰；真实业务可在这里记录进度
	}

	function onVideoEnded() {
		uni.showToast({ title: '播放结束', icon: 'none' })
	}

	function onTimeUpdate(e) {
		// e.detail.currentTime 单位：秒
		videoTime.value = Math.floor(e.detail.currentTime || 0)
	}

	function toggleCamera() {
		showCamera.value = !showCamera.value
		cameraError.value = false
		photoPath.value = ''
	}

	function switchCamera() {
		devicePosition.value = devicePosition.value === 'back' ? 'front' : 'back'
	}

	function onCameraError() {
		cameraError.value = true
	}

	function takePhoto() {
		// camera 组件对应的上下文，quality 可选 low / normal / high
		try {
			const context = uni.createCameraContext()
			context.takePhoto({
				quality: 'high',
				success(res) {
					photoPath.value = res.tempImagePath
				},
				fail() {
					uni.showToast({ title: '拍照失败，请检查相机权限', icon: 'none' })
				}
			})
		} catch (e) {
			uni.showToast({ title: '当前环境不支持相机 API', icon: 'none' })
		}
	}

	function drawCanvas() {
		// 旧版 canvas 通过 canvas-id 获取上下文；必须在节点渲染完成后调用
		const ctx = uni.createCanvasContext('demoCanvas')
		ctx.setFillStyle('#e8f3ff')
		ctx.fillRect(0, 0, 300, 160)
		ctx.setFillStyle('#2979ff')
		ctx.fillRect(20, 20, 120, 60)
		ctx.setFontSize(16)
		ctx.setFillStyle('#1f2329')
		ctx.fillText('canvas 绘制示例', 20, 120)
		// draw() 才会真正把绘制指令提交到画布
		ctx.draw()
	}

	onMounted(() => {
		// 延迟一点，确保 canvas 节点已经完成布局
		setTimeout(drawCanvas, 120)
	})

	const notes = {
		image: [
			'image 的 src 支持本地路径（/static/xxx.png）和 https 网络地址；小程序端网络图片需要配置 downloadFile 合法域名。',
			'mode 决定缩放方式：scaleToFill（默认，拉伸铺满）、aspectFit（完整显示，留白）、aspectFill（铺满裁切）、widthFix（宽定高自适应）。',
			'image 默认有尺寸（约 320px × 240px），实际项目务必显式设置宽高，否则布局容易失控。',
			'lazy-load 开启懒加载，长列表图片推荐打开。',
			'小程序端 image 是原生组件，层级高于普通 view，不能用 z-index 随意覆盖。'
		],
		video: [
			'video 的 src 同样受小程序域名白名单限制；H5 端浏览器通常禁止有声自动播放，需要用户先交互。',
			'poster 是播放前显示的封面图；controls 控制是否显示原生控件条。',
			'show-fullscreen-btn、show-play-btn、show-danmu 等属性可以开关原生 UI。',
			'常用事件：@play、@pause、@ended、@timeupdate；timeupdate 的 e.detail.currentTime 单位是秒。',
			'小程序端 video 是原生组件，弹幕/自定义浮层要用 cover-view 才能盖住它。'
		],
		camera: [
			'camera 只在 App 和小程序端可用，H5 会触发 @error，本页做了错误提示。',
			'device-position 取 front / back，flash 取 off / auto / torch。',
			'首次使用需要用户授权 scope.camera；拒绝授权后需要在小程序设置页重新打开。',
			'拍照不是 camera 标签的方法，而是用 uni.createCameraContext().takePhoto()，返回临时图片路径 tempImagePath。',
			'camera 是原生组件，页面卸载或用 v-if 关闭时会被销毁；本页用 v-if 控制显示。'
		],
		canvas: [
			'uni-app 有两套 canvas：旧版用 canvas-id + uni.createCanvasContext()，新版 2d 用 uni.createSelectorQuery().select().fields({node:true,size:true})。',
			'这里用旧版，兼容端更多；canvas-id 在同一页面内必须唯一。',
			'获取上下文必须在节点渲染完成之后，示例用 onMounted + setTimeout 延迟 120ms。',
			'绘制流程：setFillStyle / fillRect / setFontSize / fillText 等指令，最后必须调用 draw() 才会显示。',
			'Canvas 坐标系使用 px，不是 rpx；要适配不同屏幕需自行按屏幕宽度换算。',
			'小程序端 canvas 也是原生组件，层级高，浮层需使用 cover-view。'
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
	.image-row {
		display: flex;
		gap: 16rpx;
	}
	.image-item {
		flex: 1;
	}
	.pic {
		width: 100%;
		height: 180rpx;
		background: #f2f3f5;
		border-radius: 12rpx;
	}
	.image-label {
		display: block;
		text-align: center;
		margin-top: 10rpx;
		font-size: 22rpx;
		color: #2979ff;
	}
	.image-desc {
		display: block;
		text-align: center;
		margin-top: 4rpx;
		font-size: 20rpx;
		color: #86909c;
	}
	.video {
		width: 100%;
		height: 360rpx;
		border-radius: 12rpx;
		background: #000;
	}
	.btn-row {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}
	.camera {
		width: 100%;
		height: 360rpx;
		margin-top: 20rpx;
		border-radius: 12rpx;
	}
	.photo {
		width: 100%;
		height: 300rpx;
		margin-top: 20rpx;
		background: #f2f3f5;
		border-radius: 12rpx;
	}
	.canvas {
		width: 100%;
		height: 320rpx;
		background: #f7f8fa;
		border-radius: 12rpx;
		margin-bottom: 16rpx;
	}
	.tip {
		display: block;
		margin-top: 14rpx;
		font-size: 22rpx;
		color: #86909c;
		line-height: 1.6;
	}
	.error {
		color: #f53f3f;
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
