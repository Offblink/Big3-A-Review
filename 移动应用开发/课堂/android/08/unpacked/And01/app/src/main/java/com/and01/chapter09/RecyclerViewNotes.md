# 教学知识点：RecyclerView 高性能列表（RecyclerViewActivity）

---

## 一、RecyclerView 是什么

**RecyclerView** 是 Android 5.0 推出的现代列表控件，是 ListView/GridView 的**全面升级版**。

```
Android 列表控件演进：
┌──────────┐  ┌──────────┐  ┌──────────────┐
│ ListView │  │GridView   │  │ RecyclerView │
│ (垂直列表)│  │(网格列表) │  │  一个控件覆盖 │
│  无动画   │  │  无动画   │  │  所有布局    │
└──────────┘  └──────────┘  │  内置动画    │
                             │  更灵活、高效 │
                             └──────────────┘
```

---

## 二、RecyclerView vs ListView 核心对比

| 对比项 | ListView | RecyclerView |
|---|---|---|
| 布局形式 | 只能垂直 | **LinearLayoutManager（线性）** |
|   | 只能垂直 | **GridLayoutManager（网格）** |
|   | 只能垂直 | **StaggeredGridLayoutManager（瀑布流）** |
| ViewHolder | 可选，需手动实现 | **强制必须用** |
| 条目动画 | ❌ 无 | **内置 ItemAnimator** |
| Item 间距 | 手动 setPadding | **ItemDecoration** |
| 点击事件 | setOnItemClickListener | **在 Adapter 内部设置** |
| 复用机制 | convertView | **RecycledViewPool（更高效）** |
| Item 类型 | 支持但麻烦 | **getItemViewType 轻松多类型** |

---

## 三、RecyclerView 三大核心角色

```
┌─────────────────────────────────────────────────────────────────────────┐
│                                                                         │
│  RecyclerView（容器控件）                                               │
│       │                                                                 │
│       ├── LayoutManager    ← ① 决定怎么摆（线性/网格/瀑布流）           │
│       │                                                                 │
│       ├── Adapter          ← ② 提供数据和创建 ViewHolder               │
│       │       │                                                         │
│       │       └── ViewHolder ← 单个条目的视图持有者                    │
│       │                                                                 │
│       └── ItemDecoration   ← ③ 条目间的分割线/间距（可选）             │
│                                                                         │
│       数据源：List<Data> dataList                                       │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 四、RecyclerViewActivity 完整流程

### 4.1 设置 LayoutManager —— 布局方式

```java
// RecyclerViewActivity.java:41-44
recyclerView = findViewById(R.id.recycler_view);

// 方式 1：线性布局（垂直）
recyclerView.setLayoutManager(new LinearLayoutManager(this));

// 方式 2：线性布局（水平）
// new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

// 方式 3：网格布局（spanCount = 每行几列）
// new GridLayoutManager(this, 2)

// 方式 4：瀑布流（第一行靠左，第二行靠右交错）
// new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
```

### 4.2 创建 Adapter —— 核心逻辑

```java
// RecyclerViewActivity.java:117-210
public static class FruitAdapter extends RecyclerView.Adapter<FruitAdapter.FruitViewHolder> {

    private List<Fruit> fruitList;

    // ① 新建 ViewHolder（inflate item 布局）
    @Override
    public FruitViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fruit, parent, false);
        return new FruitViewHolder(itemView);
    }

    // ② 绑定数据到 ViewHolder
    @Override
    public void onBindViewHolder(FruitViewHolder holder, int position) {
        Fruit fruit = fruitList.get(position);
        holder.tvName.setText(fruit.getName());
        holder.tvPrice.setText("¥" + fruit.getPrice());
        // 点击事件通常在这里设置（用 position）
    }

    // ③ 总条数
    @Override
    public int getItemCount() {
        return fruitList.size();
    }

    // ViewHolder 内部类
    public static class FruitViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;
        TextView tvPrice;

        public FruitViewHolder(View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_fruit);
            tvName = itemView.findViewById(R.id.tv_fruit_name);
            tvPrice = itemView.findViewById(R.id.tv_fruit_price);
        }
    }
}
```

### Adapter 三个必实现方法

| 方法 | 调用时机 | 作用 |
|---|---|---|
| `onCreateViewHolder(parent, viewType)` | **需要新条目视图**时 | inflate 布局 + 创建 ViewHolder |
| `onBindViewHolder(holder, position)` | **绑定数据**时 | 从 position 取数据 → 填充到 holder |
| `getItemCount()` | 需要知道总条数时 | 返回数据源大小 |

### 4.3 三件套初始化

```java
// RecyclerViewActivity.java:41-51
recyclerView.setLayoutManager(new LinearLayoutManager(this));   // ① 布局

