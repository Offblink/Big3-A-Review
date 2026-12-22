<template>
	<view class="page">
		<view class="hero">
			<image class="logo" src="/static/logo.png"></image>
			<text class="title">uni-app 组件示例</text>
			<text class="subtitle">第一个 Uniapp 程序 · 选择分类查看常用组件</text>
		</view>

		<view class="link-list">
			<!--
				这里不用 navigator 组件，改用 view + @click 调 uni.navigateTo。
				原因：当前 HBuilderX 编译出的 H5 版本里，navigator 渲染成的 <a> 链接
				指向 history 形式（/pages/xxx），但 H5 实际跑的是 hash 路由（#/pages/xxx），
				点击后事件没有正确触发跳转。直接调路由 API 在各端都稳定。
			-->
			<view
				v-for="item in links"
				:key="item.path"
				class="link-card"
				@click="goTo(item.path)"
			>
				<view class="link-index">{{ item.index }}</view>
				<view class="link-main">
					<text class="link-title">{{ item.title }}</text>
					<text class="link-desc">{{ item.desc }}</text>
				</view>
				<text class="link-arrow">›</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'

	// 统一走路由 API：navigateTo 保留当前页，返回时回到首页
	const goTo = (url) => {
		uni.navigateTo({
			url,
			fail: (err) => {
				console.error('跳转失败：', err)
				uni.showToast({ title: '跳转失败', icon: 'none' })
			}
		})
	}

	const links = ref([
		{
			index: '01',
			title: '基础容器',
			desc: 'view、text、scroll-view、swiper、rich-text',
			path: '/pages/container/container'
		},
		{
			index: '02',
			title: '表单输入',
			desc: 'input、textarea、picker、switch、radio、checkbox',
			path: '/pages/form/form'
		},
		{
			index: '03',
			title: '图片与媒体',
			desc: 'image、video、camera、canvas',
			path: '/pages/media/media'
		},
		{
			index: '04',
			title: '导航与跳转',
			desc: 'navigator、page-meta 与路由 API',
			path: '/pages/navigate/navigate'
		},
		{
			index: '05',
			title: '交互与反馈',
			desc: 'button、progress、slider 与反馈 API',
			path: '/pages/feedback/feedback'
		},
		{
			index: '06',
			title: 'uni-ui 扩展',
			desc: 'uni-nav-bar、uni-card、uni-list、uni-grid 等',
			path: '/pages/uniui/uniui'
		},
		{
			index: '07',
			title: 'Vue ↔ Spring 交互',
			desc: '单值收发、集合数据、可编辑分页表格',
			path: '/pages/spring/spring'
		}
	])
</script>

<style scoped lang="scss">
	.page {
		min-height: 100vh;
		padding: 40rpx 24rpx 60rpx;
		box-sizing: border-box;
		background: #f7f8fa;
	}
	.hero {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 48rpx;
	}
	.logo {
		width: 160rpx;
		height: 160rpx;
		margin-bottom: 24rpx;
	}
	.title {
		font-size: 40rpx;
		font-weight: 600;
		color: #1f2329;
	}
	.subtitle {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: #86909c;
	}
	.link-list {
		background: #fff;
		border-radius: 20rpx;
		overflow: hidden;
	}
	.link-card {
		display: flex;
		align-items: center;
		padding: 26rpx 24rpx;
		border-bottom: 2rpx solid #f2f3f5;
	}
	.link-card:last-child {
		border-bottom: none;
	}
	.link-index {
		width: 64rpx;
		height: 64rpx;
		line-height: 64rpx;
		text-align: center;
		border-radius: 16rpx;
		background: #e8f3ff;
		color: #2979ff;
		font-size: 24rpx;
		font-weight: 600;
	}
	.link-main {
		flex: 1;
		margin-left: 20rpx;
	}
	.link-title {
		display: block;
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2329;
	}
	.link-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #86909c;
	}
	.link-arrow {
		font-size: 40rpx;
		color: #c9cdd4;
		margin-left: 12rpx;
	}
</style>
