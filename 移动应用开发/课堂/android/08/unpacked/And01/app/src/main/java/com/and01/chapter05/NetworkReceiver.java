package com.and01.chapter05;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * 第五章案例：网络状态监听广播接收器
 *
 * 功能说明：
 * 1. 监听系统网络状态变化广播
 * 2. 在onReceive中检测当前网络连接状态
 * 3. 配合Activity动态注册使用
 *
 * 知识点：
 * - BroadcastReceiver生命周期
 * - onReceive方法（10秒限制）
 * - ConnectivityManager使用
 * - IntentFilter动态注册
 *
 * 注：Android 7.0+ 部分隐式广播需要动态注册
 */
public class NetworkReceiver extends BroadcastReceiver { //检测网络状态变化

    public static final String ACTION = "android.net.conn.CONNECTIVITY_CHANGE"; //系统内部的广播Action

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null
                && intent.getAction().equals(ACTION)) {

            // 检测网络连接状态
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);

            android.net.NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

            if (isConnected) {
                int type = activeNetwork.getType();
                String typeName = (type == android.net.ConnectivityManager.TYPE_WIFI)
                        ? "WiFi" : "移动数据";
                Toast.makeText(context, "🌐 网络已连接（" + typeName + "）",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "⚠️ 网络已断开", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