adapter = new FruitAdapter(fruitList);                           // ② Adapter
recyclerView.setAdapter(adapter);                                 // ③ 绑定

// 可选：添加分割线
recyclerView.addItemDecoration(new DividerItemDecoration(this,
    DividerItemDecoration.VERTICAL));
```

---

## 五、数据更新的正确姿势

```java
// ❌ 错误：直接改 List 不刷新 → UI 不会变！
fruitList.clear();
fruitList.add(newFruit);
// 必须手动通知

// ✅ 正确方式
fruitList.add(newFruit);
adapter.notifyDataSetChanged();          // 全量刷新（简单但性能差）

// ✅✅ 更精细的刷新（高性能）
fruitList.add(newFruit);
adapter.notifyItemInserted(position);    // 只刷新新增的那一行

adapter.notifyItemChanged(position);     // 只更新某一行
adapter.notifyItemRemoved(position);     // 某一行被删了
adapter.notifyItemMoved(fromPos, toPos); // 某一行移动了
```

### 四种刷新方法对比

| 方法 | 作用 | 性能 |
|---|---|---|
| `notifyDataSetChanged()` | 全部重绘 | 差 |
| `notifyItemInserted(pos)` | 新增行 | 好 |
| `notifyItemChanged(pos)` | 更新行 | 好 |
| `notifyItemRemoved(pos)` | 删除行 | 好 |
| `notifyItemRangeChanged(start, count)` | 更新连续多行 | 中 |

---

## 六、ViewHolder 模式深度理解

### 为什么 RecyclerView 强制用 ViewHolder？

```
没有 ViewHolder（ListView 的 convertView 方式）：

  每次 getView 都可能调用 findViewById
  ↓
  findViewById 是 O(n) 操作，在复杂布局中很慢
  ↓
  滚动时明显卡顿

有 ViewHolder：

  onCreateViewHolder 时只调用一次 findViewById
  结果缓存到成员变量中
  ↓
  后续 onBindViewHolder 直接用成员变量赋值
  ↓
  滚动丝滑
```

### ViewHolder 中到底放什么

```java
public static class FruitViewHolder extends RecyclerView.ViewHolder {
    // ✅ 所有子 View 的引用
    ImageView ivIcon;
    TextView tvName;
    TextView tvPrice;

    // ✅ 可选：存放上下文
    Context context;

    // ❌ 不要放：数据对象本身
    // Fruit currentFruit;  ← 数据应该在 onBindViewHolder 中取

    public FruitViewHolder(View itemView) {
        super(itemView);
        ivIcon = itemView.findViewById(R.id.iv_fruit);
        tvName = itemView.findViewById(R.id.tv_fruit_name);
        tvPrice = itemView.findViewById(R.id.tv_fruit_price);
        context = itemView.getContext();
    }
}
```

---

## 七、点击事件处理

### 方式 1：在 onBindViewHolder 中设置（简单）

```java
@Override
public void onBindViewHolder(FruitViewHolder holder, int position) {
    Fruit fruit = fruitList.get(position);
    holder.tvName.setText(fruit.getName());

    holder.itemView.setOnClickListener(v -> {
        Toast.makeText(context, "点击了：" + fruit.getName(), Toast.LENGTH_SHORT).show();
    });

    holder.itemView.setOnLongClickListener(v -> {
        fruitList.remove(position);
        notifyItemRemoved(position);
        return true;
    });
}
```

### 方式 2：接口回调（解耦）

```java
// Adapter 中定义接口
public interface OnItemClickListener {
    void onItemClick(Fruit fruit, int position);
}

// Adapter 构造时传入
private OnItemClickListener listener;
public FruitAdapter(List<Fruit> list, OnItemClickListener listener) {
    this.fruitList = list;
    this.listener = listener;
}

