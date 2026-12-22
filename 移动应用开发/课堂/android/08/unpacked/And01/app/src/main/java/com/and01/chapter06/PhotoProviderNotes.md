# 开发步骤详解：用 ContentProvider 读取系统相册照片

> 配套代码：`chapter06/PhotoProviderActivity.java`
> 配套布局：`res/layout/activity_photo_provider.xml`、`res/layout/item_photo.xml`
> 所属章节：第 06 章 · ContentProvider 与数据共享
> 定位：**本章扩展案例** —— 我们自己一行 Provider 代码都没写，但用的完全是同一套 API。

---

## 零、这个案例和第 06 章主案例的关系

第 06 章主案例是"自己写 Provider、自己读"：

```
BookProvider（Server，我们写的）  ←→  BookProviderActivity（Client，我们写的）
```

本案例是"**读系统写的 Provider**"：

```
MediaStore（Server，系统 media 应用写的）  ←→  PhotoProviderActivity（Client，我们写的）
```

**关键认知**：ContentProvider 的价值不在于"你会写它"，而在于"**你会用它**"。
Android 系统内置了海量 Provider：

| 系统 Provider | authority | 提供什么 |
|---|---|---|
| MediaStore | `media` | 照片、视频、音频 |
| ContactsContract | `com.android.contacts` | 通讯录 |
| CallLog | `com.android.calllog` | 通话记录 |
| Settings | `com.android.settings` | 系统设置项 |
| Browser | `com.android.browser` | 书签、历史 |
| Calendar | `com.android.calendar` | 日历事件 |
| Downloads | `com.android.providers.downloads` | 下载记录 |

你访问它们的方式，和访问自己写的 Provider **完全一样**：
`getContentResolver().query(uri, ...)` —— 一个 URI 走天下。

---

## 一、开发环境与前置认知

### 1.1 需要知道的三个前提

| 前提 | 说明 | 不满足会怎样 |
|---|---|---|
| 系统有媒体库 | 设备上至少存过一张照片 | 查询返回空 Cursor |
| 权限已授予 | 运行时申请通过 | 抛 `SecurityException` |
| 知道 authority | 相册的 authority 是 `media` | 抛 `Unknown content URI` |

### 1.2 版本差异（这是本案例最大的坑）

Android 对"读相册"这件事的权限模型改过三次：

| Android 版本 | API | 需要的权限 | 是否需要运行时申请 |
|---|---|---|---|
| 6.0 ~ 9 (Marshmallow ~ Pie) | 23–28 | `READ_EXTERNAL_STORAGE` | ✅ 需要 |
| 10 ~ 12 (Q ~ S) | 29–32 | `READ_EXTERNAL_STORAGE` | ✅ 需要 |
| 13+ (Tiramisu) | 33+ | `READ_MEDIA_IMAGES` | ✅ 需要 |
| 14+ (UpsideDownCake) | 34+ | `READ_MEDIA_IMAGES`（部分选取需 `READ_MEDIA_VISUAL_USER_SELECTED`） | ✅ 需要 |

> **Android 10 的分区存储**：即使有 `READ_EXTERNAL_STORAGE`，App 也读不到其他 App 私有目录下的文件。
> 但**媒体库（MediaStore）是个例外**——只要你申请了权限并走 MediaStore 查询，就能拿到所有照片的元数据和缩略图。
> 这正是本案例选 MediaStore 而不是"直接扫文件目录"的原因。

### 1.3 targetSdk 的影响

本项目 `targetSdk = 36`（Android 16），意味着：
- **必须**声明 `READ_MEDIA_IMAGES`，否则在 Android 13+ 上相册读不出来
- `READ_EXTERNAL_STORAGE` 在 Android 13+ 上**对媒体文件已失效**，但保留声明对 Android 12 及以下仍然必要

所以两个都要写：

