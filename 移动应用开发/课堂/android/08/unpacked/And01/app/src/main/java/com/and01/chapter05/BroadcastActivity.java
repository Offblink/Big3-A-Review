package com.and01.chapter05;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第五章案例：广播动态注册演示
 *
 * 功能说明：
 * 1. 演示动态注册和注销BroadcastReceiver
 * 2. 监听网络状态变化
 * 3. 显示当前网络连接信息
 *
 * 知识点：
 * - registerReceiver/动态注册
 * - IntentFilter指定广播Action
 * - unregisterReceiver（必须在onDestroy中注销）
 * - Activity生命周期绑定
 */

/*
* BroadcastActivity 为模版 : 创建多个广播的按钮
* CustomBroadcastActivity 作为接收端的模板
* 实现的内容
*  一隐式广播
* 1. 点击发送按钮后，发送自定义广播（com.and01.CUSTOM_BROADCAST / 多写一个广播Action）
* 2. 点击跳转按钮后，启动进入到不同的接收端，用于接受自定义广播
* 3. CustomBroadcastActivity 接收并显示自定义广播中的消息数据

* 二.创建一个显示的广播
* <!-- AndroidManifest.xml -->
        <receiver
             android:name=".MyStaticReceiver" //指定的接收类
            android:exported="true">
        <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
        </intent-filter>
    </receiver>
* */



public class BroadcastActivity extends AppCompatActivity {

    private NetworkReceiver networkReceiver; //接受网络状态变化广播

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcast);

        Button btnSendCustom = findViewById(R.id.btn_send_custom); //自定义的发送广播的按钮
        Button btnGoCustom = findViewById(R.id.btn_go_custom); //跳转到接受广播的按钮

        btnGoCustom.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomBroadcastActivity.class); //启动另一个Activity，用于接受自定义广播
            startActivity(intent);
        });

        // 发送自定义广播（5秒延迟，确保接收方已就绪）
        btnSendCustom.setOnClickListener(v -> { //点击发送按钮后，发送自定义广播
            Handler handler = new Handler(Looper.getMainLooper());
            for (int i = 5; i >= 1; i--) {
                final int count = i;
                handler.postDelayed(() -> Toast.makeText(BroadcastActivity.this,
                        "倒计时：" + count + " 秒后发送广播", Toast.LENGTH_SHORT).show(),
                        (5 - i) * 1000L);
            } //延迟5秒发送广播
            handler.postDelayed(() -> {
                Intent intent = new Intent("com.and01.CUSTOM_BROADCAST");//起了一个隐式广播的名字,自定义的广播名称
                intent.putExtra("message", "这是自定义广播消息（延迟5秒发送）");
                sendBroadcast(intent);
                Toast.makeText(BroadcastActivity.this, "✅ 广播已发送！", Toast.LENGTH_SHORT).show();
            }, 5000L);
        });
    }

    @Override
    protected void onStart() { //创建页面之后，动态注册广播接收器（Activity可见时监听）网络状态变化广播 ,等待按钮的触发
        super.onStart();
        // 动态注册广播接收器（Activity可见时监听）
        networkReceiver = new NetworkReceiver();
        IntentFilter filter = new IntentFilter(NetworkReceiver.ACTION);
        registerReceiver(networkReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 必须注销广播，避免内存泄漏
        if (networkReceiver != null) {
            unregisterReceiver(networkReceiver);
            networkReceiver = null;
        }
    }
}