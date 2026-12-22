package com.and01.chapter05;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.and01.R;

/**
 * 第五章案例：自定义广播接收器
 *
 * 功能说明：
 * 1. 接收自定义广播（com.and01.CUSTOM_BROADCAST）
 * 2. 广播中包含消息数据
 * 3. 显示接收到的广播信息
 */
public class CustomBroadcastActivity extends AppCompatActivity {

    private TextView tvBroadcast;
    private CustomReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_broadcast);

        tvBroadcast = findViewById(R.id.tv_broadcast);//接受的信息显示区域
        Button btnSend = findViewById(R.id.btn_send_broadcast); //自身的广播的发送按钮
        Button btnGoBroadcast = findViewById(R.id.btn_go_broadcast);

        btnGoBroadcast.setOnClickListener(v -> {
            Intent intent = new Intent(this, BroadcastActivity.class);
            startActivity(intent);
        });

        btnSend.setOnClickListener(v -> {
            Intent intent = new Intent("com.and01.CUSTOM_BROADCAST");
            intent.putExtra("message", "自定义广播消息 - " + System.currentTimeMillis());
            sendBroadcast(intent);
            tvBroadcast.setText("📢 已发送广播\n\n消息中包含时间戳");
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        receiver = new CustomReceiver();
        IntentFilter filter = new IntentFilter("com.and01.CUSTOM_BROADCAST");
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (receiver != null) {
            unregisterReceiver(receiver);
        }
    }
    //自定义的接收类，用于接收自定义广播（com.and01.CUSTOM_BROADCAST）中的消息数据
    private class CustomReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String message = intent.getStringExtra("message");
            tvBroadcast.setText("✅ 收到自定义广播！\n\n消息内容：\n" + message);
        }
    }
}