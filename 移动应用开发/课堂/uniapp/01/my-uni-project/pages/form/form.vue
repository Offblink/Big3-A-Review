<template>
	<view class="page">
		<view class="header">
			<text class="title">表单组件</text>
			<view class="back" @click="goHome">返回首页</view>
		</view>

		<view class="intro">
			<text class="intro-text">
				本页覆盖 uni-app 常用表单组件。所有控件都绑定到同一个 form 对象，点击“提交表单”可以看到最终收集到的数据。
			</text>
		</view>

		<view class="section">
			<text class="section-title">1. input / textarea</text>
			<!-- v-model 双向绑定；type="text" 是默认值 -->
			<input
				class="input"
				v-model="form.username"
				type="text"
				placeholder="请输入用户名"
				:maxlength="20"
				confirm-type="done"
				@confirm="onConfirm"
			/>
			<!-- password 隐藏输入；type="number" 在小程序端会调出数字键盘 -->
			<input
				class="input"
				v-model="form.password"
				password
				placeholder="请输入密码"
			/>
			<input
				class="input"
				v-model="form.phone"
				type="number"
				placeholder="请输入手机号（数字键盘）"
			/>
			<textarea
				class="textarea"
				v-model="form.intro"
				placeholder="请输入个人简介"
				:auto-height="true"
				:maxlength="200"
			></textarea>

			<view class="notes">
				<text class="notes-title">注解 · input</text>
				<view class="note-item" v-for="(line, i) in notes.input" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · textarea</text>
				<view class="note-item" v-for="(line, i) in notes.textarea" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">2. picker 选择器</text>
			<!-- mode 默认是 selector，range 是候选数组，value 是索引 -->
			<picker :range="cities" :value="form.cityIndex" @change="onCityChange">
				<view class="picker-row">
					<text>所在城市</text>
					<text class="picker-value">{{ form.city }}</text>
				</view>
			</picker>
			<!-- date 模式：start / end 限制可选范围 -->
			<picker mode="date" :value="form.date" start="1900-01-01" :end="today" @change="onDateChange">
				<view class="picker-row">
					<text>出生日期</text>
					<text class="picker-value">{{ form.date }}</text>
				</view>
			</picker>
			<picker mode="time" :value="form.time" @change="onTimeChange">
				<view class="picker-row">
					<text>提醒时间</text>
					<text class="picker-value">{{ form.time }}</text>
				</view>
			</picker>
			<!-- region 模式返回数组：[省, 市, 区] -->
			<picker mode="region" @change="onRegionChange">
				<view class="picker-row">
					<text>所在地区</text>
					<text class="picker-value">{{ regionText }}</text>
				</view>
			</picker>

			<view class="notes">
				<text class="notes-title">注解 · picker</text>
				<view class="note-item" v-for="(line, i) in notes.picker" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">3. switch / radio-group / checkbox-group</text>
			<view class="switch-row">
				<text>接收消息通知</text>
				<switch :checked="form.notify" color="#2979ff" @change="onNotifyChange" />
			</view>
			<!-- radio 必须包在 radio-group 里，change 事件返回选中的 value -->
			<radio-group @change="onGenderChange">
				<label class="choice" v-for="item in genders" :key="item">
					<radio :value="item" :checked="form.gender === item" color="#2979ff" />
					<text>{{ item }}</text>
				</label>
			</radio-group>
			<!-- checkbox-group 的 detail.value 是全部选中项的 value 数组 -->
			<checkbox-group @change="onHobbyChange" class="choice-group">
				<label class="choice" v-for="item in hobbies" :key="item">
					<checkbox :value="item" :checked="form.hobbyList.includes(item)" color="#2979ff" />
					<text>{{ item }}</text>
				</label>
			</checkbox-group>

			<view class="notes">
				<text class="notes-title">注解 · switch</text>
				<view class="note-item" v-for="(line, i) in notes.switch" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
			<view class="notes">
				<text class="notes-title">注解 · radio-group / checkbox-group</text>
				<view class="note-item" v-for="(line, i) in notes.radioCheckbox" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="section">
			<text class="section-title">4. slider</text>
			<slider
				:value="form.volume"
				:min="0"
				:max="100"
				:step="1"
				show-value
				activeColor="#2979ff"
				backgroundColor="#e5e6eb"
				@change="onVolumeChange"
			></slider>

			<view class="notes">
				<text class="notes-title">注解 · slider</text>
				<view class="note-item" v-for="(line, i) in notes.slider" :key="i">
					<text class="note-index">{{ i + 1 }}</text>
					<text class="note-line">{{ line }}</text>
				</view>
			</view>
		</view>

		<view class="buttons">
			<button type="primary" @click="submit">提交表单</button>
			<button @click="reset">重置</button>
		</view>

		<view class="section result" v-if="resultText">
			<text class="section-title">提交结果（JSON.stringify）</text>
			<text class="result-text" selectable>{{ resultText }}</text>
		</view>

		<view class="section">
			<view class="notes">
				<text class="notes-title">注解 · button</text>
				<view class="note-item" v-for="(line, i) in notes.button" :key="i">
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

	// picker 的 selector 模式数据源
	const cities = ref(['北京', '上海', '广州', '深圳'])
	const genders = ref(['男', '女'])
	const hobbies = ref(['阅读', '运动', '音乐', '旅行'])
	const today = '2026-12-03'

	// 用工厂函数创建表单初值；reset 时重新调用，避免对象引用共享
	const createForm = () => ({
		username: '',
		password: '',
		phone: '',
		intro: '',
		cityIndex: 0,
		city: '北京',
		date: '2000-01-01',
		time: '09:00',
		region: [],
		notify: true,
		gender: '男',
		hobbyList: [],
		volume: 50
	})

	const form = ref(createForm())
	const resultText = ref('')
	const regionText = ref('请选择地区')

	function onConfirm() {
		uni.showToast({ title: '按下了完成键', icon: 'none' })
	}

	function onCityChange(e) {
		// selector 返回的是索引字符串，需要转成 Number
		const index = Number(e.detail.value)
		form.value.cityIndex = index
		form.value.city = cities.value[index]
	}

	function onDateChange(e) {
		form.value.date = e.detail.value
	}

	function onTimeChange(e) {
		form.value.time = e.detail.value
	}

	function onRegionChange(e) {
		// region 模式返回 [省, 市, 区]
		form.value.region = e.detail.value
		regionText.value = e.detail.value.join(' / ')
	}

	function onNotifyChange(e) {
		form.value.notify = e.detail.value
	}

	function onGenderChange(e) {
		form.value.gender = e.detail.value
	}

	function onHobbyChange(e) {
		form.value.hobbyList = e.detail.value
	}

	function onVolumeChange(e) {
		form.value.volume = e.detail.value
	}

	function submit() {
		// 把响应式对象序列化展示；真实业务这里应调用接口
		resultText.value = JSON.stringify(form.value, null, 2)
		uni.showToast({ title: '表单已提交', icon: 'success' })
	}

	function reset() {
		form.value = createForm()
		regionText.value = '请选择地区'
		resultText.value = ''
		uni.showToast({ title: '已重置', icon: 'none' })
	}

	const notes = {
		input: [
			'input 是单行输入框，type 支持 text / number / digit / idcard / tel 等，小程序端会切换对应键盘。',
			'v-model 绑定输入值；也可以手写 :value + @input，事件对象为 e.detail.value。',
			'password 为 true 时输入内容以圆点显示；maxlength 限制最大字符数。',
			'confirm-type 设置右下角按钮文字（done / search / send / next 等），@confirm 在点击该按钮时触发。',
			'注意：小程序端 input 是原生组件，层级较高，不能随意被其他元素覆盖。'
		],
		textarea: [
			'textarea 是多行输入框，v-model 同样可用。',
			'auto-height 为 true 时高度随内容增长，适合评论、简介等场景。',
			'小程序端 textarea 也是原生组件，避免和 fixed 定位元素重叠。',
			'开启 auto-height 后不要再写死 height，否则会出现滚动条或截断。'
		],
		picker: [
			'picker 是底部弹出式选择器，mode 决定类型：selector（默认）、multiSelector、time、date、region。',
			'selector 需要 :range 数组和 :value 索引；change 事件返回的是索引字符串，要 Number(e.detail.value) 后再取数组项。',
			'date / time 模式的 e.detail.value 直接是 "YYYY-MM-DD" / "HH:mm" 字符串，可用 start / end 限制范围。',
			'region 模式返回数组 [省, 市, 区]，不需要自己维护省市数据。',
			'picker 自身只负责弹出和回传值，显示什么内容由它包裹的子 view 决定。'
		],
		switch: [
			'switch 是开关，checked 控制状态，color 自定义开启时的颜色。',
			'@change 的 e.detail.value 是布尔值，直接赋值给表单字段即可。',
			'switch 没有 v-model 写法（部分版本支持），推荐统一用 :checked + @change，跨端最稳。'
		],
		radioCheckbox: [
			'radio 必须包在 radio-group 内，多个 radio 通过 value 区分；group 的 @change 返回单个 value。',
			'checkbox 必须包在 checkbox-group 内，group 的 @change 返回所有选中 value 组成的数组。',
			'单个 radio/checkbox 的 checked 只是显示状态，真正的数据源应放在表单对象里，由 group 事件统一更新。',
			'点击 label 会触发内部控件，扩大点击区域，移动端体验更好。'
		],
		slider: [
			'slider 是滑块，value/min/max/step 控制当前值、范围和步长。',
			'show-value 在右侧显示当前数值；activeColor / backgroundColor 分别设置已选和未选轨道颜色。',
			'@change 在松手时触发，e.detail.value 是数字；拖动过程中的事件是 @changing。',
			'如果需要实时反馈，监听 @changing；如果只在结束时提交，监听 @change。'
		],
		button: [
			'button 的 type 支持 primary / default / warn；size 支持 mini；plain 为镂空样式。',
			'loading 为 true 时显示加载图标，disabled 禁用点击。',
			'开放能力用 open-type 设置，如 getUserProfile、share、getPhoneNumber 等，配合对应事件使用。',
			'小程序端 button 有默认样式（圆角、边距），可用 CSS 覆盖，但部分原生行为不受 CSS 控制。'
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
	.input {
		height: 80rpx;
		padding: 0 20rpx;
		margin-bottom: 16rpx;
		background: #f7f8fa;
		border-radius: 12rpx;
		font-size: 26rpx;
	}
	.textarea {
		width: 100%;
		min-height: 140rpx;
		padding: 16rpx 20rpx;
		box-sizing: border-box;
		background: #f7f8fa;
		border-radius: 12rpx;
		font-size: 26rpx;
	}
	.picker-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 0;
		border-bottom: 2rpx solid #f2f3f5;
		font-size: 26rpx;
		color: #4e5969;
	}
	.picker-value {
		color: #2979ff;
	}
	.switch-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		font-size: 26rpx;
		color: #4e5969;
		margin-bottom: 16rpx;
	}
	.choice-group {
		display: flex;
		flex-wrap: wrap;
	}
	.choice {
		display: flex;
		align-items: center;
		margin-right: 32rpx;
		margin-top: 12rpx;
		font-size: 26rpx;
		color: #4e5969;
	}
	.buttons {
		display: flex;
		gap: 20rpx;
		margin-bottom: 24rpx;
	}
	.result-text {
		display: block;
		font-size: 24rpx;
		color: #4e5969;
		line-height: 1.6;
		white-space: pre-wrap;
		word-break: break-all;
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
