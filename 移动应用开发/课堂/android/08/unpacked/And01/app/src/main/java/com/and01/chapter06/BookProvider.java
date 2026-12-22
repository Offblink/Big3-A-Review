package com.and01.chapter06;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.content.UriMatcher;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 第六章案例：自定义 ContentProvider —— 图书数据提供者
 *   作业: 使用Android的系统ContentProvider，实现照片或者是视频等的跨应用共享。
 *
 * ContentProvider 是 Android 四大组件之一，用于**跨应用**共享结构化数据。
 * 本 Provider 对外暴露一张 book 表，通过标准的 6 个核心方法提供 CRUD。
 *
 * URI 格式：content://com.and01.book.provider/book
 *          content://com.and01.book.provider/book/{id}
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │ ContentProvider 6 个核心方法（按调用顺序）：                         │
 * │                                                                  │
 * │ ① onCreate()   — Provider 首次启动时调用（仅一次）               │
 * │                  负责初始化数据库、设置表结构、预置初始数据          │
 * │                                                                  │
 * │ ② query()      — 查询（对应 SQL SELECT）                        │
 * │                  ContentResolver.query() → 触发此方法             │
 * │                                                                  │
 * │ ③ getType()    — 返回 URI 对应的 MIME 类型                        │
 * │                  告诉调用方"这个 URI 指向的是什么类型的数据"          │
 * │                                                                  │
 * │ ④ insert()     — 插入（对应 SQL INSERT）                        │
 * │                  ContentResolver.insert() → 触发此方法            │
 * │                  只能用表级 URI，单条 insert 由数据库自动生成 id    │
 * │                                                                  │
 * │ ⑤ update()     — 更新（对应 SQL UPDATE）                        │
 * │                  ContentResolver.update() → 触发此方法            │
 * │                                                                  │
 * │ ⑥ delete()     — 删除（对应 SQL DELETE）                        │
 * │                  ContentResolver.delete() → 触发此方法            │
 * └──────────────────────────────────────────────────────────────────┘
 */
public class BookProvider extends ContentProvider { //继承ContentProvider类，实现数据提供者功能

    // ──────────────────── 常量定义 ────────────────────

    // authority = Provider 的唯一标识，全局不能重复
    // 格式约定：一般用 "包名 + .provider"
    public static final String AUTHORITY = "com.and01.book.provider";

    // 数据库中的表名
    private static final String TABLE_NAME = "book";

    // 表级 URI（常量）：content://com.and01.book.provider/book
    // 暴露给 Client 端（如 BookProviderActivity）使用
    public static final Uri BOOK_DIR_URI = Uri.parse("content://" + AUTHORITY + "/book"); // 表级 URI，用于查询全部、插入

    // ──────────────────── UriMatcher 匹配码 ────────────────────

    // BOOK_DIR  ：匹配 /book       → 整表操作（查询全部、插入）
    // BOOK_ITEM ：匹配 /book/#     → 单条操作（查询单条、更新、删除）
    //   # = 通配符，只能匹配数字；* = 通配符，匹配任意字符串
    private static final int BOOK_DIR = 0;// 整表操作（查询全部、插入）
    private static final int BOOK_ITEM = 1;// 单条操作（查询单条、更新、删除）

    // UriMatcher 负责把 URI 匹配成上述的 int 常量，方便 switch 判断
    // UriMatcher.NO_MATCH = 默认值（-1），表示没匹配上
    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    // 静态代码块：类加载时只执行一次，提前注册好 URI 匹配规则
    static {
        // 表级匹配：content://com.and01.book.provider/book       → BOOK_DIR
        uriMatcher.addURI(AUTHORITY, "book", BOOK_DIR);
        // 单条匹配：content://com.and01.book.provider/book/数字 → BOOK_ITEM
        uriMatcher.addURI(AUTHORITY, "book/#", BOOK_ITEM);
    }

    // 内部的数据库帮助器，负责建表和数据访问
    private BookDbHelper dbHelper; //使用一个内部类BookDbHelper，负责数据库的创建和操作

