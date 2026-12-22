package com.and01.chapter03;

import android.os.Bundle; // 导入Bundle类，用于在Activity的生命周期方法中传递数据
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity; // 导入AppCompatActivity，AndroidX提供的兼容性Activity基类
import androidx.fragment.app.Fragment; // 导入Fragment基类，所有自定义Fragment都继承自它
import androidx.fragment.app.FragmentManager; // 导入FragmentManager，负责管理Activity中的Fragment
import androidx.fragment.app.FragmentTransaction; // 导入FragmentTransaction，用于执行Fragment的添加、替换、移除等事务操作

import com.and01.R; // 导入R资源类，用于引用布局文件、字符串等资源ID

/**
 * 第三章案例：Fragment动态切换演示
 *
 * 功能说明：
 * 1. 使用FragmentManager动态添加Fragment
 * 2. 演示replace/remove/add操作
 * 3. 演示Fragment回退栈（addToBackStack）
 *
 * 知识点：
 * - FragmentManager获取
 * - FragmentTransaction使用
 * - replace/add/remove方法
 * - addToBackStack回退栈
 * - Fragment生命周期变化观察
 */
public class FragmentDemoActivity extends AppCompatActivity { // 定义主Activity，继承AppCompatActivity以支持兼容特性

    private FragmentManager fragmentManager; // 声明FragmentManager成员变量，用于管理当前Activity中的所有Fragment
    private Fragment currentFragment; // 声明当前显示的Fragment引用，便于后续进行移除等操作

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragment_demo); //绑定布局文件，设置当前Activity的视图内容

        fragmentManager = getSupportFragmentManager(); // 通过getSupportFragmentManager获取FragmentManager实例（AndroidX兼容库方式）

        Button btnShowF1 = findViewById(R.id.btn_fragment1);
        Button btnShowF2 = findViewById(R.id.btn_fragment2);
        Button btnRemove = findViewById(R.id.btn_remove_fragment);

        // 显示Fragment1
        btnShowF1.setOnClickListener(v -> // 给按钮设置点击监听器，使用Lambda表达式简化写法
                replaceFragment(Fragment1.newInstance(null, null)));
        // 调用replaceFragment方法，并通过静态工厂方法创建Fragment1实例，传入两个参数

        // 显示Fragment2
        btnShowF2.setOnClickListener(v ->
                replaceFragment(Fragment2.newInstance("从Activity传递的消息")));
        // 调用replaceFragment方法，通过静态工厂方法创建Fragment2实例，传入一个参数

        // 移除当前Fragment
        btnRemove.setOnClickListener(v -> {
            if (currentFragment != null) { // 先判断当前是否存在已显示的Fragment，避免空指针异常
                FragmentTransaction transaction = fragmentManager.beginTransaction(); // 开启一个Fragment事务，事务内的操作可批量提交
                transaction.remove(currentFragment); // 调用remove方法将当前Fragment从容器中移除
                transaction.commit(); // 提交事务，使remove操作立即生效
                currentFragment = null; // 将引用置空，表示当前没有显示的Fragment
            }
        });

        // 默认显示Fragment1
        if (savedInstanceState == null) { // 判断savedInstanceState是否为null，为null说明Activity是第一次创建（非屏幕旋转等重建场景）
            replaceFragment(Fragment1.newInstance("Fragment1", "默认加载的第一个Fragment")); // 首次启动时默认加载Fragment1
        }
    }

    /**
     * 替换Fragment，带回退栈
     */
    private void replaceFragment(Fragment fragment) { // 私有辅助方法，参数为要显示的Fragment实例，内部封装了replace+addToBackStack+commit的标准流程
        FragmentTransaction transaction = fragmentManager.beginTransaction(); // 开启一个新的Fragment事务
        transaction.replace(R.id.fragment_container, fragment); // 使用replace将fragment_container容器中的内容替换为目标Fragment，等价于先remove再add

        // 添加到回退栈，用户可按返回键回到上一个Fragment
        transaction.addToBackStack(null); // 将本次replace操作加入回退栈，参数name为null表示不指定标识名，按返回键会回退到上一个Fragment状态

        transaction.commit(); // 提交事务，异步执行replace操作
        currentFragment = fragment; // 更新当前Fragment引用，保持与界面显示同步
    }
}