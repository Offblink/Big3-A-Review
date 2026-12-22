package com.and01.chapter06;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第六章案例：通过 ContentResolver 操作自定义 BookProvider
 *
 * ContentProvider 采用 C/S 架构：
 *   Server 端 = BookProvider（暴露数据，实现 6 个核心方法）
 *   Client 端 = ContentResolver（本 Activity 通过它调用 Server）
 *
 * ┌──────────────────┬────────────────────────┐
 * │ ContentResolver 调用      │  BookProvider 对应方法 │
 * ├──────────────────┼────────────────────────┤
 * │ resolver.query() │ → query()              │
 * │ resolver.insert()│ → insert()             │
 * │ resolver.update()│ → update()             │
 * │ resolver.delete()│ → delete()             │
 * │ resolver.getType()│ → getType()           │
 * │ (Provider 启动时)│ → onCreate()            │
 * └──────────────────┴────────────────────────┘
 *
 * 底层通信：ContentResolver → Binder IPC → ContentProvider
 * 即使 ContentProvider 和 Activity 在同一个进程，也是走 Binder 通信。
 */
public class BookProviderActivity extends AppCompatActivity {

    // 输入框
    // etId: 图书 ID（更新/删除时用来定位记录）
    // etName / etAuthor / etPrice: 图书的三个字段
    private EditText etId, etName, etAuthor, etPrice;

    // 结果显示区
    private TextView tvResult;

    // 6 个操作按钮：query / insert / update / delete / getType / reset
    private Button btnQuery, btnInsert, btnUpdate, btnDelete, btnGetType, btnReset;

