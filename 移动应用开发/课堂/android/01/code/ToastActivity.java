package com.and01.chapter01;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第一章案例：Toast提示框示例
 * 
 * 功能说明：
 * 1. 演示如何使用Toast显示简单提示信息
 * 2. 演示如何自定义Toast的显示时长
 * 3. 演示如何在按钮点击事件中使用Toast
 * 
 * 知识点：
 * - Toast的使用方法
 * - Button点击事件监听
 * - Activity的onCreate生命周期
 */
public class ToastActivity extends AppCompatActivity {

    // 定义TAG常量，用于日志输出
    private static final String TAG = "ToastActivity";

    // 声明按钮控件
    private Button btnShowToast;//一定和布局文件中的view的id一致

    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 调用父类的onCreate方法
        super.onCreate(savedInstanceState);
        
        // 加载布局文件
        setContentView(R.layout.activity_toast);



        // 初始化控件的内部方法
        initView();

        // 设置按钮点击事件
        setButtonClickListener();
    }

    /**
     * 初始化视图控件
     */
    private void initView() {
        // 通过findViewById获取按钮控件
        btnShowToast = findViewById(R.id.btn_show_toast); //findViewById一个常规的方法，用于获取布局文件中的控件,依赖于ID值
    }

    /**
     * 设置按钮点击事件监听器
     */
    private void setButtonClickListener() {
        // 设置按钮点击事件, 匿名内部类书写格式
        btnShowToast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 调用显示Toast的方法
                showToast();
                tvTitle = findViewById(R.id.tv_title);
                tvTitle.setText("点击后出现的提示信息  Hello啊");

            }
        });
    }

    /**
     * 显示Toast提示框
     * 
     * Toast.LENGTH_SHORT - 短时显示，约2秒
     * Toast.LENGTH_LONG  - 长时显示，约3.5秒
     */
    private void showToast() {
        // 创建并显示Toast
        Toast.makeText(
            this,                    // Context上下文
            "这是一个Toast提示框！",   // 显示的文本内容
            Toast.LENGTH_SHORT       // 显示时长
        ).show();
    }
}