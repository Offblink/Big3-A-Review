package com.and01.chapter06;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.and01.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 第六章扩展案例：用 ContentProvider 读取【系统相册】里的照片
 *
 * ┌───────────────────────────────────────────────────────────────────┐
 * │ 本案例的"提供者"不是我们自己写的，而是系统内置的 MediaStore     │
 * │                                                                   │
 * │   Client 端 = PhotoProviderActivity（本文件）                     │
 * │   Server 端 = MediaStore（系统应用 media provider）              │
 * │                                                                   │
 * │   我们从头到尾【没有】写 ContentProvider 子类，                   │
 * │   但用的完全是同一套 API：ContentResolver + URI。                │
 * └───────────────────────────────────────────────────────────────────┘
 *
 * 核心 URI：
 *   content://media/external/images/media        ← 全部图片
 *   content://media/external/images/media/{id}    ← 单张图片
 *
 * 权限（targetSdk 36 的分版本处理）：
 *   Android 13 (API 33) 及以上 → READ_MEDIA_IMAGES
 *   Android 12 (API 32) 及以下 → READ_EXTERNAL_STORAGE
 *   两者都必须在 Manifest 里声明，且危险权限要运行时申请。
 *
 * 本案例的完整开发步骤见：chapter06/PhotoProviderNotes.md
 */
public class PhotoProviderActivity extends AppCompatActivity {

    // 权限申请码（用 ActivityResult API 时不需要，但保留以便对照旧写法）
    private static final int REQ_READ_MEDIA = 1001;

    // 查询结果缓存：PhotoBean 列表，交给 GridView 的 Adapter 渲染
    private final List<PhotoBean> photoList = new ArrayList<>();

    // GridView 适配器
    private PhotoAdapter adapter;

    // 结果显示区（显示查询到的数量、权限状态等）
    private TextView tvStatus;

    // 网格
    private GridView gridView;

    // 空状态提示
    private TextView tvEmpty;

