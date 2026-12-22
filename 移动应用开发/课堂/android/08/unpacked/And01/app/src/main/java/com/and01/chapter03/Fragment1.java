package com.and01.chapter03;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.and01.R;

/**
 * 第三章案例：基础Fragment示例
 *
 * 功能说明：
 * 1. 演示Fragment的标准创建方式
 * 2. 演示onCreateView布局加载
 * 3. 演示Bundle参数传递（setArguments）
 *
 * 知识点：
 * - Fragment生命周期
 * - onCreateView/onViewCreated
 * - setArguments/getArguments
 * - Fragment布局加载
 *
 * 创建方式：
 *   Fragment1 fragment = new Fragment1();
 *   // 设置参数
 *   Bundle args = new Bundle();
 *   args.putString("key", "value");
 *   fragment.setArguments(args);
 */
public class Fragment1 extends Fragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_CONTENT = "content";

    private TextView tvTitle, tvContent;

    /**
     * 创建Fragment实例并传参的工厂方法（推荐用法）
     */
    public static Fragment1 newInstance(String title, String content) {
        Fragment1 fragment = new Fragment1(); //构建Fragment实例 显示的组件
        Bundle args = new Bundle(); //创建Bundle对象，用于传递参数
        args.putString(ARG_TITLE, title);
        args.putString(ARG_CONTENT, content);
        fragment.setArguments(args); //将参数设置到Fragment实例中
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 在onCreate中获取参数，确保配置变化后参数不丢失
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // 加载Fragment布局  ,定义显示何种组件
        View view = inflater.inflate(R.layout.fragment_demo, container, false);

        tvTitle = view.findViewById(R.id.fragment_tv_title);
        tvContent = view.findViewById(R.id.fragment_tv_content);
        //如果希望出现 其他的组件 在此处进行 定义和声明
        //例如：Button btn = view.findViewById(R.id.fragment_btn_click);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 获取参数并更新UI  ,显示的组件的内容
        Bundle args = getArguments();//获取Fragment实例中的参数 与Activity进行交互
        if (args != null) {
            String title = args.getString(ARG_TITLE, "默认标题");
            String content = args.getString(ARG_CONTENT, "默认内容");
            tvTitle.setText(title);
            tvContent.setText(content);
        }
    }

    /**
     * 更新Fragment内容的公开方法
     * 可由Activity直接调用更新UI
     */
    public void updateContent(String title, String content) { //更新fragment的显示的信息
        if (tvTitle != null && tvContent != null) {
            tvTitle.setText(title);
            tvContent.setText(content);
        }
    }
}
