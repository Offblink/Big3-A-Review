# 教学知识点：Fragment 动态切换（FragmentDemoActivity + Fragment1 + Fragment2）

---

## 一、Fragment 是什么

**Fragment 是 Activity 内可复用的界面片段**，拥有自己的生命周期、布局和逻辑。

### 为什么需要 Fragment？

| 痛点 | Fragment 解决方案 |
|---|---|
| 大屏平板分栏布局 | 左右两个 Fragment 并排显示 |
| 多页面复用同一界面 | 写一个 Fragment，多个 Activity 嵌入 |
| 模块化界面 | 把大 Activity 拆成多个 Fragment |

```
Activity 中的 Fragment 结构：

┌─────────────────────────┐
│        Activity         │
│  ┌─────────┬─────────┐ │
│  │Fragment1│Fragment2│ │  ← 两个 Fragment 同时显示
│  │(列表)   │(详情)   │ │
│  └─────────┴─────────┘ │
└─────────────────────────┘
```

---

## 二、Fragment 生命周期

Fragment 的生命周期比 Activity **更复杂**，因为它依赖于 Activity。

```
Activity.onCreate → Fragment.onAttach → Fragment.onCreate → Fragment.onCreateView
                                              → Fragment.onViewCreated → Fragment.onActivityCreated
                    ↓
Activity.onStart  → Fragment.onStart
                    ↓
Activity.onResume → Fragment.onResume    ← Fragment 真正可见可交互
                    ↓
Activity.onPause  → Fragment.onPause
                    ↓
Activity.onStop   → Fragment.onStop
                    ↓
Activity.onDestroyView → Fragment.onDestroy → Fragment.onDetach
```

**关键区别**：Fragment 多了 `onAttach`（挂载到 Activity）和 `onCreateView`（创建自己的布局）。

---

## 三、FragmentDemoActivity 完整流程

```
┌─────────────────────────────────────────────────────────────────────────┐
│                  Fragment 动态替换流程                                  │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  FragmentDemoActivity.onCreate()                                        │
│       │                                                                 │
│       ├─ fragmentManager = getSupportFragmentManager()                  │
│       │                                                                 │
│       ├─ btnShowF1 → replaceFragment(Fragment1.newInstance(...))       │
│       ├─ btnShowF2 → replaceFragment(Fragment2.newInstance(...))       │
│       └─ btnRemove → transaction.remove(currentFragment) + commit()    │
│       │                                                                 │
│       │  首次启动，savedInstanceState == null                           │
│       ▼                                                                 │
│  replaceFragment(Fragment1.newInstance(...))                            │
│       │                                                                 │
│       ▼                                                                 │
│  transaction = fragmentManager.beginTransaction()                        │
│       │                                                                 │
│       ▼                                                                 │
│  transaction.replace(R.id.fragment_container, fragment1)                │
│       │                                                                 │
│       │  replace = 先 remove 再 add（容器中只留一个）                   │
│       ▼                                                                 │
│  transaction.addToBackStack(null)                                       │
│       │                                                                 │
│       │  用户按返回键时 → Fragment 回退栈出栈 → 恢复上一个 Fragment      │
│       ▼                                                                 │
│  transaction.commit()   ← 提交事务（异步执行）                           │
│       │                                                                 │
│       ▼                                                                 │
│  Fragment1 生命周期触发：                                               │
│  onAttach → onCreate → onCreateView → onViewCreated → onStart → onResume │
│       │                                                                 │
│  用户点击 "显示 Fragment2"                                              │
│       │                                                                 │
│       ▼                                                                 │
│  replaceFragment(Fragment2.newInstance(...))                            │
│       │                                                                 │
│       ▼                                                                 │
│  Fragment1: onPause → onStop → onDestroyView → onDestroy → onDetach    │
│  Fragment2: onAttach → onCreate → onCreateView → ... → onResume        │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 四、Fragment 标准创建方式：工厂方法

### 4.1 为什么不用 new + setArguments？

```java
// ❌ 不推荐写法
Fragment1 fragment = new Fragment1();
Bundle args = new Bundle();
args.putString("title", "标题");
fragment.setArguments(args);
```

问题：配置变化重建时，Fragment 的默认空构造器会被调用，你手动 set 的参数**会丢失**。

### 4.2 工厂方法（推荐）

```java
// Fragment1.java:46-53
public static Fragment1 newInstance(String title, String content) {
    Fragment1 fragment = new Fragment1();   // 空构造器（Android 要求）
    Bundle args = new Bundle();
    args.putString(ARG_TITLE, title);
    args.putString(ARG_CONTENT, content);
    fragment.setArguments(args);            // Android 会自动保存并恢复
    return fragment;
}
```

**为什么安全？** Android 系统重建 Fragment 时，会自动保存并恢复 `arguments` Bundle。

---

## 五、Fragment 加载布局：onCreateView

```java
// Fragment1.java:62-75
@Nullable
@Override
public View onCreateView(@NonNull LayoutInflater inflater,
                         @Nullable ViewGroup container,
                         @Nullable Bundle savedInstanceState) {
    // inflater：把 XML 变成 View
    // container：父容器（R.id.fragment_container）
    View view = inflater.inflate(R.layout.fragment_demo, container, false);

    tvTitle = view.findViewById(R.id.fragment_tv_title);   // ⚠️ 用 view.findViewById
    tvContent = view.findViewById(R.id.fragment_tv_content);

    return view;   // 必须返回根 View
}
```

**三个参数的含义**

| 参数 | 作用 |
|---|---|
| `LayoutInflater inflater` | XML → View 的"打气筒" |
| `ViewGroup container` | Fragment 要被放到哪个父容器中 |
| `boolean attachToRoot` | 是否立即加到父容器中（通常传 false，Transaction 会处理） |

### 对比 Activity 的 setContentView

```java
// Activity 中
setContentView(R.layout.activity_main);

