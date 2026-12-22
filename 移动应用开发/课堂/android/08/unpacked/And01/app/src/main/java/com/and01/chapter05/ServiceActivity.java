package com.and01.chapter05;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

/**
 * 第五章案例：Service绑定通信演示
 *
 * 功能说明：
 * 1. 通过bindService绑定到DemoService
 * 2. 通过Binder获取Service实例
 * 3. 调用Service的公开方法获取数据
 * 4. 演示ServiceConnection回调
 */
public class ServiceActivity extends AppCompatActivity {

    private DemoService demoService; //获取后台服务实例，用于调用公开方法
    private boolean isBound = false;
    private TextView tvServiceInfo;
    private Button btnStartService, btnBindService, btnCallService;

    private final BroadcastReceiver taskReceiver = new BroadcastReceiver() {
         @Override
        public void onReceive(Context context, Intent intent) {
            if (DemoService.ACTION_TASK_FINISHED.equals(intent.getAction())) {
                String result = intent.getStringExtra(DemoService.EXTRA_RESULT);
                tvServiceInfo.setText("✅ " + result);
                Toast.makeText(ServiceActivity.this, "服务任务完成", Toast.LENGTH_SHORT).show();
            }
       }
    };

    /**
     * Service连接回调
     */
    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            DemoService.LocalBinder binder = (DemoService.LocalBinder) service;
            demoService = binder.getService();
            isBound = true;
            Toast.makeText(ServiceActivity.this, "✅ Service已绑定", Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            Toast.makeText(ServiceActivity.this, "❌ Service已断开", Toast.LENGTH_SHORT).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        tvServiceInfo = findViewById(R.id.tv_service_info);
        btnStartService = findViewById(R.id.btn_start_service);
        btnBindService = findViewById(R.id.btn_bind_service);
        btnCallService = findViewById(R.id.btn_call_service);

        IntentFilter filter = new IntentFilter(DemoService.ACTION_TASK_FINISHED);
        registerReceiver(taskReceiver, filter); // 注册广播接收器，监听DemoService发送的任务完成广播

        // 启动Service（Started方式）
        btnStartService.setOnClickListener(v -> {
            Intent intent = new Intent(this, DemoService.class); //类似Activity的启动
            intent.putExtra("action", "来自Activity的任务");
            startService(intent); //从当前的Activity调用startService方法启动服务
            Toast.makeText(this, "✅ Service已启动", Toast.LENGTH_SHORT).show();
        });

        // 绑定Service（Bound方式）
        btnBindService.setOnClickListener(v -> {
            if (!isBound) {
                Intent intent = new Intent(this, DemoService.class);
                bindService(intent, connection, BIND_AUTO_CREATE); //服务的生命周期与Activity相关 ，Activity销毁时服务也会被销毁
                Toast.makeText(this, "✅ Service已绑定", Toast.LENGTH_SHORT).show();
                btnBindService.setText("解绑Service");
            } else {
                unbindService(connection);
                isBound = false;
                btnBindService.setText("绑定Service");
                tvServiceInfo.setText("Service已解绑");
                Toast.makeText(this, "❌ Service已解绑", Toast.LENGTH_SHORT).show();
            }
        });

        // 调用Service方法
        btnCallService.setOnClickListener(v -> {
            if (isBound && demoService != null) {
                int number = demoService.getRandomNumber();
                String status = demoService.getStatus();
                tvServiceInfo.setText("📊 Service返回结果：\n"
                        + "随机数: " + number + "\n"
                        + "状态: " + status);
            } else {
                Toast.makeText(this, "⚠️ 请先绑定Service", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(taskReceiver);
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }
}