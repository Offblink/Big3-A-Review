<template>
	<view class="page">
		<!-- uni-nav-bar 自定义导航栏：需要 pages.json 里该页 navigationStyle 为 custom -->
		<uni-nav-bar
			fixed="true"
			status-bar="true"
			title="uni-ui 扩展组件"
			left-text="首页"
			right-text="说明"
			background-color="#ffffff"
			color="#1f2329"
			@clickLeft="goHome"
			@clickRight="showTip"
		></uni-nav-bar>

		<view class="content">
			<view class="intro">
				<text class="intro-text">
					本页组件来自 uni-ui。项目通过 pages.json 的 easycom 规则自动引入，不需要在每个页面写 import。
				</text>
			</view>

			<view class="notes">
				<text class="notes-title">注解 · easycom 与自定义导航栏</text>
				<view class="note-item" v-for="(line, i) in notes.easycom" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<uni-section title="uni-tag 标签" type="line" sub-title="不同类型 / 空心 / 圆角"></uni-section>
			<view class="tag-row">
				<uni-tag text="默认" />
				<uni-tag text="主要" type="primary" />
				<uni-tag text="成功" type="success" />
				<uni-tag text="警告" type="warning" />
				<uni-tag text="错误" type="error" />
				<uni-tag text="空心圆角" type="primary" inverted circle />
			</view>
			<view class="notes">
				<text class="notes-title">注解 · uni-tag</text>
				<view class="note-item" v-for="(line, i) in notes.tag" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<uni-section title="uni-badge 角标" type="line" sub-title="数字 / 封顶 / 小红点"></uni-section>
			<view class="badge-row">
				<uni-badge text="5" type="primary"></uni-badge>
				<uni-badge text="12" type="error"></uni-badge>
				<uni-badge text="99+" type="warning"></uni-badge>
				<uni-badge :is-dot="true" type="success"></uni-badge>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · uni-badge</text>
				<view class="note-item" v-for="(line, i) in notes.badge" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<uni-section title="uni-card 卡片" type="line" sub-title="标题 / 副标题 / 插槽"></uni-section>
			<uni-card title="示例卡片" sub-title="uni-ui" extra="右上角" note="这是 uni-card 的底部说明">
				<text class="card-text">卡片组件适合展示文章、商品或个人资料等信息块。中间这部分是默认插槽内容。</text>
			</uni-card>
			<view class="notes">
				<text class="notes-title">注解 · uni-card</text>
				<view class="note-item" v-for="(line, i) in notes.card" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<uni-section title="uni-list 列表" type="line" sub-title="跳转 / 角标 / 开关"></uni-section>
			<uni-list>
				<uni-list-item
					title="声明式跳转"
					note="link + to 等价于 navigateTo"
					right-text="详情"
					link="navigateTo"
					to="/pages/container/container"
				/>
				<uni-list-item
					title="带角标"
					note="有新消息"
					:show-badge="true"
					badge-text="3"
					badge-type="error"
				/>
				<uni-list-item
					title="带开关"
					note="演示 switchChange 事件"
					:show-switch="true"
					:switch-checked="switchOn"
					@switchChange="onSwitchChange"
				/>
			</uni-list>
			<text class="tip">开关当前状态：{{ switchOn ? '开启' : '关闭' }}</text>
			<view class="notes">
				<text class="notes-title">注解 · uni-list / uni-list-item</text>
				<view class="note-item" v-for="(line, i) in notes.list" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<uni-section title="uni-grid 九宫格" type="line" sub-title="点击格子触发 change"></uni-section>
			<uni-grid :column="3" :show-border="true" @change="onGridChange">
				<uni-grid-item v-for="(item, index) in gridList" :key="item.name" :index="index">
					<view class="grid-box">
						<uni-icons :type="item.icon" size="26" color="#2979ff"></uni-icons>
						<text class="grid-label">{{ item.name }}</text>
					</view>
				</uni-grid-item>
			</uni-grid>
			<view class="grid-result" v-if="gridResult">{{ gridResult }}</view>
			<view class="notes">
				<text class="notes-title">注解 · uni-grid / uni-grid-item / uni-icons</text>
				<view class="note-item" v-for="(line, i) in notes.grid" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>

			<view class="back-wrap">
				<view class="back" @click="goHome">返回首页</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'

	// 返回首页：navigator 组件在当前 H5 编译环境下点击无效，改用 reLaunch
	const goHome = () => uni.reLaunch({ url: '/pages/index/index' })

	const switchOn = ref(true)
	const gridResult = ref('')
	const gridList = ref([
		{ name: '首页', icon: 'home' },
		{ name: '表单', icon: 'compose' },
		{ name: '媒体', icon: 'image' },
		{ name: '导航', icon: 'navigation' },
		{ name: '反馈', icon: 'info' },
		{ name: '更多', icon: 'more' }
	])

	function onSwitchChange(e) {
		// uni-list-item 的 switchChange 抛出的是 e.detail，即 { value: true/false }
		switchOn.value = e.value
	}

	function onGridChange(e) {
		// uni-grid 的 change 事件：e.detail.index 是被点击格子的索引
		const index = e.detail.index
		gridResult.value = `点击了第 ${index + 1} 个格子：${gridList.value[index].name}`
	}

	function showTip() {
		uni.showToast({ title: '右侧按钮事件', icon: 'none' })
	}

	const notes = {
		easycom: [
			'easycom 是 uni-app 的组件自动注册机制：组件放在约定目录，页面里直接写标签，无需 import 和 components 注册。',
			'本项目 pages.json 中配置："^uni-(.*)": "@/uni-ui/lib/uni-$1/uni-$1.vue"，所以 <uni-card> 会解析到 uni-ui/lib/uni-card/uni-card.vue。',
			'组件名和目录名必须一致；本页用到的组件都已复制到 uni-ui/lib 下，不依赖 npm 安装。',
			'uniui 页面在 pages.json 里设置了 navigationStyle: custom，隐藏原生导航栏，改用 uni-nav-bar。',
			'因为导航栏是 fixed 定位，内容区 padding-top: 200rpx，避免被导航栏遮住；status-bar 为 true 时会预留状态栏高度。'
		],
		tag: [
			'uni-tag 用于状态/分类标记，text 是显示文字。',
			'type 支持 default / primary / success / warning / error，对应不同颜色。',
			'inverted 为 true 时是空心样式，circle 为 true 时是圆角。',
			'size 可取 default / small / mini；disabled 禁用点击。',
			'点击标签会触发 click 事件，可以像按钮一样使用，但它不是 button，不具备 form-type 等表单能力。'
		],
		badge: [
			'uni-badge 是数字/红点角标，text 是内容，type 控制颜色。',
			'is-dot 为 true 时显示为一个小红点，适合“有新内容”的提示。',
			'maxNum 控制封顶数字，例如超过 99 显示 99+。',
			'absolute 可取 rightTop / rightBottom / leftTop / leftBottom，让角标定位到包裹元素的四角。',
			'本页只是并排展示角标，没有设置 absolute；真实场景通常把 uni-badge 放在 view 内部使用。'
		],
		card: [
			'uni-card 提供卡片容器，常用属性：title、sub-title、extra、note。',
			'默认插槽放卡片主体内容；具名插槽 header / footer 可以自定义头部和底部。',
			'extra 是右上角操作区文字；note 是底部说明文字。',
			'卡片适合承载列表、图文、详情摘要；复杂布局建议配合 uni-section 分段。'
		],
		list: [
			'uni-list 是列表容器，uni-list-item 是列表项，必须放在 uni-list 内使用。',
			'title 是主标题，note 是描述，right-text 是右侧文字。',
			'link + to 提供声明式跳转，link 可取 navigateTo / redirectTo / reLaunch / switchTab，to 是目标页面路径。',
			'show-badge + badge-text 显示数字角标；badge-type 设置颜色。',
			'show-switch 显示开关，switch-checked 绑定状态，@switchChange 的 e.value 是新的布尔值。',
			'@click 在列表项被点击时触发；如果设置了 link，点击会同时执行跳转。'
		],
		grid: [
			'uni-grid 的 column 控制每行几列；show-border 控制是否显示边框。',
			'uni-grid-item 必须作为 uni-grid 的直接子节点，index 是它的唯一标识。',
			'@change 事件返回 e.detail.index，通过索引找到对应的数据项。',
			'uni-icons 是图标组件，type 是图标名（home、compose、image、navigation、info、more 等），size 是像素大小，color 是颜色。',
			'图标字体文件随组件一起放在 uni-icons 目录，不需要额外引入。'
		]
	}
</script>

<style scoped lang="scss">
	.page {
		min-height: 100vh;
		background: #f7f8fa;
	}
	.content {
		padding: 24rpx;
		padding-top: 200rpx;
		box-sizing: border-box;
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
	.tag-row,
	.badge-row {
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 16rpx;
		padding: 8rpx 0 20rpx;
	}
	.card-text {
		font-size: 26rpx;
		color: #4e5969;
		line-height: 1.6;
	}
	.grid-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		height: 150rpx;
	}
	.grid-label {
		margin-top: 12rpx;
		font-size: 24rpx;
		color: #4e5969;
	}
	.grid-result {
		margin-top: 20rpx;
		padding: 20rpx;
		background: #e8f3ff;
		color: #2979ff;
		border-radius: 12rpx;
		font-size: 26rpx;
	}
	.tip {
		display: block;
		margin-top: 14rpx;
		font-size: 22rpx;
		color: #86909c;
		line-height: 1.6;
	}
	.back-wrap {
		margin-top: 32rpx;
		text-align: center;
	}
	.back {
		display: inline-block;
		font-size: 26rpx;
		color: #2979ff;
		padding: 12rpx 32rpx;
		border: 2rpx solid #2979ff;
		border-radius: 32rpx;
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