```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

---

## 二、完整开发步骤（11 步）

### 步骤 1：确定目标 Provider 与 URI

**做什么**：查清楚你要访问的 Provider 的 authority 和路径。

**怎么查**：
1. 查官方文档：<https://developer.android.com/reference/android/provider/MediaStore>
2. 用代码反射验证（最快）：

```java
// 在任意 Activity 里打印，看 MediaStore 到底指向哪个 URI
Log.d("URI", MediaStore.Images.Media.EXTERNAL_CONTENT_URI.toString());
// 输出：content://media/external/images/media
```

**本案例结论**：

| URI | 含义 | 对应代码常量 |
|---|---|---|
| `content://media/external/images/media` | 外部存储上**所有图片** | `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` |
| `content://media/external/images/media/{id}` | 某一张具体图片 | `ContentUris.withAppendedId(集合URI, id)` |
| `content://media/external/video/media` | 所有视频 | `MediaStore.Video.Media.EXTERNAL_CONTENT_URI` |

**记忆要点**：
- `media` = authority（系统 media 应用的唯一标识）
- `external` = 外部存储卷（还有 `internal` 对应应用私有目录）
- `images/media` = path（资源路径，注意 `images` 和 `media` 是两层）

---

### 步骤 2：在 Manifest 声明权限

**文件**：`app/src/main/AndroidManifest.xml`

```xml
<!-- 权限声明 -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<!-- Android 13 (API 33) 及以上读取相册图片需要此权限 -->
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

<!-- Android 11+ 包可见性：启动 ACTION_VIEW 打开图片时必须声明，否则查不到查看器 -->
<queries>
    <intent>
        <action android:name="android.intent.action.VIEW" />
        <data android:mimeType="image/*" />
    </intent>
</queries>
```

**要点**：
1. 两个权限都写，兼容 Android 12 及以下和 13+
2. `<queries>` 不是权限，是 **Android 11+ 的包可见性声明**。
   没有它，Android 11+ 上 `startActivity(Intent(ACTION_VIEW))` 会找不到任何图片查看器，
   抛 `ActivityNotFoundException`——这个错非常隐蔽，因为 query 明明是成功的。
3. `READ_MEDIA_IMAGES` 在 Android 14 上还支持**部分选取**：
   用户可以只授权选中的照片，此时需要额外处理
   `PERMISSION_ACCESS_PARTIAL_PHOTOS` 权限与 `MediaStore.getPickImagesResult` 流程。

---

### 步骤 3：注册 Activity

```xml
<!-- 第06章：内容提供者与数据共享 -->
<activity android:name=".chapter06.BookProviderActivity" android:exported="true" >
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
<provider android:name=".chapter06.BookProvider"
    android:authorities="com.and01.book.provider"
    android:exported="true" />

<!-- 扩展案例：读取系统相册照片 -->
<activity android:name=".chapter06.PhotoProviderActivity" android:exported="false" />
```

> 本案例 Activity **不设为 LAUNCHER**（`BookProviderActivity` 已经是启动页了），
> 设为 `exported="false"` 表示只有本 App 能启动它。

**实际接线方式**：在 `BookProviderActivity` 的布局底部加一个跳转按钮。

```xml
<!-- res/layout/activity_book_provider.xml -->
<!-- 跳转扩展案例：用 ContentProvider 读取系统相册照片 -->
<Button
    android:id="@+id/btn_go_photo_provider"
    android:layout_width="match_parent"
    android:layout_height="44dp"
    android:layout_marginBottom="12dp"
    android:text="📷 扩展案例：读取系统相册照片" />
```

```java
// BookProviderActivity.java
findViewById(R.id.btn_go_photo_provider).setOnClickListener(v -> {
    startActivity(new Intent(this, PhotoProviderActivity.class));
});
```

> `exported="false"` 依然可以从**本 App 内部**用显式 Intent 启动——
> exported 只控制"外部 App 能否拉起你"，不限制"你自己能不能拉起自己"。

---

### 步骤 4：设计界面布局