    // 表级 URI：content://com.and01.book.provider/book
    // 对应 BookProvider 中 UriMatcher 的 BOOK_DIR 匹配码
    private final Uri BOOK_DIR_URI = BookProvider.BOOK_DIR_URI; // 表级 URI，用于查询全部、插入

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_provider);

        // 绑定所有控件
        etId = findViewById(R.id.et_book_id);
        etName = findViewById(R.id.et_book_name);
        etAuthor = findViewById(R.id.et_book_author);
        etPrice = findViewById(R.id.et_book_price);
        tvResult = findViewById(R.id.tv_book_result);

        btnQuery = findViewById(R.id.btn_book_query);
        btnInsert = findViewById(R.id.btn_book_insert);
        btnUpdate = findViewById(R.id.btn_book_update);
        btnDelete = findViewById(R.id.btn_book_delete);
        btnGetType = findViewById(R.id.btn_book_gettype);
        btnReset = findViewById(R.id.btn_book_reset);

        // 为 6 个按钮分别绑定点击事件，每个事件对应一个 ContentResolver 调用
        btnQuery.setOnClickListener(v -> queryAllBooks());
        btnInsert.setOnClickListener(v -> insertBook());
        btnUpdate.setOnClickListener(v -> updateBook());
        btnDelete.setOnClickListener(v -> deleteBook());
        btnGetType.setOnClickListener(v -> showType());
        btnReset.setOnClickListener(v -> resetInput());

        // 跳转到扩展案例：用 ContentProvider 读取系统相册照片
        findViewById(R.id.btn_go_photo_provider).setOnClickListener(v -> {
            startActivity(new Intent(this, PhotoProviderActivity.class));
        });

        // 进入页面自动查询一次，展示 BookProvider.onCreate() 预置的初始数据
        queryAllBooks();
    }

    /**
     * 查询所有图书 —— ContentResolver.query()
     * 对应 BookProvider.query() 的 BOOK_DIR 分支
     *
     * resolver.query(uri, projection, selection, selectionArgs, sortOrder)
     * 参数含义：
     *   uri           : 查询哪个表 → BOOK_DIR_URI
     *   projection    : 返回哪些列 → null = 返回全部列
     *   selection     : WHERE 条件 → null = 不加条件（查全部）
     *   selectionArgs : selection 中的 ? 占位符替换值 → null
     *   sortOrder     : 排序规则 → null
     */
    private void queryAllBooks() {
        // getContentResolver() 返回当前进程的 ContentResolver 实例
        ContentResolver resolver = getContentResolver(); // 获取当前进程的 ContentResolver 实例

        // 调用 query → 底层触发 BookProvider.query()
        // Cursor 是结果集的游标，需要遍历才能逐行取出数据
        Cursor cursor = resolver.query(BOOK_DIR_URI, null, null, null, null);

        StringBuilder sb = new StringBuilder("📚 图书列表（ContentResolver.query）：\n\n");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                // 通过列名获取索引，再根据列类型取出值
                // getColumnIndexOrThrow: 找不到列名时抛异常（开发期用这个，方便排查）
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));

                sb.append("ID:").append(id)
                        .append(" | 《").append(name).append("》")
                        .append(" 作者:").append(author)
                        .append(" 价格:¥").append(price).append("\n");
            }
            sb.append("\n共 ").append(cursor.getCount()).append(" 条记录");

            // ⚠️ Cursor 使用完必须 close()，否则会造成内存泄漏
            cursor.close();
        } else {
            sb.append("（无数据）");
        }
        tvResult.setText(sb.toString());
    }

    /**
     * 插入一本新书 —— ContentResolver.insert()
     * 对应 BookProvider.insert()
     *
     * 注意：insert 只能用表级 URI（BOOK_DIR_URI），
     *       不能用带 id 的单条 URI（insert 时 id 由数据库自动分配）
     */
    private void insertBook() {
        String name = etName.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        // 简单的非空校验
        if (name.isEmpty() || author.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "⚠️ 书名、作者、价格都要填", Toast.LENGTH_SHORT).show();
            return;
        }

        // ContentValues 是键值对容器，key = 列名，value = 列值
        // 和 SQLite 的 ContentValues 用法完全一样
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("author", author);
        values.put("price", Double.parseDouble(priceStr));

        // 调用 insert → BookProvider.insert() 被触发
        // 返回的 Uri 包含新记录的 id：content://com.and01.book.provider/book/新ID
        Uri resultUri = getContentResolver().insert(BOOK_DIR_URI, values);
        if (resultUri != null) {
            Toast.makeText(this, "✅ 插入成功：" + resultUri, Toast.LENGTH_SHORT).show();
            // 插入成功后重新查询，刷新列表显示
            queryAllBooks();
            resetInput();
        } else {
            Toast.makeText(this, "❌ 插入失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 更新指定图书 —— ContentResolver.update()
     * 对应 BookProvider.update() 的 BOOK_ITEM 分支
     *
     * 定位方式：URI 中直接携带 id（BOOK_DIR_URI + "/" + id）
     *          update(itemUri, values, null, null)
     *
     * 也可以用 BOOK_DIR_URI + selection 参数批量更新，例如：
     *   resolver.update(BOOK_DIR_URI, values, "price<?", new String[]{"50"}, null)
     *   → 把所有价格 < 50 的图书涨价
     */
    private void updateBook() {
        String idStr = etId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "⚠️ 请先输入要更新的图书 ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // ContentValues 只放需要更新的字段（支持部分更新）
        // 没填的字段不放进去，数据库里会保持原值
        ContentValues values = new ContentValues();
        String name = etName.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        if (!name.isEmpty()) values.put("name", name);
        if (!author.isEmpty()) values.put("author", author);
        if (!priceStr.isEmpty()) values.put("price", Double.parseDouble(priceStr));

        if (values.size() == 0) {
            Toast.makeText(this, "⚠️ 至少填写一项要更新的内容", Toast.LENGTH_SHORT).show();
            return;
        }

        // 构造单条记录的 URI：content://.../book/3
        Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + idStr);

        // 调用 update → BookProvider.update() 被触发
        // 返回值 = 影响的行数（0 表示没有匹配的记录）
        int rows = getContentResolver().update(itemUri, values, null, null);
        Toast.makeText(this, rows > 0 ? "✅ 更新成功，影响 " + rows + " 行" : "❌ 未找到该 ID 的图书", Toast.LENGTH_SHORT).show();
        queryAllBooks();
    }

    /**
     * 删除指定图书 —— ContentResolver.delete()
     * 对应 BookProvider.delete() 的 BOOK_ITEM 分支
     *
     * 定位方式和 update 一样：URI 携带 id
     * 也可以用 BOOK_DIR_URI + selection 批量删除
     */
    private void deleteBook() {
        String idStr = etId.getText().toString().trim();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "⚠️ 请先输入要删除的图书 ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri itemUri = Uri.parse(BOOK_DIR_URI + "/" + idStr);

        // 调用 delete → BookProvider.delete() 被触发
        int rows = getContentResolver().delete(itemUri, null, null);
        Toast.makeText(this, rows > 0 ? "✅ 删除成功，影响 " + rows + " 行" : "❌ 未找到该 ID 的图书", Toast.LENGTH_SHORT).show();
        queryAllBooks();
    }

    /**
     * 查看 MIME 类型 —— ContentResolver.getType()
     * 对应 BookProvider.getType()
     *
     * MIME 类型格式：vnd.android.cursor.{dir|item}/vnd.<authority>.<path>
     *   dir  = directory  = 多行记录（表级 URI）
     *   item = 单行记录    = 单条 URI
     *
     * 这个方法在 Intent Filter 匹配、文件分发等场景会用到，
     * 教学上主要是让读者理解 ContentProvider 暴露的"数据类型"概念。
     */
    private void showType() {
        ContentResolver resolver = getContentResolver();

        StringBuilder sb = new StringBuilder("🏷️ ContentResolver.getType() 返回值：\n\n");

        // 表级 URI → 多行类型（dir = directory，表示一组记录）
        sb.append("① 所有图书 URI：").append(BOOK_DIR_URI).append("\n");
        sb.append("   → MIME: ").append(resolver.getType(BOOK_DIR_URI)).append("\n\n");

        // 单条 URI → 单行类型（item，表示一条记录）
        Uri itemUri = Uri.parse(BOOK_DIR_URI + "/1");
        sb.append("② 单本图书 URI：").append(itemUri).append("\n");
        sb.append("   → MIME: ").append(resolver.getType(itemUri)).append("\n\n");

        sb.append("📌 onCreate() 已由 Provider 自动调用（初始化数据库 + 预置数据）");
        tvResult.setText(sb.toString());
    }

    /**
     * 清空所有输入框 —— 辅助方法
     */
    private void resetInput() {
        etId.setText("");
        etName.setText("");
        etAuthor.setText("");
        etPrice.setText("");
    }
}