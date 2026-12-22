package com.and01.chapter02;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第二章案例：第二个Activity（生命周期观察的目标页面）
 *
 * 功能说明：
 * 1. 展示从LifecycleDemoActivity传递过来的消息
 * 2. 同样打印生命周期日志，对比两个Activity的调用顺序
 * 3. 点击按钮可以返回上一个Activity
 *
 * 知识点：
 * - Intent接收数据
 * - getIntent()方法
 * - getStringExtra()获取传递数据
 * - Activity生命周期对比观察
 * - finish()关闭当前Activity
 */
public class SecondActivity extends AppCompatActivity {

    private static final String TAG = "SecondActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        Log.d(TAG, "========================================");
        Log.d(TAG, "onCreate: SecondActivity被创建");
        Log.d(TAG, "========================================");

        // 接收从LifecycleDemoActivity传递的数据
        Intent intent = getIntent(); //获取已存在的INtent对象
        String message = intent.getStringExtra("message");

        // 显示接收到的消息
        TextView tvMessage = findViewById(R.id.tv_message);
        tvMessage.setText("接收到的消息：\n" + message + "\n\n（查看Logcat观察生命周期顺序）");

        // 返回按钮
        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> {
            Log.d(TAG, "--- 点击返回按钮 ---");
            finish(); // 关闭当前Activity，返回上一个
        });

        Log.d(TAG, "onCreate: 接收到消息 - " + message);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: SecondActivity变为可见");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: SecondActivity获得焦点，可交互");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: SecondActivity失去焦点");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: SecondActivity完全不可见");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: SecondActivity被销毁");
        Log.d(TAG, "========================================");
    }
}