// Fragment 中
View view = inflater.inflate(R.layout.fragment_demo, container, false);
return view;
```

**Fragment 不能用 setContentView**，因为它需要返回 View 而不是直接设置。

---

## 六、FragmentTransaction 关键方法

| 方法 | 作用 | 本项目使用 |
|---|---|---|
| `replace(containerId, fragment)` | 替换容器中的 Fragment | `replace(R.id.fragment_container, fragment)` |
| `add(containerId, fragment)` | 添加 Fragment（不删除旧的） | - |
| `remove(fragment)` | 移除指定 Fragment | `transaction.remove(currentFragment)` |
| `hide(fragment)` / `show(fragment)` | 隐藏/显示（不销毁） | - |
| `addToBackStack(name)` | 加入回退栈，可按返回键回退 | `transaction.addToBackStack(null)` |
| `commit()` | 提交事务（异步） | ✅ 每次都要调 |

---

## 七、Fragment2 vs Fragment1 对比

| 对比项 | Fragment1 | Fragment2 |
|---|---|---|
| 工厂方法参数 | `newInstance(title, content)` 两个参数 | `newInstance(message)` 一个参数 |
| 布局 | `fragment_demo` | `fragment_demo`（复用同一布局） |
| 布局加载位置 | `onCreateView` 找控件 | `onCreateView` 里直接设置内容 |
| 额外方法 | `updateContent()` 供外部调用 | 无 |
| 背景色 | 默认（透明） | 橙色半透明（`0x1AFF9800`） |

---

## 八、Fragment 与 Activity 通信

**方式 1：Activity 直接持有 Fragment 引用**

```java
// Activity 中
Fragment1 fragment1 = (Fragment1) getSupportFragmentManager()
        .findFragmentById(R.id.fragment_container);
if (fragment1 != null) {
    fragment1.updateContent("新标题", "新内容");
}
```

**方式 2：Fragment 通过 getActivity() 回调**

```java
// Fragment 中
if (getActivity() instanceof MyActivity) {
    ((MyActivity) getActivity()).doSomething();
}
```

**方式 3：ViewModel / EventBus（大型项目）**

---

## 九、核心要点速查表

| 要点 | 说明 |
|---|---|
| Fragment 必须有空构造器 | Android 重建时通过反射调用空构造器 |
| 用工厂方法传参数 | `newInstance()` 确保配置变化后参数不丢失 |
| onCreateView 返回 View | Fragment 不能用 setContentView |
| 用 view.findViewById | 先 inflate 得到 view，再从 view 上找控件 |
| Transaction 必须 commit | 开启事务后一定要 commit 才会生效 |
| addToBackStack 启用返回栈 | 按返回键可回退到上一个 Fragment 状态 |
| replace vs add | replace 先删后加；add 叠加，旧的还在 |
| hide/show vs remove | hide 不销毁（快）；remove 销毁（省内存） |

---

## 十、chapter03 所有文件一览

| 文件 | 主题 |
|---|---|
| FragmentDemoActivity.java | Fragment 管理主 Activity |
| Fragment1.java | Fragment 基础示例 + 工厂方法 |
| Fragment2.java | Fragment 第二个示例 + 同一布局复用 |
| FragmentDemoNotes.md | 本文档 |