    // ==============================================================
    // ① onCreate — Provider 首次启动时调用，负责初始化
    // 注意：整个 Provider 生命周期中只会被调用一次
    // 这里做三件事：
    //   1. 创建 SQLiteOpenHelper 实例
    //   2. 确保 book 表存在（如果不存在 onCreate 会自动建表）
    //   3. 预置 3 本示例图书（只有表为空时才插入，防止重复）
    // ==============================================================
    @Override
    public boolean onCreate() { //当前Provider创建时调用，初始化数据库 只执行一次
        dbHelper = new BookDbHelper(getContext());
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 查询一下表中是否已有数据，没有才预置
        // 目的：用户卸载重装后有初始数据；正常使用时不会重复插入
        Cursor c = db.query(TABLE_NAME, null, null, null, null, null, null);
        if (c.getCount() == 0) {
            ContentValues v = new ContentValues();

            v.put("name", "Android 第一行代码");
            v.put("author", "郭霖");
            v.put("price", 79.00);
            db.insert(TABLE_NAME, null, v);

            v.clear(); // ⚠️ ContentValues 是同一个对象，clear 后再 put 新值
            v.put("name", "Android 开发艺术探索");
            v.put("author", "任玉刚");
            v.put("price", 89.00);
            db.insert(TABLE_NAME, null, v);

            v.clear();
            v.put("name", "疯狂 Android 讲义");
            v.put("author", "李刚");
            v.put("price", 69.00);
            db.insert(TABLE_NAME, null, v);
            v.clear();
            v.put("name", "精修 Android 讲义");
            v.put("author", "王五");
            v.put("price", 19.00);
            db.insert(TABLE_NAME, null, v);
        }
        c.close();
        return true;
    }

    // ==============================================================
    // ② query — 查询数据（SELECT）
    // 参数说明：
    //   uri           : 查询哪个表/哪条记录（UriMatcher 匹配成 BOOK_DIR / BOOK_ITEM）
    //   projection    : 要返回的列 → null = 全部列
    //   selection     : WHERE 条件 → null = 无过滤
    //   selectionArgs : selection 中 ? 占位符的替换值
    //   sortOrder     : 排序规则
    // 返回值：Cursor（结果集游标），调用方用完要 close
    //
    // 重点：cursor.setNotificationUri() — 设置后，当该 URI 的数据变化时
    //       通过 notifyChange() 可以通知观察者自动刷新
    // ==============================================================
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, //访问的地址，根据地址判断是查询全部表还是单条记录
                        @Nullable String[] projection,
                        @Nullable String selection,
                        @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase(); // 查询用只读库
        Cursor cursor;

