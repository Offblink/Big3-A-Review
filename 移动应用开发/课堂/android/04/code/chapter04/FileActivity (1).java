package com.and01.chapter04;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 第四章案例：文件存储（内部存储）
 *
 * 功能说明：
 * 1. 演示使用 FileOutputStream 写入文件
 * 2. 演示使用 FileInputStream 读取文件
 * 3. 演示 EditText / RadioGroup / CheckBox / Spinner 的数据收集
 *
 * 知识点：
 * - FileOutputStream / FileInputStream
 * - openFileOutput / openFileInput
 * - BufferedReader / InputStreamReader
 * - 文件读写异常处理
 */
public class FileActivity extends AppCompatActivity {

    private static final String FILE_NAME = "user_info.txt";

    private EditText etName, etAge;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private CheckBox cbRead, cbMusic, cbSport, cbTravel;
    private Spinner spCity;
    private Button btnSubmit, btnReadFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file);

        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        rgGender = findViewById(R.id.rg_gender);
        rbMale = findViewById(R.id.rb_male);
        rbFemale = findViewById(R.id.rb_female);
        cbRead = findViewById(R.id.cb_read);
        cbMusic = findViewById(R.id.cb_music);
        cbSport = findViewById(R.id.cb_sport);
        cbTravel = findViewById(R.id.cb_travel);
        spCity = findViewById(R.id.sp_city);
        btnSubmit = findViewById(R.id.btn_submit);
        btnReadFile = findViewById(R.id.btn_read_file);

        String[] cities = {"北京", "上海", "广州", "深圳", "成都", "杭州", "西安"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, cities);
        spCity.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> saveToFile());

        btnReadFile.setOnClickListener(v -> readFromFile());
    }

    private void saveToFile() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String gender = rbMale.isChecked() ? "男" : (rbFemale.isChecked() ? "女" : "未选择");

        StringBuilder hobbies = new StringBuilder();
        if (cbRead.isChecked()) hobbies.append("阅读 ");
        if (cbMusic.isChecked()) hobbies.append("音乐 ");
        if (cbSport.isChecked()) hobbies.append("运动 ");
        if (cbTravel.isChecked()) hobbies.append("旅行 ");
        String hobbyStr = hobbies.toString().trim();
        if (hobbyStr.isEmpty()) hobbyStr = "无";

        String city = (String) spCity.getSelectedItem();

        if (name.isEmpty()) {
            Toast.makeText(this, "请输入姓名", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder content = new StringBuilder();
        content.append("姓名：").append(name).append("\n");
        content.append("年龄：").append(age.isEmpty() ? "未填写" : age).append("\n");
        content.append("性别：").append(gender).append("\n");
        content.append("爱好：").append(hobbyStr).append("\n");
        content.append("城市：").append(city);

        FileOutputStream fos = null;
        try {
            fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            fos.write(content.toString().getBytes());
            fos.flush();
            Toast.makeText(this, "保存成功！", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (fos != null) {
                try { fos.close(); } catch (IOException ignored) {}
            }
        }
    }

    private void readFromFile() {
        FileInputStream fis = null;
        BufferedReader reader = null;
        try {
            fis = openFileInput(FILE_NAME);
            reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            String content = sb.toString();
            if (content.trim().isEmpty()) {
                Toast.makeText(this, "文件为空，请先提交数据", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, content, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "读取失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
            if (fis != null) {
                try { fis.close(); } catch (IOException ignored) {}
            }
        }
    }
}