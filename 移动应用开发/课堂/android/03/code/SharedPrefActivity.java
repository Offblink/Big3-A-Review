package com.and01.chapter04;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第四章案例：SharedPreferences记住密码
 *
 * 功能说明：
 * 1. 演示SharedPreferences保存登录状态  :用于暂存小型的文件信息 可以被当前的项目中的其他组件进行访问
 * 2. 演示记住密码功能
 * 3. 自动回显上次保存的账号密码
 * 此时文件的保存 是以xml 文件的方式进行的
 *
 * 知识点：
 * - getSharedPreferences
 * - SharedPreferences.Editor
 * - putString/putBoolean/apply
 * - getString/getBoolean
 * - apply vs commit区别
 */
public class SharedPrefActivity extends AppCompatActivity {

    private static final String PREF_NAME = "login_pref"; //存放信息的文件名 login_pref.xml
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";

    private EditText etUsername, etPassword;
    private CheckBox cbRemember; //是否保存复选框
    private Button btnLogin;
    private SharedPreferences pref; // 用于存储登录状态的SharedPreferences文件 对象的调用方式

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shared_pref);

        // 获取SharedPreferences（私有模式） 读取和保存的模式分为私有模式和共享模式
        pref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        btnLogin = findViewById(R.id.btn_login);

        // 加载保存的数据
        loadSavedData(); //判断是否已经保存过文件 ,如果有,则回显到界面

        // 登录按钮
        btnLogin.setOnClickListener(v -> {//如果是第一次登录,则需要输入账号密码
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入账号和密码", Toast.LENGTH_SHORT).show();
                return;
            }

            // 模拟登录成功
            Toast.makeText(this, "登录成功！", Toast.LENGTH_SHORT).show();

            // 保存记住密码状态
            if (cbRemember.isChecked()) { //判断复选框是否被选中
                saveCredentials(username, password); //保存信息到指定的文件中
                Toast.makeText(this, "账号密码已保存", Toast.LENGTH_SHORT).show();
            } else {
                clearCredentials(); //清空share文件中的信息
            }
        });
    }

    /**
     * 保存账号密码到SharedPreferences
     */
    private void saveCredentials(String username, String password) {
        SharedPreferences.Editor editor = pref.edit(); //开启share文件的编辑模式,用于修改文件中的信息
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password);
        editor.putBoolean(KEY_REMEMBER, true);
        editor.apply(); // apply异步提交，不阻塞UI线程  提交修改到文件中
    }

    /**
     * 清除保存的账号密码
     */
    private void clearCredentials() {
        SharedPreferences.Editor editor = pref.edit();
        editor.clear();
        editor.apply();
    }

    /**
     * 加载保存的数据到界面
     */
    private void loadSavedData() {
        boolean isRemembered = pref.getBoolean(KEY_REMEMBER, false);
        if (isRemembered) {
            String username = pref.getString(KEY_USERNAME, "");
            String password = pref.getString(KEY_PASSWORD, ""); //获取已经保存的信息
            etUsername.setText(username);
            etPassword.setText(password);
            cbRemember.setChecked(true);
        }
    }
}