        // 根据 UriMatcher 的匹配结果，决定是查整表还是单条
        switch (uriMatcher.match(uri)) { //此时调用使用的地址 content://com.and01.book.provider/book
            case BOOK_DIR:
                // 整表查询：SELECT * FROM book [WHERE ...] [ORDER BY ...]
                cursor = db.query(TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case BOOK_ITEM:
                // 单条查询：SELECT * FROM book WHERE id = ?
                // getPathSegments() 把 URI 路径拆成数组，[0]="book", [1]="数字id"
                String bookId = uri.getPathSegments().get(1);
                cursor = db.query(TABLE_NAME, projection, "id=?", new String[]{bookId}, null, null, sortOrder);
                break;
            default:
                // 既不是 /book 也不是 /book/# → 非法 URI
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // ⭐ 通知 Cursor 监听这个 URI 的数据变化
        // 如果调用方注册了 ContentObserver，数据变了 Cursor 会自动刷新
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    // ==============================================================
    // ④ insert — 插入数据（INSERT）
    // 规则：只能用表级 URI（BOOK_DIR），insert 不支持单条 URI
    // 返回值：新插入记录的完整 URI，如 content://.../book/5
    //         调用方可以用这个 URI 直接定位刚插入的记录
    // ==============================================================
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        // insert 只能接受 /book 这种表级 URI，不接受 /book/1
        if (uriMatcher.match(uri) != BOOK_DIR) {
            throw new IllegalArgumentException("Only support dir URI for insert");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase(); // 写入操作要用可写库

        // 调用 SQLite API 执行真正的插入，返回新记录的 id
        long newId = db.insert(TABLE_NAME, null, values);

        // ContentUris.withAppendedId() 把 id 追加到 URI 末尾
        // 例如：content://.../book + 5 → content://.../book/5
        Uri returnUri = ContentUris.withAppendedId(uri, newId); // 生成新记录的 URI  回显给调用方

        // ⭐ notifyChange — 通知所有监听这个 URI 的观察者：数据变了！
        // 典型场景：Activity 用 CursorLoader 自动刷新列表
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(returnUri, null);
        }
        return returnUri;
    }

    // ==============================================================
    // ⑤ update — 更新数据（UPDATE）
    // BOOK_DIR  分支：配合 selection 参数可批量更新
    //                例：把所有价格 < 50 的图书涨价
    // BOOK_ITEM 分支：URI 携带 id，更新指定一条记录
    // 返回值：影响的行数（0 = 没有记录匹配）
    // ==============================================================
    @Override
    public int update(@NonNull Uri uri,
                      @Nullable ContentValues values,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int updatedRows;

        switch (uriMatcher.match(uri)) {
            case BOOK_DIR:
                // 整表级更新：UPDATE book SET ... WHERE selection
                updatedRows = db.update(TABLE_NAME, values, selection, selectionArgs);
                break;
            case BOOK_ITEM:
                // 单条更新：UPDATE book SET ... WHERE id = ?
                String bookId = uri.getPathSegments().get(1);
                updatedRows = db.update(TABLE_NAME, values, "id=?", new String[]{bookId});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // 只有真正更新到了行，才通知观察者
        if (updatedRows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return updatedRows;
    }

    // ==============================================================
    // ⑥ delete — 删除数据（DELETE）
    // 逻辑和 update 对称：
    //   BOOK_DIR  → 配合 selection 批量删
    //   BOOK_ITEM → 删指定 id 的那一条
    // 返回值：删除的行数
    // ==============================================================
    @Override
    public int delete(@NonNull Uri uri,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int deletedRows;

        switch (uriMatcher.match(uri)) {
            case BOOK_DIR:
                // 整表级删除：DELETE FROM book WHERE selection
                deletedRows = db.delete(TABLE_NAME, selection, selectionArgs);
                break;
            case BOOK_ITEM:
                // 单条删除：DELETE FROM book WHERE id = ?
                String bookId = uri.getPathSegments().get(1);
                deletedRows = db.delete(TABLE_NAME, "id=?", new String[]{bookId});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        // 删除成功才通知
        if (deletedRows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return deletedRows;
    }

    // ==============================================================
    // ③ getType — 返回 URI 对应的 MIME 类型
    // 格式规范：
    //   多行记录 → vnd.android.cursor.dir/vnd.<authority>.<path>
    //   单行记录 → vnd.android.cursor.item/vnd.<authority>.<path>
    //
    // 用途：
    //   1. Intent 中根据 MIME 类型匹配能处理该数据的 Activity
    //   2. 告诉调用方"这个 URI 指向的是一组记录还是一条记录"
    //   3. 作为 ContentProvider 的"元数据"暴露
    // ==============================================================
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case BOOK_DIR:
                // dir = directory，表示一组记录 /book
                return "vnd.android.cursor.dir/vnd.com.and01.book";
            case BOOK_ITEM:
                // item = 单条记录 /book/1
                return "vnd.android.cursor.item/vnd.com.and01.book";
            default:
                return null;
        }
    }

    // ==============================================================
    // 内部类：SQLiteOpenHelper —— 负责数据库的创建和版本管理
    //
    // SQLiteOpenHelper 是 Android 操作 SQLite 的标准入口，
    // 重写 onCreate() 和 onUpgrade() 两个方法即可。
    //
    // onCreate()  ：数据库文件第一次创建时调用（只一次），用来建表
    // onUpgrade() ：数据库版本号升高时调用，用来升级表结构
    // ==============================================================
    private static class BookDbHelper extends SQLiteOpenHelper {

        // 数据库文件名（Android 中数据库文件默认存于 /data/data/<包名>/databases/）
        private static final String DB_NAME = "book.db";

        // 数据库版本号，升级数据库时改这个数字会触发 onUpgrade()
        private static final int DB_VERSION = 1;

        // 建表 SQL 语句
        // id    : INTEGER PRIMARY KEY AUTOINCREMENT — 主键，自增
        // name  : TEXT — 书名
        // author: TEXT — 作者
        // price : REAL — 价格（SQLite 中实数用 REAL）
        private static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS book (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "author TEXT," +
                "price REAL)";

        public BookDbHelper(Context context) {
            // 参数：Context, 数据库名, 自定义 CursorFactory（一般传 null）, 版本号
            super(context, DB_NAME, null, DB_VERSION);
        }

        // 数据库第一次创建时执行：建表
        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(CREATE_TABLE);
        }

        // 版本号升高时执行：删掉旧表重新建（简单粗暴）
        // 实际项目中应考虑数据迁移，这里为了教学简单处理
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
            onCreate(db);
        }
    }
}