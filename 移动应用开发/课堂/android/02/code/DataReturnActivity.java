package com.and01.chapter02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第二章案例：数据回传演示（接收方）
 *
 * 功能说明：
 * 1. 显示当前个人信息（姓名和年龄）
 * 2. 点击"编辑"按钮跳转到EditActivity进行修改
 * 3. 使用新版ActivityResultLauncher接收返回的数据
 * 4. EditActivity保存后自动更新显示
 *
 * 知识点：
 * - ActivityResultLauncher注册
 * - ActivityResultContracts.StartActivityForResult
 * - registerForActivityResult
 * - startActivity传递当前数据
 * - setResult与RESULT_OK
 * - Intent传递数据和接收返回数据
 */
public class DataReturnActivity extends AppCompatActivity {

    // 当前数据
    private String currentName = "张三";
    private int currentAge = 20;

    private TextView tvName, tvAge;
    private Button btnEdit;

    /**
     * 注册ActivityResultLauncher用于接收编辑页面返回的数据
     * 这是Android新版API，替代旧版的startActivityForResult
     */
    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        // 检查返回结果是否成功
                        if (result.getResultCode() == RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                // 读取返回的数据
                                String name = data.getStringExtra("name");
                                int age = data.getIntExtra("age", 0);

                                // 更新本地数据
                                currentName = name;
                                currentAge = age;

                                // 更新界面显示
                                tvName.setText("姓名：" + name);
                                tvAge.setText("年龄：" + age + "岁");

                                Toast.makeText(this, "✅ 信息已更新！", Toast.LENGTH_SHORT).show();
                            }
                        } else if (result.getResultCode() == RESULT_CANCELED) {
                            Toast.makeText(this, "❌ 编辑已取消", Toast.LENGTH_SHORT).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_return);

        // 初始化控件
        tvName = findViewById(R.id.tv_name);
        tvAge = findViewById(R.id.tv_age);
        btnEdit = findViewById(R.id.btn_edit);

        // 显示初始数据
        refreshDisplay();

        // 编辑按钮点击
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DataReturnActivity.this, EditActivity.class);

            // 传递当前数据，让编辑页面回显
            intent.putExtra("current_name", currentName);
            intent.putExtra("current_age", currentAge);

            // 启动编辑页面，等待返回结果
            editLauncher.launch(intent);
        });
    }

    /**
     * 刷新界面显示
     */
    private void refreshDisplay() {
        tvName.setText("姓名：" + currentName);
        tvAge.setText("年龄：" + currentAge + "岁");
    }
}
