/**
 * useLazyList —— 通用分页懒加载模块（Vue3 组合式函数）
 *
 * 与具体页面、接口无关：调用方只需提供 fetchPage(page, pageSize)，
 * 由本模块负责「追加、页码、结束判断、并发守卫、错误、行更新」。
 *
 * 用法：
 *   const lazy = useLazyList({
 *     pageSize: 5,
 *     fetchPage: (page, pageSize) => request({ url: '/users/page', data: { page, pageSize } })
 *   })
 *   const pageData = reactive(lazy)   // 模板里可直接 pageData.list / pageData.loading
 *   await lazy.loadFirst()            // 首屏
 *   lazy.loadMore()                   // 触底
 *
 * fetchPage 必须返回（或 resolve 成）：
 *   { list: Array, total: number, page: number, pageSize: number, totalPages: number }
 * 这与本项目后台 ApiResult.data（PageResult）的形状一致。
 *
 * 设计要点：
 * 1. append 模式只在 hasMore 为 true 时允许，避免触底事件重复触发导致重复请求；
 * 2. 页码以服务端返回的 page 为准，不用本地自增，请求失败也不会跳页；
 * 3. 请求带序号，后发请求覆盖先发请求，旧响应不会写回（防止快速刷新时数据错乱）；
 * 4. patchItem 用于编辑保存后就地更新一行，不整页重拉，追加模式下列表不会塌回第一页。
 */
import { ref, computed } from 'vue'

export function useLazyList(options = {}) {
	const {
		fetchPage,
		pageSize = 5,
		initialPage = 1
	} = options

	if (typeof fetchPage !== 'function') {
		throw new Error('useLazyList: 必须传入 fetchPage(page, pageSize)')
	}

	// 列表与分页状态
	const list = ref([])
	const page = ref(initialPage)
	const size = ref(pageSize)
	const total = ref(0)
	const totalPages = ref(0)

	// 请求状态
	const loading = ref(false)
	const loaded = ref(false)
	const error = ref('')

	// 是否还有下一页：首屏加载前 totalPages=0，自然为 false，触底不会误请求
	const hasMore = computed(() => page.value < totalPages.value)

	// 请求序号：只让最新一次请求写回状态
	let seq = 0

	async function load(targetPage, append) {
		// 追加模式必须同时满足：没有请求在跑、确实还有下一页
		if (append && (loading.value || !hasMore.value)) return

		const mySeq = ++seq
		loading.value = true
		error.value = ''

		try {
			const data = await fetchPage(targetPage, size.value)
			if (mySeq !== seq) return // 已被更新的请求取代，丢弃本次结果

			const rows = Array.isArray(data.list) ? data.list : []
			list.value = append ? list.value.concat(rows) : rows
			page.value = data.page
			size.value = data.pageSize
			total.value = data.total
			totalPages.value = data.totalPages
			loaded.value = true
		} catch (e) {
			if (mySeq !== seq) return
			error.value = (e && e.message) || '加载失败'
		} finally {
			// 只有最新一次请求负责复位 loading
			if (mySeq === seq) loading.value = false
		}
	}

	/** 加载第一页（替换列表） */
	function loadFirst() {
		return load(initialPage, false)
	}

	/** 跳到指定页（替换列表）；越界时不做任何事 */
	function loadPage(targetPage) {
		const p = Number(targetPage) || initialPage
		if (p < 1 || (totalPages.value && p > totalPages.value)) return Promise.resolve()
		return load(p, false)
	}

	/** 触底加载下一页（追加）；无更多或正在加载时直接返回 */
	function loadMore() {
		if (loading.value || !hasMore.value) return Promise.resolve()
		return load(page.value + 1, true)
	}

	/** 清空并重新加载第一页（可当作“刷新”用） */
	function reset() {
		seq++ // 作废在途请求
		list.value = []
		page.value = initialPage
		total.value = 0
		totalPages.value = 0
		loading.value = false
		loaded.value = false
		error.value = ''
		return loadFirst()
	}

	/** 就地更新一行（编辑保存后用），找不到返回 false */
	function patchItem(id, patch) {
		const i = list.value.findIndex(item => item.id === id)
		if (i === -1) return false
		list.value[i] = Object.assign({}, list.value[i], patch)
		return true
	}

	return {
		list,
		page,
		pageSize: size,
		total,
		totalPages,
		loading,
		loaded,
		error,
		hasMore,
		loadFirst,
		loadPage,
		loadMore,
		reset,
		patchItem
	}
}

export default useLazyList
