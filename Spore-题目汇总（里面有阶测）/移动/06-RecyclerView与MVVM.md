# RecyclerView 与 MVVM（11 题）

> 篇目 5/6 · 上一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · 下一篇：[uni-app（课程补充）](08-uni-app.md) · [返回索引](README.md)
> 范围：RecyclerView 三要素、Adapter/ViewHolder、ListView 对比与 convertView 复用、MVVM/ViewModel/LiveData（本批题目集中在 RecyclerView / ListView / Adapter）。
> 题号沿用原汇总的全局编号（1–108），标题与原导出文本一致；题目截图在 `../images/`。

---

## 66. 第14题 BaseAdapter 必须实现的方法

![题目](../images/20261218-093416815.jpg)

**题目**：（单选）自定义 BaseAdapter 必须实现的方法不包括（ ）。A. getCount()　B. onClick()　C. getView()　D. getItemId()

**解答**：B（onClick()）

**解析**：BaseAdapter 的四个抽象方法为 getCount()、getItem()、getItemId()、getView()，onClick() 是点击事件回调，不属于 Adapter 必须实现的方法。

- A ❌ “getCount()”：必须实现，返回条目数量
- B ✅ “onClick()”：点击事件回调，不是 Adapter 抽象方法
- C ❌ “getView()”：必须实现，返回条目视图
- D ❌ “getItemId()”：必须实现，返回条目 id

## 70. 第18题 RecyclerView 支持布局方向

![题目](../images/20261218-093454077.jpg)

**题目**：（判断）RecyclerView 只能实现垂直列表布局。

**解答**：错（×）

**解析**：RecyclerView 通过 LayoutManager 可支持垂直/水平线性列表、网格、瀑布流等布局，不限于垂直列表。

## 82. 第31题 RecyclerView 垂直列表 LayoutManager

![题目](../images/20261218-093713693.jpg)

**题目**：（单选）RecyclerView 实现垂直列表，应设置的 LayoutManager 是（ ）。A. TableLayoutManager　B. GridLayoutManager 需要　C. StaggeredGridLayoutManager 必须　D. LinearLayoutManager

**解答**：D（LinearLayoutManager）

**解析**：LinearLayoutManager 支持垂直或水平线性排列，设置 orientation 为垂直即可实现垂直列表。

- A ❌ “TableLayoutManager”：不是 RecyclerView 的布局管理器
- B ❌ “GridLayoutManager 需要”：用于网格布局，不是垂直单列列表的必需项
- C ❌ “StaggeredGridLayoutManager 必须”：用于瀑布流布局
- D ✅ “LinearLayoutManager”：线性布局管理器，可垂直/水平

## 93. 第43题 ListView 数据绑定机制

![题目](../images/20261218-093931991.jpg)

**题目**：（判断）ListView 通过 Adapter 将数据源与界面条目绑定。

**解答**：对（√）

**解析**：ListView 本身不直接持有数据，需要通过 Adapter（如 BaseAdapter/ArrayAdapter）把数据源适配成条目视图并绑定显示。

## 95. 第45题 RecyclerView 三个核心类

![题目](../images/20261218-094010641.jpg)

**题目**：（单选）RecyclerView 显示数据需要组合的三个核心类是（ ）。A. Activity、Fragment、Intent　B. Handler、Adapter、DAO　C. Adapter、ViewHolder、LayoutManager　D. Service、Adapter、View

**解答**：C（Adapter、ViewHolder、LayoutManager）

**解析**：RecyclerView 通过 Adapter 绑定数据、ViewHolder 缓存条目视图、LayoutManager 负责测量与布局子项。

- A ❌ “Activity、Fragment、Intent”：与 RecyclerView 显示数据无直接关系
- B ❌ “Handler、Adapter、DAO”：缺少 ViewHolder/LayoutManager，DAO 与列表展示无关
- C ✅ “Adapter、ViewHolder、LayoutManager”：RecyclerView 三要素
- D ❌ “Service、Adapter、View”：Service 不参与列表展示

## 96. 第47题 RecyclerView LayoutManager 的作用

![题目](../images/20261218-094024052.jpg)

**题目**：（判断）RecyclerView 的 LayoutManager 决定条目的排列方式。

