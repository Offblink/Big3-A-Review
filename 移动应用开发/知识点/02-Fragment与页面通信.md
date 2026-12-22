# Fragment 与页面通信

> 篇目 3/8 · 上一篇：[Android 基础与 Activity](01-Android基础与Activity.md) · 下一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
> 范围：Fragment 概念与宿主关系、生命周期、动态加载/替换核心、Fragment 通信。覆盖导言：单选 3、多选 3、判断 3；页面通信补充 Activity 回传（单选 2 相关）。

---

## 1. Fragment 概念与宿主关系

**考点**：判断 3“Fragment 能不能独立存在，还是必须嵌入 Activity 中使用？”

- **Fragment（片段）** 是 Activity 内可复用的界面片段，拥有自己的布局、生命周期和事件处理，可视为“迷你 Activity/子 Activity”。
- **必须依附于 Activity，不能独立存在（判断 3：不能独立存在，必须嵌入 Activity）**。宿主 Activity 销毁时，其所有 Fragment 也随之销毁。
- 特点：模块化、可在运行时动态添加/移除/替换、适配平板分栏、配合 ViewPager/底部导航复用。
- 与 Activity 对比（课件第 3 章）：

| 对比维度 | Fragment | Activity |
|---|---|---|
| 独立性 | 依附于 Activity，不能独立存在 | 可独立存在 |
| 生命周期 | 依附宿主，受宿主影响 | 独立生命周期 |
| 布局加载 | `onCreateView()` 返回 View | `onCreate()` 里 `setContentView()` |
| Manifest | **无需注册** | **必须注册** |
| 复用性 | 高 | 较低 |
| 管理 | `FragmentManager` 管理 | 系统管理 |
| 回退栈 | 支持 `addToBackStack` | 系统 Task 栈 |

---

## 2. Fragment 生命周期

**考点**：多选 3“Fragment 的生命周期方法有哪些？”

课件列出的 **11 个核心回调**（按调用顺序）：

`onAttach()` → `onCreate()` → `onCreateView()` → `onActivityCreated()` → `onStart()` → `onResume()` → `onPause()` → `onStop()` → `onDestroyView()` → `onDestroy()` → `onDetach()`

| 方法 | 调用时机/作用 |
|---|---|
| `onAttach(Context)` | Fragment 与 Activity 建立关联，可获取宿主引用 |
| `onCreate(Bundle)` | Fragment 被创建，初始化非视图数据、读取 `getArguments()` |
| `onCreateView(LayoutInflater, ViewGroup, Bundle)` | **加载布局并返回根 View**（Fragment 必须实现的核心方法；不能用 `setContentView`） |
| `onViewCreated(View, Bundle)` | 视图创建完成后的初始化（课程笔记补充；在 `onCreateView` 之后） |
| `onActivityCreated(Bundle)` | 宿主 Activity 已创建完成（已废弃，旧教材列在 11 个里） |
| `onStart()` | Fragment 对用户可见（但未获得焦点） |
| `onResume()` | Fragment 获得焦点，可与用户交互 |
| `onPause()` | 失去焦点，仍可见 |
| `onStop()` | 完全不可见 |
| `onDestroyView()` | Fragment 的**视图**被销毁（视图生命周期结束，实例仍在） |
| `onDestroy()` | Fragment 实例被销毁，清理资源 |
| `onDetach()` | 与 Activity 解除关联，生命周期结束 |

**两组生命周期**：Fragment **实例**生命周期（`onAttach → onCreate → ... → onDestroy → onDetach`）与**视图**生命周期（`onCreateView → onViewCreated → ... → onDestroyView`）。`replace` 压入回退栈时，被替换 Fragment 只销毁视图层（`onDestroyView`），实例仍活着。

**代码落点 1：Fragment1 工厂方法（传参）**

