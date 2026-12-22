package com.and01.chapter10;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.and01.R;

/**
 * 第十章案例：MVVM架构 - 登录模块
 *
 * 功能说明：
 * 1. 使用ViewModel管理UI数据
 * 2. LiveData观察登录状态变化
 * 3. 模拟网络请求（Repository模式）
 *
 * 知识点：
 * - ViewModel
 * - LiveData
 * - Repository模式
 * - 数据驱动UI
 */
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel loginViewModel;
    private EditText etUsername, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 获取ViewModel
        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        etUsername = findViewById(R.id.et_login_user);
        etPassword = findViewById(R.id.et_login_pwd);
        btnLogin = findViewById(R.id.btn_login_submit);

        // 观察登录状态
        loginViewModel.getLoginResult().observe(this, result -> {
            btnLogin.setEnabled(true);
            btnLogin.setText("登 录");

            if (result.isSuccess()) {
                Toast.makeText(this, "✅ 登录成功：" + result.getUser(),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "❌ " + result.getError(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // 登录按钮点击
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入账号和密码", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);
            btnLogin.setText("登录中...");
            loginViewModel.login(username, password);
        });
    }
}
