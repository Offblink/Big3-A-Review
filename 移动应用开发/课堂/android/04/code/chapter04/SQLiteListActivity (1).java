package com.and01.chapter04;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import java.util.ArrayList;
import java.util.List;

public class SQLiteListActivity extends AppCompatActivity {

    private EditText etStudentId, etName, etAge;
    private Button btnAdd, btnQuery, btnUpdate, btnDelete;
    private ListView lvStudents; //列表组件
    private StudentDbHelper dbHelper;
    private List<Student> studentList;//填充的数据的集合
    private StudentAdapter adapter; //列表的适配器

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sqlite_list);

        dbHelper = new StudentDbHelper(this);
        studentList = new ArrayList<>();

        etStudentId = findViewById(R.id.et_student_id);
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        btnAdd = findViewById(R.id.btn_add);
        btnQuery = findViewById(R.id.btn_query);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);
        lvStudents = findViewById(R.id.lv_students);

        adapter = new StudentAdapter();
        lvStudents.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addStudent());
        btnQuery.setOnClickListener(v -> queryAll());
        btnUpdate.setOnClickListener(v -> updateStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());

        lvStudents.setOnItemClickListener((parent, view, position, id) -> {
            Student s = studentList.get(position);
            etStudentId.setText(s.getStudentId());
            etName.setText(s.getName());
            etAge.setText(String.valueOf(s.getAge()));
            Toast.makeText(this, "选中：" + s.getName(), Toast.LENGTH_SHORT).show();
        });

        lvStudents.setOnItemLongClickListener((parent, view, position, id) -> {
            Student s = studentList.get(position);
            deleteByPosition(s);
            return true;
        });

        queryAll();
    }

    private void addStudent() {
        String id = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "⚠️ 请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("student_id", id);
        values.put("name", name);
        values.put("age", Integer.parseInt(ageStr));

        long result = db.insert("students", null, values);
        db.close();

        if (result != -1) {
            Toast.makeText(this, "✅ 添加成功", Toast.LENGTH_SHORT).show();
            clearInputs();
            queryAll();
        } else {
            Toast.makeText(this, "❌ 添加失败（学号可能已存在）", Toast.LENGTH_SHORT).show();
        }
    }

    private void queryAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("students", null, null, null, null, null, null);

        studentList.clear();
        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("student_id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            studentList.add(new Student(id, name, age));//进行数据的封装,list<Student>
        }
        cursor.close();
        db.close();
        adapter.notifyDataSetChanged();//通知适配器数据变化 填充数据
    }

    private void updateStudent() {
        String id = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (id.isEmpty()) {
            Toast.makeText(this, "⚠️ 请输入学号", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (!name.isEmpty()) values.put("name", name);
        if (!ageStr.isEmpty()) values.put("age", Integer.parseInt(ageStr));

        int rows = db.update("students", values, "student_id = ?", new String[]{id});
        db.close();

        if (rows > 0) {
            Toast.makeText(this, "✅ 更新成功", Toast.LENGTH_SHORT).show();
            clearInputs();
            queryAll();
        } else {
            Toast.makeText(this, "❌ 未找到该学号", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteStudent() {
        String id = etStudentId.getText().toString().trim();
        if (id.isEmpty()) {
            Toast.makeText(this, "⚠️ 请输入学号", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("students", "student_id = ?", new String[]{id});
        db.close();

        if (rows > 0) {
            Toast.makeText(this, "✅ 删除成功", Toast.LENGTH_SHORT).show();
            clearInputs();
            queryAll();
        } else {
            Toast.makeText(this, "❌ 未找到该学号", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteByPosition(Student s) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("students", "student_id = ?", new String[]{s.getStudentId()});
        db.close();

        if (rows > 0) {
            Toast.makeText(this, "✅ 长按删除：" + s.getName(), Toast.LENGTH_SHORT).show();
            clearInputs();
            queryAll();
        }
    }

    private void clearInputs() {
        etStudentId.setText("");
        etName.setText("");
        etAge.setText("");
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }

    private class StudentAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return studentList.size();
        }

        @Override
        public Object getItem(int position) {
            return studentList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_student, parent, false);
                holder = new ViewHolder();
                holder.tvId = convertView.findViewById(R.id.tv_item_id);
                holder.tvName = convertView.findViewById(R.id.tv_item_name);
                holder.tvAge = convertView.findViewById(R.id.tv_item_age);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            Student s = studentList.get(position);
            holder.tvId.setText(s.getStudentId());
            holder.tvName.setText(s.getName());
            holder.tvAge.setText(s.getAge() + "岁");

            return convertView;
        }
    }

    static class ViewHolder {
        android.widget.TextView tvId;
        android.widget.TextView tvName;
        android.widget.TextView tvAge;
    }

    public static class StudentDbHelper extends android.database.sqlite.SQLiteOpenHelper {

        private static final String DB_NAME = "student.db";
        private static final int DB_VERSION = 1;

        private static final String CREATE_TABLE =
                "CREATE TABLE IF NOT EXISTS students (" +
                        "student_id TEXT PRIMARY KEY," +
                        "name TEXT NOT NULL," +
                        "age INTEGER)";

        public StudentDbHelper(android.content.Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS students");
            onCreate(db);
        }
    }
}