**文件**：`res/layout/activity_photo_provider.xml`

结构（从上到下）：
1. 标题 TextView
2. **状态提示 TextView**（`tv_photo_status`）—— 显示权限状态、照片数量、URI 前缀
3. **空状态 TextView**（`tv_photo_empty`）—— 没有照片时显示
4. **GridView**（`gv_photo`）—— 3 列网格展示缩略图

关键属性：
```xml
<GridView
    android:numColumns="3"          <!-- 3 列网格 -->
    android:stretchMode="columnWidth" <!-- 每列等宽 -->
    android:verticalSpacing="6dp"
    android:horizontalSpacing="6dp" />
```

**文件**：`res/layout/item_photo.xml`（单个网格项）
1. ImageView（`iv_photo_item`）—— 高 110dp，`scaleType="centerCrop"` 裁切填满
2. TextView（`tv_photo_item_name`）—— 文件名，单行省略

> **为什么用 GridView 而不是 RecyclerView？**
> 本项目 `build.gradle` 里**没有声明 recyclerview 依赖**（虽然第 09 章有
> `RecyclerViewActivity.java`，但那是个未真正接线的教学壳）。
> 为了让本案例能直接编译运行，用框架自带的 `GridView` + `BaseAdapter`，
> 零新增依赖。生产项目当然应该用 RecyclerView + ViewHolder。

---

### 步骤 5：实现运行时权限流程

**这是本案例最核心的一步。**

**5.1 声明权限申请启动器（ActivityResult API）**

```java
private final ActivityResultLauncher<String> permissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        loadPhotos();          // ✅ 授权成功 → 查
                    } else {
                        showStatus("❌ 未获得相册权限，无法读取照片\n" +
                                "请到：设置 → 应用 → 权限 中手动授予", true);
                    }
                });
```

**5.2 检查权限并分支**

```java
private void checkPermissionAndLoad() {
    String permission = getRequiredPermission();

    if (ContextCompat.checkSelfPermission(this, permission)
            == PackageManager.PERMISSION_GRANTED) {
        loadPhotos();                        // 已授权 → 直接查
    } else {
        showStatus("正在申请相册权限…", false);
        permissionLauncher.launch(permission);  // 未授权 → 弹框申请
    }
}
```

**5.3 按版本返回权限名**

```java
private String getRequiredPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        return android.Manifest.permission.READ_MEDIA_IMAGES;   // Android 13+
    }
    return android.Manifest.permission.READ_EXTERNAL_STORAGE;   // Android 12 及以下
}
```

