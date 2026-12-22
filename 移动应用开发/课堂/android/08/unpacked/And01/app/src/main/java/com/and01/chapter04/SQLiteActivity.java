package com.and01.chapter04;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第四章案例：SQLite数据库学生管理
 *      掌握SQLite的使用 : Android中内嵌的数据库(小型数据库,存放的数据类型有限 类似于Access 数据文件)
 *      其主要的作用: 存放一些常用的数据保存的信息
 *
 *
 * 功能说明：
 * 1. 使用SQLiteOpenHelper创建数据库
 * 2. 实现学生信息的增删改查
 * 3. 通过Cursor读取数据并显示
 *
 * 知识点：
 *   list列表组件的使用(显示数据,事件的监听操作)
 * - SQLiteOpenHelper、onCreate/onUpgrade
 * - getWritableDatabase/getReadableDatabase
 * - execSQL、query、insert、update、delete //传统的sqlite的操作
 * - ContentValues传参 // 用于批量操作，提高效率
 * - Cursor遍历与关闭
 * 作业:room数据库的基本的操作
 */
public class SQLiteActivity extends AppCompatActivity {

    private EditText etName, etAge, etStudentId; //可输入的文本框
    private TextView tvResult; //显示结果的文本区 -- 后期使用list列表进行数据的显示
    private Button btnAdd, btnQuery, btnUpdate, btnDelete;
    private StudentDbHelper dbHelper; //自定义的数据库的操作辅助类 SQLiteOpenHelper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sqlite);

        dbHelper = new StudentDbHelper(this); //实例化SQLiteOpenHelper

        etStudentId = findViewById(R.id.et_student_id);
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        tvResult = findViewById(R.id.tv_result);
        btnAdd = findViewById(R.id.btn_add);
        btnQuery = findViewById(R.id.btn_query);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);

        btnAdd.setOnClickListener(v -> addStudent());
        btnQuery.setOnClickListener(v -> queryAll());
        btnUpdate.setOnClickListener(v -> updateStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());
    }

    /**
     * 添加学生
     */
    private void addStudent() {
        String id = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
            tvResult.setText("⚠️ 请填写完整信息");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();//使用SQLiteOpenHelper获取一个可写数据库的写入通道


        ContentValues values = new ContentValues(); //ContentValues用于批量操作，提高效率 目前最常用的方法
        //ContentValues存储的结构为map(key,value) 用于存储数据库中的数据 key为列名 value为列值
        values.put("student_id", id);
        values.put("name", name);
        values.put("age", Integer.parseInt(ageStr));

        long result = db.insert("students", null, values);
        if (result != -1) {
            tvResult.setText("✅ 添加成功！学号：" + id);
        } else {
            tvResult.setText("❌ 添加失败（学号可能已存在）");
        }
        db.close(); //关闭数据库连接,提交事务
        etStudentId.setText(""); //清空文本框
        etName.setText(""); //清空文本框
        etAge.setText(""); //清空文本框
    }

    /**
     * 查询所有学生  --  将查询的结果 拼接成为一个字符串,并显示在tvResult中显示
     */
    private void queryAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase(); //获取可读数据库的读取通道
        Cursor cursor = db.query("students",
                null, null, null, null, null, null);

        StringBuilder sb = new StringBuilder("📋 学生列表：\n\n");
        while (cursor.moveToNext()) {//游标可以下移,直到没有下一行数据
            String id = cursor.getString(cursor.getColumnIndexOrThrow("student_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            //在此处 进行对象的封装,将查询到的数据封装到一个对象中
            sb.append("学号:").append(id)
                    .append(" 姓名:").append(name)
                    .append(" 年龄:").append(age).append("\n");
        }
        sb.append("\n共 ").append(cursor.getCount()).append(" 条记录");

        tvResult.setText(sb.toString());
        cursor.close();
        db.close();
    }

    /**
     * 更新学生信息
     */
    private void updateStudent() {
        String id = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (id.isEmpty()) {
            tvResult.setText("⚠️ 请输入学号");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (!name.isEmpty()) values.put("name", name);
        if (!ageStr.isEmpty()) values.put("age", Integer.parseInt(ageStr));

        int rows = db.update("students", values,
                "student_id = ?", new String[]{id});//new String[]{id} 传递的参数
        tvResult.setText(rows > 0 ? "✅ 更新成功" : "❌ 未找到该学号");
        db.close();
    }

    /**
     * 删除学生
     */
    private void deleteStudent() {
        String id = etStudentId.getText().toString().trim();
        if (id.isEmpty()) {
            tvResult.setText("⚠️ 请输入学号");
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("students",
                "student_id = ?", new String[]{id});//new String[]{id} 传递的参数
        tvResult.setText(rows > 0 ? "✅ 删除成功" : "❌ 未找到该学号");
        db.close();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }

    // ============================================
    /**
        * 数据库帮助器内部类 :可以单独的创建
        操作Android的SQLite数据库,进行增删改查的操作 的前提 使用SQLiteOpenHelper
            此类中 : 1.数据库的创建onCreate (数据库的名称) 2.数据库的升级onUpgrade(数据库的版本号) --对应两个方法
             onCreate不会被程序调用,他的运行是触发模式的
            --当用户操作数据库时 使用了getWritableDatabase()或getReadableDatabase()方法,才会调用onCreate方法创建数据库
            getWritableDatabase()或getReadableDatabase()方法是操作数据库的前提,类似获取connection
           特点: onCreate只会调用一次,数据库创建完成后,后续操作数据库时,不会调用onCreate方法

           onUpgrade方法: 当数据库版本号发生变化时,会调用onUpgrade方法,用于升级数据库
           --升级数据库时,需要删除旧的表,创建新的表
    */
    // ============================================
    public static class StudentDbHelper extends SQLiteOpenHelper {
        //自定义了一个SQLiteOpenHelper的子类,用于操作数据库 重写了onCreate和onUpgrade方法

        private static final String DB_NAME = "student.db"; //后缀为.db
        private static final int DB_VERSION = 1;

        private static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS students (" +
                        "student_id TEXT PRIMARY KEY," +
                        "name TEXT NOT NULL," +
                        "age INTEGER)";

        public StudentDbHelper(android.content.Context context) { //参数为当前的容器上下文 App上下文
            super(context, DB_NAME, null, DB_VERSION); //创建一个数据库,就是一个数据文件
        }

        @Override
        public void onCreate(SQLiteDatabase db) { //db为数据库对象,用于执行SQL语句
            db.execSQL(CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS students");
            onCreate(db);
        }
    }
}
