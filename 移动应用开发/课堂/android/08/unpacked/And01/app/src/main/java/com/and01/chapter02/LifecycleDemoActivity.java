package com.and01.chapter02;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第二章案例：Activity生命周期观察器
 *
 * 功能说明：
 * 1. 演示Activity完整的生命周期方法
 * 2. 在每个生命周期方法中输出Log日志
 * 3. 在界面上实时显示生命周期调用信息
 * 4. 包含状态保存与恢复演示（屏幕旋转时数据不丢失）
 * 5. 点击按钮跳转到SecondActivity，观察生命周期变化
 *
 * 测试操作：
 * - 首次打开：onCreate → onStart → onResume
 * - 按Home键：onPause → onStop
 * - 从桌面返回：onRestart → onStart → onResume
 * - 跳转新Activity：onPause → onStop
 * - 按返回键返回：onRestart → onStart → onResume
 * - 再次按返回键：onPause → onStop → onDestroy
 * - 旋转屏幕：onPause → onStop → onDestroy → onCreate → onStart → onResume
 *
 * 知识点：
 * - Activity 7个生命周期方法
 * - Log日志使用
 * - Intent显式跳转
 * - saveInstanceState状态保存
 * - 屏幕旋转配置变更
 */
public class LifecycleDemoActivity extends AppCompatActivity {

    private static final String TAG = "LifecycleDemo";
    private TextView tvLog;
    private StringBuilder logBuilder = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lifecycle_demo);

        addLog("========================================");
        addLog("onCreate: Activity被创建");
        addLog("========================================");

        // 初始化控件
        tvLog = findViewById(R.id.tv_log);
        Button btnNext = findViewById(R.id.btn_next); //调用一个新的Activity
        Button btnFinish = findViewById(R.id.btn_finish); //关闭当前Activity

        // 跳转到SecondActivity
        btnNext.setOnClickListener(v -> {
            addLog("--- 点击跳转按钮 ---");
            Intent intent = new Intent(LifecycleDemoActivity.this, SecondActivity.class);
            /*
            Intent 传递数据的纽带,同时也可以传递数据到目标Activity Intent是一个类似MAP的数据结构
             */
            intent.putExtra("message", "来自LifecycleDemoActivity的消息");
            startActivity(intent);//启动目标Activity
        });

        // 销毁当前Activity
        btnFinish.setOnClickListener(v -> {
            addLog("--- 点击关闭按钮 ---");
            finish();
        });

        // 恢复保存的状态（屏幕旋转等配置变化）
        if (savedInstanceState != null) {
            String savedLog = savedInstanceState.getString("log");
            if (savedLog != null) {
                logBuilder = new StringBuilder(savedLog);
                tvLog.setText(logBuilder.toString());
            }
            addLog("onCreate: 已恢复保存的状态（屏幕旋转回来了）");
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        addLog("onStart: Activity变为可见（用户可以看到界面）");
    }

    @Override
    protected void onResume() {
        super.onResume();
        addLog("onResume: Activity获得焦点（用户可以操作界面）");
        addLog("----------------------------------------");
    }

    @Override
    protected void onPause() {
        super.onPause();
        addLog("----------------------------------------");
        addLog("onPause: Activity失去焦点（进入后台或跳转）");
    }

    @Override
    protected void onStop() {
        super.onStop();
        addLog("onStop: Activity完全不可见（被覆盖或回到桌面）");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        addLog("onDestroy: Activity被销毁（资源释放）");
        addLog("========================================");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        addLog("onRestart: Activity重新启动（从后台回到前台）");
    }

    /**
     * 保存Activity状态（屏幕旋转时调用）
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("log", logBuilder.toString());
        addLog("onSaveInstanceState: 状态已保存（应对配置变更）");
    }

    /**
     * 添加日志到Logcat和界面显示
     */
    private void addLog(String message) {
        Log.d(TAG, message);
        logBuilder.append(message).append("\n\n");
        if (tvLog != null) {
            tvLog.setText(logBuilder.toString());
        }
    }
}
