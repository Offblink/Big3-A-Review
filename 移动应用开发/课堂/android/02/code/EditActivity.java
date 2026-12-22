package com.and01.chapter02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第二章案例：数据编辑页面（发送回传数据）
 *
 * 功能说明：
 * 1. 接收DataReturnActivity传递的当前数据
 * 2. 在输入框中回显当前数据供用户修改
 * 3. 保存时进行数据校验（非空、范围检查）
 * 4. 校验通过后将数据通过Intent返回给上一个Activity
 *
 * 知识点：
 * - Intent接收参数（getStringExtra/getIntExtra）
 * - setResult返回数据给上一个Activity
 * - RESULT_OK / RESULT_CANCELED
 * - finish()关闭当前Activity
 * - 输入数据的校验逻辑
 */
public class EditActivity extends AppCompatActivity {

    private EditText etName, etAge;
    private Button btnSave, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        // 获取传递过来的当前数据
        Intent intent = getIntent();
        String currentName = intent.getStringExtra("current_name");
        int currentAge = intent.getIntExtra("current_age", 0);

        // 初始化控件
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);

        // 回显当前数据
        if (currentName != null) {
            etName.setText(currentName);
        }
        etAge.setText(String.valueOf(currentAge));

        // 保存按钮点击事件
        btnSave.setOnClickListener(v -> {
            // 读取输入
            String name = etName.getText().toString().trim();
            String ageStr = etAge.getText().toString().trim();

            // === 数据校验 ===

            // 校验姓名
            if (name.isEmpty()) {
                Toast.makeText(this, "⚠️ 请输入姓名", Toast.LENGTH_SHORT).show();
                etName.requestFocus();
                return;
            }

            // 校验年龄
            if (ageStr.isEmpty()) {
                Toast.makeText(this, "⚠️ 请输入年龄", Toast.LENGTH_SHORT).show();
                etAge.requestFocus();
                return;
            }

            int age;
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "⚠️ 年龄必须是数字", Toast.LENGTH_SHORT).show();
                etAge.requestFocus();
                return;
            }

            if (age < 0 || age > 150) {
                Toast.makeText(this, "⚠️ 请输入有效年龄（0~150）", Toast.LENGTH_SHORT).show();
                etAge.requestFocus();
                return;
            }

            // 校验通过，返回数据给上一个Activity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("name", name);
            resultIntent.putExtra("age", age);
            setResult(RESULT_OK, resultIntent); // 传递数据给上一个Activity ,记录一个RESULT_OK的结果码

            Toast.makeText(this, "✅ 保存成功！", Toast.LENGTH_SHORT).show();
            finish(); // 关闭当前Activity，返回上一个Activity
        });

        // 取消按钮点击事件
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish(); // 直接返回，不传递数据
        });
    }
}