**解答**：对（√）

**解析**：LayoutManager 负责 RecyclerView 子项的测量、布局与回收，并决定条目是线性、网格还是瀑布流排列。

## 98. 第49题 ListView 复用 convertView

![题目](../images/20261218-094044114.jpg)

**题目**：（判断）getView 中复用 convertView 可以显著提升 ListView 滚动性能。

**解答**：对（√）

**解析**：convertView 缓存已滑出屏幕的条目视图，复用它可避免重复 inflate 布局与 findViewById，从而提升滚动性能。

## 100. 第52题 RecyclerView 的优势

![题目](../images/20261218-094108292.jpg)

**题目**：（单选）相比 ListView，RecyclerView 的优势不包括（ ）。A. 自带线性/网格/瀑布流布局　B. 更好的条目回收复用机制　C. 强制 ViewHolder 模式与布局管理器解耦　D. 内置网络加载能力

**解答**：D（内置网络加载能力）

**解析**：RecyclerView 通过 LayoutManager 支持多种布局、回收复用更完善、强制使用 ViewHolder，但并不内置网络加载功能，需配合第三方库（如 Glide）加载网络图片。

- A ❌ “自带线性/网格/瀑布流布局”：确为 RecyclerView 优势
- B ❌ “更好的条目回收复用机制”：确为 RecyclerView 优势
- C ❌ “强制 ViewHolder 模式与布局管理器解耦”：确为 RecyclerView 特点
- D ✅ “内置网络加载能力”：不属于 RecyclerView 优势

## 105. 第56题 convertView 的作用

![题目](../images/20261218-094152708.jpg)

**题目**：（单选）ListView 优化中 getView() 里 convertView 的作用是（ ）。A. 存储数据　B. 显示进度条　C. 复用已滑出屏幕的条目视图，减少 findViewById 与创建开销　D. 刷新布局

**解答**：C（复用已滑出屏幕的条目视图，减少 findViewById 与创建开销）

**解析**：convertView 是 ListView 对已滑出屏幕的条目视图的缓存，在 getView 中直接复用可避免重复创建视图与 findViewById。

- A ❌ “存储数据”：convertView 是 View，不存储数据
- B ❌ “显示进度条”：与条目视图缓存无关
- C ✅ “复用已滑出屏幕的条目视图，减少 findViewById 与创建开销”：正确
- D ❌ “刷新布局”：复用不能替代刷新

## 107. 第59题 ListView 条目点击事件

![题目](../images/20261218-094217737.jpg)

**题目**：（单选）ListView 条目点击事件通过（ ）设置。A. setOnClick()　B. setOnItemClickListener　C. setAdapter 自带点击　D. setOnClickListener（ListView 整体）

**解答**：B（setOnItemClickListener）

**解析**：ListView 通过 setOnItemClickListener(new AdapterView.OnItemClickListener(){...}) 设置条目点击回调。

- A ❌ “setOnClick()”：没有该方法
- B ✅ “setOnItemClickListener”：条目点击事件标准 API
- C ❌ “setAdapter 自带点击”：setAdapter 只绑定数据，不设置点击监听
- D ❌ “setOnClickListener（ListView 整体）”：只能监听整个 ListView 的点击，不能区分条目

## 108. 第60题 ListView 显示数据核心组件

![题目](../images/20261218-094227069.jpg)

**题目**：（单选）ListView 显示数据必需的核心组件是（ ）。A. Handler　B. Adapter（适配器）　C. Cursor（必须）　D. Fragment

**解答**：B（Adapter（适配器））

**解析**：ListView 必须通过 Adapter 把数据源转换为条目视图才能显示；Cursor 只是 SQLite 查询结果集，不是必需组件。

- A ❌ “Handler”：用于线程间消息通信，与列表显示无关
- B ✅ “Adapter（适配器）”：把数据源与条目视图绑定
- C ❌ “Cursor（必须）”：数据源可以是 List/数组，不必须用 Cursor
- D ❌ “Fragment”：页面组件，不是 ListView 数据绑定组件

---

> 上一篇：[ContentProvider 与网络](05-ContentProvider与网络.md) · 下一篇：[uni-app（课程补充）](08-uni-app.md) · [返回索引](README.md)