**5.4 什么时候触发检查？**

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_photo_provider);
    ...
    checkPermissionAndLoad();   // ← onCreate 里直接查权限
}
```

**在 onCreate 里查权限是安全的**，因为**弹框是异步的**——`launch()` 立即返回，
`onCreate` 继续往下走，权限对话框在之后才弹出来，回调在之后才触发。
这和第 05 章"权限对话框是异步的，必须由用户操作触发查询"是同一个道理。

---

### 步骤 6：执行查询（核心代码）

```java
private void loadPhotos() {
    // ① 拿到 ContentResolver
    ContentResolver resolver = getContentResolver();

    // ② 目标 URI：系统相册图片集合
    Uri collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

    // ③ 要哪些列
    String[] projection = new String[]{
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.MIME_TYPE
    };

    // ④ 过滤条件 + 排序
    String selection = MediaStore.Images.Media.MIME_TYPE + "=?";
    String[] selectionArgs = new String[]{"image/jpeg"};
    String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

    photoList.clear();

    // ⑤ 查询
    Cursor cursor = null;
    try {
        cursor = resolver.query(collectionUri, projection,
                selection, selectionArgs, sortOrder);
        if (cursor == null) { showStatus("❌ 查询失败：Cursor 为 null", true); return; }

        // ⑥ 取列索引
        int idCol    = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
        int nameCol  = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
        int dateCol  = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
        int sizeCol  = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
        int widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH);
        int heightCol= cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT);

        // ⑦ 遍历
        while (cursor.moveToNext()) {
            long id = cursor.getLong(idCol);
            PhotoBean bean = new PhotoBean();
            bean.id = id;
            bean.name = cursor.getString(nameCol);
            bean.size = cursor.getLong(sizeCol);
            bean.width = cursor.getInt(widthCol);
            bean.height = cursor.getInt(heightCol);
            bean.dateAdded = cursor.getLong(dateCol);

            // ★ 关键：把 _id 拼成完整 content URI
            bean.contentUri = ContentUris.withAppendedId(collectionUri, id);
            photoList.add(bean);
        }
    } catch (SecurityException e) {
        showStatus("❌ 读取相册被拒绝：" + e.getMessage(), true);
        return;
    } finally {
        if (cursor != null) cursor.close();   // ⑧ 必须 close
    }

    adapter.notifyDataSetChanged();
    updateEmptyState();
}
```

**对照第 06 章主案例的 query，四点一致、四点不同：**

| 维度 | BookProvider（自己写） | MediaStore（系统写） |
|---|---|---|
| URI 来源 | 自己定义常量 `BOOK_DIR_URI` | 用系统常量 `EXTERNAL_CONTENT_URI` |
| 谁做 UriMatcher 路由 | 自己的 `uriMatcher` | 系统内部路由，Client 无感 |
| projection | `null`（全列） | 显式列出 7 列（更规范高效） |
| selection | `null`（全查） | `MIME_TYPE = 'image/jpeg'` |
| 单条 URI 构造 | `Uri.parse(BOOK_DIR_URI + "/" + id)` | `ContentUris.withAppendedId(collectionUri, id)` |
| Cursor 关闭 | 必须 | 必须 |

> **注意 projection 的差别**：主案例传 `null` 拿全部列，因为表就 4 列。
> 读系统媒体库时**必须显式列列名**——系统表有几十个字段，全查会拖慢性能，
> 而且某些字段（如 `IS_FAVORITE`）在不同版本上不一定存在，会导致崩溃。

---

### 步骤 7：加载缩略图（OOM 防线）

**问题**：一张 4000×3000 的照片，ARGB_8888 解码后占 4000×3000×4 = **48 MB**。
网格里同时显示几十张 → 直接 OOM。

**正确做法：让系统返回缩略图。**

```java
private Bitmap loadThumbnail(Uri uri, long id) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+：官方 API
            return getContentResolver().loadThumbnail(
                    uri, new android.util.Size(200, 200), null);
            } else {
                // Android 9 及以下：走 Thumbnails 表
                // 注意：MICRO_THUMBNAIL 常量在新 SDK 中已被移除，
                // 这里直接用其字面量值 3（THUMBNAIL_SIZE_MICRO = 3）
                return MediaStore.Images.Thumbnails.getThumbnail(
                        getContentResolver(), id, 3, null);
            }
    } catch (Exception e) {
        return null;
    }
}
```

**在 Adapter 里异步加载：**

```java
@Override
public View getView(int position, View convertView, @NonNull ViewGroup parent) {
    ViewHolder holder;
    if (convertView == null) {
        convertView = LayoutInflater.from(PhotoProviderActivity.this)
                .inflate(R.layout.item_photo, parent, false);
        holder = new ViewHolder();
        holder.iv = convertView.findViewById(R.id.iv_photo_item);
        holder.tv = convertView.findViewById(R.id.tv_photo_item_name);
        convertView.setTag(holder);
    } else {
        holder = (ViewHolder) convertView.getTag();
    }

    PhotoBean bean = photoList.get(position);

    // ★ 复用时先清空，避免错位显示上一张的图
    holder.iv.setImageResource(android.R.drawable.ic_menu_gallery);

    new Thread(() -> {
        Bitmap bmp = loadThumbnail(bean.contentUri, bean.id);
        runOnUiThread(() -> {
            if (bmp != null) holder.iv.setImageBitmap(bmp);
        });
    }).start();

    holder.tv.setText(bean.name);
    return convertView;
}
```

**三个必做的细节**：
1. **复用前先重置 ImageView** —— 否则快速滑动时 A 的位置显示着 B 的图
2. **后台线程解码** —— `loadThumbnail` 也要走 Binder + 解码，不能在主线程调
3. **用 `setTag` 存 ViewHolder** —— 避免每次 `findViewById`

> 生产环境这里应该换成 Glide / Picasso（第 07 章有 Glide 的案例），
> 它会自动做内存缓存、磁盘缓存、请求去重。用原生 `new Thread` 只是为了
> 保持本案例零依赖、可直接运行。

---

### 步骤 8：处理空状态与错误状态

```java
private void updateEmptyState() {
    if (photoList.isEmpty()) {
        tvEmpty.setVisibility(View.VISIBLE);
        gridView.setVisibility(View.GONE);
        showStatus("📷 相册里没有找到图片\n" +
                "（可能是设备上确实没有照片，或 MIME 过滤条件不匹配）", true);
    } else {
        tvEmpty.setVisibility(View.GONE);
        gridView.setVisibility(View.VISIBLE);

        long totalSize = 0;
        for (PhotoBean b : photoList) totalSize += b.size;

        showStatus("📷 通过 MediaStore ContentProvider 读到 " + photoList.size()
                + " 张图片，合计 " + formatSize(totalSize)
                + "\nURI 前缀：content://media/external/images/media/{id}", false);
    }
}
```

**为什么"没权限"和"没照片"必须区分显示？**

| 情况 | 用户看到的 | 用户会怎么想 |
|---|---|---|
| 没权限但显示"没有照片" | "相册是空的" | "我明明存了 100 张照片，App 坏了" → 卸载 |
| 没权限但显示"没权限" | "去设置里授权" | 知道该怎么做 → 继续用 |

**这是所有"读系统数据"类 App 的通用原则**：权限问题永远要单独提示。

---

### 步骤 9：打开图片（第二次 ContentProvider 交互）

```java
private void openImage(Uri uri) {
    try {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);                                    // content:// URI
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); // ★ 临时授权
        startActivity(intent);
    } catch (Exception e) {
        Toast.makeText(this, "⚠️ 没有找到可以打开图片的应用", Toast.LENGTH_SHORT).show();
    }
}
```

**这里发生的事**：
1. 我们把 `content://media/.../1234` 交给系统图片查看器
2. 查看器是**另一个 App**，它需要读这个 URI 的权限
3. `FLAG_GRANT_READ_URI_PERMISSION` 让系统**临时授予**它读权限
4. 查看器内部同样用 `ContentResolver.query()` 去查这个 URI

