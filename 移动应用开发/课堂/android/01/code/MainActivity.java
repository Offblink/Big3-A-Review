package com.and01;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    /**
     * Activity主活动 也叫主界面 ,一个Activity只能有一个布局文件(放置在res/layout目录下),
     * 布局文件中可以包含多个View(组件),每个View都有一个id,用于在代码中引用. 从而实现一个界面的创建
     *
     * Activity是Android中的四大组件之一,用于显示用户界面和处理用户交互
     */

    //当Activity创建时,会调用onCreate方法,用于初始化Activity的布局  绑定一个layout的布局文件
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //调用父类的创建方法
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);//绑定布局文件

        //设置系统栏和内容区域的间距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}