    /**
     * 运行时权限申请启动器。
     *
     * 用 ActivityResult API（而不是已废弃的 onRequestPermissionsResult），
     * 回调只在"用户做出选择后"触发，逻辑集中在一处。
     */
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            // ✅ 授权成功 → 立刻查询照片
                            loadPhotos();
                        } else {
                            // ❌ 用户拒绝 → 明确告诉用户"没权限"，而不是"没有照片"
                            showStatus("❌ 未获得相册权限，无法读取照片\n" +
                                    "请到：设置 → 应用 → 权限 中手动授予", true);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_provider);

        tvStatus = findViewById(R.id.tv_photo_status);
        tvEmpty = findViewById(R.id.tv_photo_empty);
        gridView = findViewById(R.id.gv_photo);

        // 初始化适配器并绑定到 GridView
        adapter = new PhotoAdapter();
        gridView.setAdapter(adapter);

        // 点击某张图片 → 打开系统图片查看器（另一个 ContentProvider 消费者）
        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                PhotoBean bean = photoList.get(position);
                openImage(bean.contentUri);
            }
        });

        // 先检查权限
        checkPermissionAndLoad();
    }

    // ==============================================================
    // 权限流程：检查 → 分支
    // ==============================================================

    /**
     * 检查权限并分支处理
     *
     * 这是本案例最关键的一步：
     *   已授权 → 直接查
     *   未授权 → 弹框申请（不能默默跳过，否则用户以为"相册是空的"）
     */
    private void checkPermissionAndLoad() {
        String permission = getRequiredPermission();

        // ContextCompat.checkSelfPermission 兼容 API 23 以下的旧版本
        // （本项目 minSdk 24，实际都走 ContextCompat 更稳）
        if (ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED) {
            // 已授权
            loadPhotos();
        } else {
            // 未授权 → 弹框申请
            showStatus("正在申请相册权限…", false);
            permissionLauncher.launch(permission);
        }
    }

    /**
     * 根据系统版本返回需要的权限名
     *
     * Android 13 (API 33) 起，READ_EXTERNAL_STORAGE 被拆分成更细的
     * 媒体权限，读图片必须用 READ_MEDIA_IMAGES。
     */
    private String getRequiredPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return android.Manifest.permission.READ_MEDIA_IMAGES;
        }
        return android.Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    // ==============================================================
    // 核心：ContentResolver.query() 查询系统相册
    // ==============================================================

    /**
     * 查询系统相册里的所有图片
     *
     * 这一段就是 ContentProvider 的标准查询流程：
     *   1. 拿到 ContentResolver
     *   2. 用系统 Provider 的 URI 去 query
     *   3. 遍历 Cursor 取字段
     *   4. close()
     *
     * 注意：URI 里的 authority 是 <b>media</b>，不是我们自己的包名——
     * 因为照片数据由系统的 MediaStore 持有。
     */
    private void loadPhotos() {
        // ① 拿到 ContentResolver
        ContentResolver resolver = getContentResolver();

        // ② 系统相册的图片集合 URI
        //    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        //    = content://media/external/images/media
        Uri collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        // ③ 要查询哪些列（projection = null 表示全部，但显式列出更规范、效率更高）
        String[] projection = new String[]{
                MediaStore.Images.Media._ID,                 // 图片 ID
                MediaStore.Images.Media.DISPLAY_NAME,        // 文件名
                MediaStore.Images.Media.DATE_ADDED,          // 加入时间（秒）
                MediaStore.Images.Media.SIZE,                // 文件大小（字节）
                MediaStore.Images.Media.WIDTH,               // 宽度（像素）
                MediaStore.Images.Media.HEIGHT,              // 高度（像素）
                MediaStore.Images.Media.MIME_TYPE            // MIME 类型
        };

        // ④ 查询条件：只取图片类型，按加入时间倒序（最新的在最前面）
        String selection = MediaStore.Images.Media.MIME_TYPE + "=?";
        String[] selectionArgs = new String[]{"image/jpeg"};

        // 排序：按加入时间倒序
        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

        photoList.clear();

        // ⑤ 执行查询 —— 这一行内部发生了 Binder 跨进程通信
        Cursor cursor = null;
        try {
            cursor = resolver.query(collectionUri, projection,
                    selection, selectionArgs, sortOrder);

            if (cursor == null) {
                showStatus("❌ 查询失败：Cursor 为 null", true);
                return;
            }

            // ⑥ 遍历 Cursor
            //    getColumnIndexOrThrow：列名写错时立刻抛异常，便于开发期排查
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
            int nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
            int dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
            int sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
            int widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH);
            int heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idCol);
                String name = cursor.getString(nameCol);
                long dateAdded = cursor.getLong(dateCol);
                long size = cursor.getLong(sizeCol);
                int width = cursor.getInt(widthCol);
                int height = cursor.getInt(heightCol);

                // ★ 关键：把 _id 拼成完整的 content URI
                //   ContentUris.withAppendedId(collectionUri, id)
                //   = content://media/external/images/media/1234
                Uri contentUri = ContentUris.withAppendedId(collectionUri, id);

                PhotoBean bean = new PhotoBean();
                bean.id = id;
                bean.name = name;
                bean.size = size;
                bean.width = width;
                bean.height = height;
                bean.dateAdded = dateAdded;
                bean.contentUri = contentUri;
                photoList.add(bean);
            }
        } catch (SecurityException e) {
            // 权限被撤销 / 未授予的兜底
            showStatus("❌ 读取相册被拒绝：" + e.getMessage(), true);
            return;
        } finally {
            // ⑦ Cursor 必须关闭，否则内存泄漏
            if (cursor != null) {
                cursor.close();
            }
        }

        // ⑧ 刷新界面
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    /**
     * 更新状态文字和空状态视图
     */
    private void updateEmptyState() {
        if (photoList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            gridView.setVisibility(View.GONE);
            showStatus("📷 相册里没有找到图片\n" +
                    "（可能是设备上确实没有照片，或 MIME 过滤条件不匹配）", true);
        } else {
            tvEmpty.setVisibility(View.GONE);
            gridView.setVisibility(View.VISIBLE);

            // 统计总大小
            long totalSize = 0;
            for (PhotoBean b : photoList) {
                totalSize += b.size;
            }
            showStatus("📷 通过 MediaStore ContentProvider 读到 " + photoList.size()
                    + " 张图片，合计 " + formatSize(totalSize)
                    + "\nURI 前缀：content://media/external/images/media/{id}", false);
        }
    }

    private void showStatus(String text, boolean isError) {
        tvStatus.setText(text);
        tvStatus.setTextColor(isError ? 0xFFD32F2F : 0xFF388E3C);
    }

    /**
     * 字节数转可读文本
     */
    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        return String.format("%.1f MB", size / 1024.0 / 1024.0);
    }

    // ==============================================================
    // 缩略图加载：避免一次性解码全尺寸大图导致 OOM
    // ==============================================================

    /**
     * 加载缩略图
     *
     * 直接用 BitmapFactory 解码原图，一张 4000×3000 的照片要占 48MB，
     * 几十张就 OOM。正确做法是让系统返回缩略图。
     *
     * API 29+：ContentResolver.loadThumbnail(uri, size, signal)
     * API 24-28：MediaStore.Images.Thumbnails.getThumbnail(resolver, id, size, null)
     */
    private Bitmap loadThumbnail(Uri uri, long id) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10 及以上：官方推荐 API
                return getContentResolver().loadThumbnail(uri, new android.util.Size(200, 200), null);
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

    /**
     * 打开系统图片查看器
     *
     * 这里又是一次 ContentProvider 的跨进程调用：
     *   我们把 content:// URI 交给系统的图片查看 App，
     *   它内部再去查询这个 Provider 把图片显示出来。
     */
    private void openImage(Uri uri) {
        try {
            android.content.Intent intent = new android.content.Intent(
                    android.content.Intent.ACTION_VIEW);
            // 注意：只传 data URI，不传 MIME type，避免某些查看器不匹配
            intent.setData(uri);
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "⚠️ 没有找到可以打开图片的应用", Toast.LENGTH_SHORT).show();
        }
    }

    // ==============================================================
    // 数据模型
    // ==============================================================

    /**
     * 一张图片的信息
     */
    static class PhotoBean {
        long id;
        String name;
        long size;
        int width;
        int height;
        long dateAdded;
        Uri contentUri;
    }

    // ==============================================================
    // GridView 适配器
    // ==============================================================

    /**
     * 照片网格适配器
     *
     * 用 BaseAdapter 而不是 RecyclerView，是为了让本案例不引入额外依赖
     * （本项目 build.gradle 里没有声明 recyclerview）。
     */
    private class PhotoAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return photoList.size();
        }

        @Override
        public PhotoBean getItem(int position) {
            return photoList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return photoList.get(position).id;
        }

        @Nullable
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

            // 异步加载缩略图（在后台线程解码，避免卡主线程）
            new Thread(() -> {
                Bitmap bmp = loadThumbnail(bean.contentUri, bean.id);
                final Bitmap result = bmp;
                runOnUiThread(() -> {
                    if (result != null) {
                        holder.iv.setImageBitmap(result);
                    } else {
                        holder.iv.setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                    holder.iv.setTag(result);
                });
            }).start();

            // 复用时先清空，避免错位显示上一张的图
            holder.iv.setImageResource(android.R.drawable.ic_menu_gallery);
            holder.tv.setText(bean.name);

            return convertView;
        }

        class ViewHolder {
            ImageView iv;
            TextView tv;
        }
    }
}