// onBindViewHolder 中调用
holder.itemView.setOnClickListener(v ->
    listener.onItemClick(fruit, holder.getAdapterPosition()));
```

---

## 八、多类型 Item —— getItemViewType

```java
// 如果需要不同行显示不同布局（如：顶部 Banner + 商品列表）

@Override
public int getItemViewType(int position) {
    // 返回不同的类型标识
    if (position == 0) return TYPE_BANNER;
    return TYPE_PRODUCT;
}

@Override
public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
    if (viewType == TYPE_BANNER) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(v);
    } else {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }
}
```

---

## 九、完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│                  RecyclerViewActivity 运行流程                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  onCreate()                                                             │
│       │                                                                 │
│       ├─ 准备数据源 fruitList（初始几条）                                │
│       │                                                                 │
│       ├─ recyclerView.setLayoutManager(new LinearLayoutManager(this))   │
│       │                                                                 │
│       ├─ adapter = new FruitAdapter(fruitList)                          │
│       │                                                                 │
│       ├─ recyclerView.setAdapter(adapter)                               │
│       │                                                                 │
│       ▼                                                                 │
│  RecyclerView 开始布局 → 触发 Adapter 回调                               │
│       │                                                                 │
│       │                                    屏幕可见范围内               │
│       │                                    共 N 条 → 调 onCreateViewHolder N 次 │
│       │                                    → 调 onBindViewHolder N 次   │
│       ▼                                                                 │
│  用户点击 "添加水果"                                                    │
│       │                                                                 │
│       ▼                                                                 │
│  fruitList.add(newFruit);                                               │
│  adapter.notifyItemInserted(fruitList.size() - 1);                      │
│  // 触发：adapter 重新布局 → onCreateViewHolder / onBindViewHolder       │
│       │                                                                 │
│  用户滚动列表                                                           │
│       │                                                                 │
│       ▼                                                                 │
│  RecyclerView 回收屏幕外的 ViewHolder → 放到 RecycledViewPool           │
│  // 新出现的位置直接复用 pool 中的 ViewHolder → 调 onBindViewHolder 换数据│
│  // 性能极高！                                                          │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 十、Recycler 复用原理（进阶）

```
RecyclerView 内存中存在三个区域：

┌─────────────────────────────────────────────┐
│  屏幕可见区域（Attach）                       │  ← 当前显示的 ViewHolder
├─────────────────────────────────────────────┤
│  预取区域（Cache）                           │  ← 刚滑出屏幕还没完全离开
├─────────────────────────────────────────────┤
│  回收池（RecycledViewPool）                  │  ← 放可复用的 ViewHolder
│  ├─ scrap （已 detach，准备复用）            │
│  ├─ cached （完整 ViewHolder）              │
│  └─ shared （跨多个 RecyclerView 共享）     │
└─────────────────────────────────────────────┘

滑动出新的位置 → 先去 RecycledViewPool 找可复用的
    │ 找到 → 直接 onBindViewHolder（不需要 inflate）
    │ 没找到 → onCreateViewHolder（需要 inflate 布局）
```

---

## 十一、核心要点速查表

| 要点 | 说明 |
|---|---|
| 三件套必全 | RecyclerView + LayoutManager + Adapter |
| ViewHolder 强制要求 | onCreateViewHolder + onBindViewHolder |
| LayoutManager 三种 | 线性 / 网格 / 瀑布流 |
| notify 方法不能忘 | 改了数据必须手动通知 |
| 精细 notify 性能好 | ItemInserted/Changed/Removed 优于全量 |
| ItemDecoration 间距 | 替代 ListView 的 padding 做法 |
| ViewHolder 持所有子 View | findViewById 只在 onCreateViewHolder 里调一次 |
| 多类型 getItemViewType | 不同 position 返回不同类型 |
| getAdapterPosition | 取当前条目的真实位置（不要用外部变量） |
| NestedScrolling | RecyclerView 嵌套滚动（AppBarLayout 等场景） |

---

## 十二、chapter09 所有文件一览

| 文件 | 主题 |
|---|---|
| RecyclerViewActivity.java | RecyclerView 基础案例 + 增删 |
| RecyclerViewNotes.md | 本文档 |