**这就是 ContentProvider 的完整生态**：A 写数据 → B 通过 URI 读 → C 通过 URI 再传给 D。

**不加 FLAG_GRANT_READ_URI_PERMISSION 会怎样？**
查看器查这个 URI 时会抛 `SecurityException`，表现为"点图片闪退"或"图片显示不出来"。

---

### 步骤 10：注册 Activity 并运行验证

在 Manifest 注册后（步骤 3 已做），运行验证清单：

| # | 操作 | 预期结果 |
|---|---|---|
| 1 | 首次进入页面 | 弹出权限对话框（系统样式） |
| 2 | 点"允许" | 状态栏显示 "读到 N 张图片"，网格出现缩略图 |
| 3 | 点"拒绝" | 状态栏红色提示 "❌ 未获得相册权限" |
| 4 | 拒绝后点"允许" | 正常显示照片 |
| 5 | 设置里手动授权后重进 | 直接显示照片，不弹框 |
| 6 | 设置里撤销权限后重进 | 弹框重新申请 |
| 7 | 点某张照片 | 打开系统图片查看器，显示对应图片 |
| 8 | 设备里删掉所有照片后重进 | 显示空状态提示 |

**看日志**：
```bash
adb logcat | grep -i "MediaProvider\|SecurityException"
```

