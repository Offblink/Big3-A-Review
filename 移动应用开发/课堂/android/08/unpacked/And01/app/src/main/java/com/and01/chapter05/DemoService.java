package com.and01.chapter05;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import java.util.Random;

/**
 * 第五章案例：可绑定通信的后台服务
 *
 * 功能说明：
 * 1. 实现Started Service（startService启动）
 * 2. 实现Bound Service（bindService绑定）
 * 3. 通过Binder返回Service实例给Activity
 * 4. 演示Service生命周期对比
 *
 * 知识点：
 * - Service的onCreate/onStartCommand/onBind/onDestroy
 * - Binder内部类
 * - IBinder接口
 * - 前台进程优先级
 */
public class DemoService extends Service {

    private static final String TAG = "DemoService";
    private final IBinder binder = new LocalBinder(); //Binder实例 ，用于返回Service实例给绑定的Activity
    private Random random = new Random();

    /**
     * Binder内部类，返回Service实例给绑定的Activity
     * Activity可通过此Binder调用Service的公开方法
     */
    public class LocalBinder extends Binder {
        public DemoService getService() {
            return DemoService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Service被创建");
    }

    public static final String ACTION_TASK_FINISHED = "com.and01.chapter05.TASK_FINISHED";
    public static final String EXTRA_RESULT = "task_result";

    /**
     * startService方式启动时调用
     * START_STICKY: Service被杀后自动重启
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: Service开始工作，startId=" + startId);

        String action = intent != null ? intent.getStringExtra("action") : "默认任务";
        Log.d(TAG, "收到任务: " + action);

        new Thread(() -> {
            Log.d(TAG, "后台任务开始: " + action);
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            String result = "后台任务完成：" + action;
            Log.d(TAG, result);

            Intent broadcastIntent = new Intent(ACTION_TASK_FINISHED);
            broadcastIntent.putExtra(EXTRA_RESULT, result);
            broadcastIntent.setPackage(getPackageName());
            sendBroadcast(broadcastIntent);

            stopSelf();
        }).start();

        return START_STICKY;
    }

    /**
     * bindService方式绑定时调用
     * 返回Binder给Activity
     */
    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "onBind: Service被绑定");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "onUnbind: Service解绑");
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Service被销毁");
    }

    // ================ Activity可以调用的公开方法 ================

    /** 获取随机数 */
    public int getRandomNumber() {
        return random.nextInt(100);
    }

    /** 获取任务执行状态 */
    public String getStatus() {
        return "Service运行中...";
    }
}