源码：[`Fragment1.java`](<../课堂/android/03/code/Fragment1.java#L46-L53>)　**L46–L53**

```java
    public static Fragment1 newInstance(String title, String content) {
        Fragment1 fragment = new Fragment1(); //构建Fragment实例 显示的组件
        Bundle args = new Bundle(); //创建Bundle对象，用于传递参数
        args.putString(ARG_TITLE, title);
        args.putString(ARG_CONTENT, content);
        fragment.setArguments(args); //将参数设置到Fragment实例中
        return fragment;
    }
```

**代码落点 2：onCreateView 加载布局**

源码：[`Fragment1.java`](<../课堂/android/03/code/Fragment1.java#L61-L75>)　**L61–L75**

```java
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // 加载Fragment布局  ,定义显示何种组件
        View view = inflater.inflate(R.layout.fragment_demo, container, false);

        tvTitle = view.findViewById(R.id.fragment_tv_title);
        tvContent = view.findViewById(R.id.fragment_tv_content);
        //如果希望出现 其他的组件 在此处进行 定义和声明
        //例如：Button btn = view.findViewById(R.id.fragment_btn_click);

        return view;
    }
```

**代码落点 3：onViewCreated 里取 getArguments 并更新 UI**

源码：[`Fragment1.java`](<../课堂/android/03/code/Fragment1.java#L77-L90>)　**L77–L90**

```java
    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 获取参数并更新UI  ,显示的组件的内容
        Bundle args = getArguments();//获取Fragment实例中的参数 与Activity进行交互
        if (args != null) {
            String title = args.getString(ARG_TITLE, "默认标题");
            String content = args.getString(ARG_CONTENT, "默认内容");
            tvTitle.setText(title);
            tvContent.setText(content);
        }
    }
```

---

## 3. 动态加载与替换的核心

**考点**：单选 3“Activity 当中的显示替换（Fragment）所依赖的核心是什么？”

**标准答案（按代码顺序）**：

1. **`FragmentManager`**：通过 `getSupportFragmentManager()` 获取，负责管理 Activity 中的 Fragment、维护回退栈（若选项是“核心类/核心对象”，选它）。
2. **`FragmentTransaction`**：`fragmentManager.beginTransaction()` 开启事务。
3. **容器 ID**：Activity 布局里必须有占位容器（如 `<FrameLayout android:id="@+id/fragment_container"/>`）。
4. 执行 `transaction.replace(R.id.fragment_container, fragment)`（或 `add`/`remove`/`hide`/`show`）。
5. `transaction.addToBackStack(null)`（可选，支持返回键回退）。
6. **`transaction.commit()`** 提交事务（**异步**执行，不是立刻完成；若需立即执行用 `commitNow()`，但注意规则）。

**动态加载 vs 静态加载**（课件）：
- 静态加载：在布局 XML 中用 `<fragment>` 标签声明，Activity 启动时自动加载。
- 动态加载：Java 代码中通过 `FragmentManager`/`FragmentTransaction` 在运行时添加、替换、移除。

**代码落点 1：替换 Fragment（replace + 回退栈 + commit）**

源码：[`FragmentDemoActivity.java`](<../课堂/android/03/code/FragmentDemoActivity.java#L73-L82>)　**L73–L82**

```java
    private void replaceFragment(Fragment fragment) { // 私有辅助方法，参数为要显示的Fragment实例，内部封装了replace+addToBackStack+commit的标准流程
        FragmentTransaction transaction = fragmentManager.beginTransaction(); // 开启一个新的Fragment事务
        transaction.replace(R.id.fragment_container, fragment); // 使用replace将fragment_container容器中的内容替换为目标Fragment，等价于先remove再add

        // 添加到回退栈，用户可按返回键回到上一个Fragment
        transaction.addToBackStack(null); // 将本次replace操作加入回退栈，参数name为null表示不指定标识名，按返回键会回退到上一个Fragment状态

        transaction.commit(); // 提交事务，异步执行replace操作
        currentFragment = fragment; // 更新当前Fragment引用，保持与界面显示同步
    }
```

**代码落点 2：获取 FragmentManager 与首次加载判断**

源码：[`FragmentDemoActivity.java`](<../课堂/android/03/code/FragmentDemoActivity.java#L38>)　**L38**

```java
        fragmentManager = getSupportFragmentManager(); // 通过getSupportFragmentManager获取FragmentManager实例（AndroidX兼容库方式）
```

源码：[`FragmentDemoActivity.java`](<../课堂/android/03/code/FragmentDemoActivity.java#L64-L67>)　**L64–L67**

```java
        // 默认显示Fragment1
        if (savedInstanceState == null) { // 判断savedInstanceState是否为null，为null说明Activity是第一次创建（非屏幕旋转等重建场景）
            replaceFragment(Fragment1.newInstance("Fragment1", "默认加载的第一个Fragment")); // 首次启动时默认加载Fragment1
        }
```

**代码落点 3：移除当前 Fragment**

源码：[`FragmentDemoActivity.java`](<../课堂/android/03/code/FragmentDemoActivity.java#L55-L62>)　**L55–L62**

```java
        btnRemove.setOnClickListener(v -> {
            if (currentFragment != null) { // 先判断当前是否存在已显示的Fragment，避免空指针异常
                FragmentTransaction transaction = fragmentManager.beginTransaction(); // 开启一个Fragment事务，事务内的操作可批量提交
                transaction.remove(currentFragment); // 调用remove方法将当前Fragment从容器中移除
                transaction.commit(); // 提交事务，使remove操作立即生效
                currentFragment = null; // 将引用置空，表示当前没有显示的Fragment
            }
        });
```

**代码落点 4：Fragment2 的布局加载与参数显示**

源码：[`Fragment2.java`](<../课堂/android/03/code/Fragment2.java#L34-L53>)　**L34–L53**

```java
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_demo, container, false);

        tvMessage = view.findViewById(R.id.fragment_tv_title);
        TextView tvDesc = view.findViewById(R.id.fragment_tv_content);

        tvMessage.setText("Fragment2");
        tvDesc.setText("这是第二个Fragment，演示Fragment替换操作\n\n"
                + "当前消息：" + (getArguments() != null
                ? getArguments().getString(ARG_MESSAGE, "") : ""));

        // 设置背景色标识
        view.setBackgroundColor(0x1AFF9800);

        return view;
    }
```

---

## 4. Fragment 与 Activity 通信

- **Activity → Fragment**：创建时用 `setArguments(Bundle)`（推荐静态工厂 `newInstance(...)`）；Fragment 在 `onCreate`/`onCreateView`/`onViewCreated` 中 `getArguments()` 读取。配置变化重建时系统会恢复 `arguments`，所以不要用无参 `new` + 事后 set 字段代替。
- **Fragment → Activity**：
  1. 让宿主 Activity 实现接口，Fragment 在 `onAttach` 中 `getActivity()` 强转并回调（推荐，解耦）；
  2. 或通过 `getActivity()` 直接调用宿主公开方法 / 用 `FragmentManager` 找到目标 Fragment 调用其公开方法（`Fragment1.updateContent(...)` 供 Activity 直接调用，见源码 L96–L101）。
- **Fragment 之间**：通过宿主 Activity 中转，或 `getParentFragmentManager().setFragmentResult(...)`（现代方式；课件用 Activity 中转）。

---

## 5. 易错点与命题对照

- **判断 3**：Fragment 不能独立存在；它没有独立的 Manifest 注册，必须依附 Activity。
- **多选 3**：11 个回调重点记 `onAttach`、`onCreate`、`onCreateView`、`onActivityCreated`、`onStart`、`onResume`、`onPause`、`onStop`、`onDestroyView`、`onDestroy`、`onDetach`；不要漏 `onDestroyView`/`onDetach`。
- **单选 3**：动态替换核心是 `FragmentManager`（`beginTransaction` → `replace` → `commit`），容器控件是 Activity 布局里的 `FrameLayout`（`fragment_container`）。
- `onCreateView` 里必须 `return view`；Fragment 不能用 `setContentView`。
- `commit()` 是异步；事务要提交才生效。
- 转换屏幕后若 `savedInstanceState != null`，不要重复加载默认 Fragment（避免叠加两份）。

**本文件对应题号**：单选 3；多选 3；判断 3。Activity 数据回传代码见 [01 §3.3](01-Android基础与Activity.md#33-返回数据setresult-与-activityresultlauncher)。

---

> 上一篇：[Android 基础与 Activity](01-Android基础与Activity.md) · 下一篇：[数据存储与 SQLite](03-数据存储与SQLite.md) · [返回 README](README.md) · [返回索引](../知识点索引.md)