---

### 步骤 11：排查清单（遇到问题按这个顺序查）

| 现象 | 可能原因 | 解决方案 |
|---|---|---|
| `SecurityException` | 权限未授予 / 被撤销 | 检查 Manifest 声明 + 运行时申请逻辑 |
| `Unknown content URI` | authority 写错 | 确认是 `media` 不是 `com.android.media` |
| 查询返回空 Cursor | 没有照片 / MIME 过滤不匹配 | 去掉 selection 试试；或用 `image/*` |
| 崩溃 `IllegalArgumentException: Column 'xxx' does not exist` | 用了该版本不存在的列 | 用 `getColumnIndex`（返回 -1）替代 `getColumnIndexOrThrow` |
| 图片显示但很模糊 | 用了 MICRO_THUMBNAIL（值 3） | 改用 `loadThumbnail(uri, Size(400,400), null)` |
| OOM | 直接解码原图 | 用 `loadThumbnail` / Glide |
| 点击图片闪退 | 缺 `FLAG_GRANT_READ_URI_PERMISSION` | 加上该 flag |
| Android 11+ 找不到查看器 | 缺 `<queries>` 声明 | 补 `<queries>` 块 |
| 状态栏显示正常但网格空白 | GridView 高度为 0 | 父布局用了 `layout_weight`，GridView 设 `layout_height="0dp"` + `layout_weight="1"` |

---

## 三、本案例的技术要点总结

### 3.1 与主案例的对照

| 维度 | 主案例（BookProvider） | 扩展案例（MediaStore） |
|---|---|---|
| Server 端 | 自己写 `ContentProvider` 子类 | 系统 media 应用 |
| 是否需要注册 | 要在 Manifest 声明 `<provider>` | 不用，系统已注册 |
| URI authority | `com.and01.book.provider` | `media` |
| 权限 | 自己定义 permission | 用系统 `READ_MEDIA_IMAGES` |
| 危险权限申请 | 需要（自己定义的 dangerous 权限） | 需要（系统媒体权限） |
| 客户端调用 | 完全相同 | 完全相同 |

### 3.2 三条通用经验

1. **URI 是唯一契约**
   不管 Provider 是自己写的还是系统的，Client 端都只需要知道一个 URI 字符串。
   拿到 URI，就能 query/insert/update/delete，别的都不用管。

2. **权限永远要单独提示**
   "没权限" ≠ "没数据"。这两个状态必须用不同文案，否则用户会以为 App 坏了。

3. **别直接解码原图**
   任何从 ContentProvider 拿到的图片数据，都要走缩略图 API 或图片库。
   原图解码的内存开销是缩略图的几十倍。

### 3.3 可以继续扩展的方向

| 方向 | 做法 |
|---|---|
| 按日期分组 | `selection = DATE_ADDED BETWEEN ? AND ?` |
| 只看某目录 | `selection = RELATIVE_PATH = ?`（Android 10+） |
| 查视频 | 换成 `MediaStore.Video.Media.EXTERNAL_CONTENT_URI` |
| 查音频 | `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI` |
| 监听变化 | 注册 `ContentObserver` 监听 `EXTERNAL_CONTENT_URI` |
| 部分选取 | Android 14+ 的 `MediaStore.getPickImagesResult` |
| 写到相册 | `ContentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)` |

> **写入系统相册**用的是同一个 MediaStore Provider：
> `insert()` 之后需要把 `RELATIVE_PATH` 设为 `Pictures/xxx`，
> 并在 `IS_PENDING` 为 true 期间写文件，写完再置 false —— 否则其他 App 看不到。
> 这就是第 06 章主案例里 `insert()` + `notifyChange()` 的真实应用场景。
