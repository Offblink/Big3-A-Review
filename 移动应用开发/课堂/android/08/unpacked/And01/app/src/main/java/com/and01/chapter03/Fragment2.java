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
 * 第三章案例：第二个Fragment（动态切换演示）
 *
 * 与Fragment1对称，使用相同布局但不同颜色标识
 * 演示Fragment动态添加/替换/删除
 */
public class Fragment2 extends Fragment {

    private static final String ARG_MESSAGE = "message";
    private TextView tvMessage;

    public static Fragment2 newInstance(String message) {
        Fragment2 fragment = new Fragment2();
        Bundle args = new Bundle();
        args.putString(ARG_MESSAGE, message);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_demo, container, false);

        tvMessage = view.findViewById(R.id.fragment_tv_title);
        TextView tvDesc = view.findViewById(R.id.fragment_tv_content);

        tvMessage.setText("Fragment2");
        tvDesc.setText("这是第二个Fragment，演示Fragment替换操作\n\n"
                + "当前消息：" + (getArguments() != null
                ? getArguments().getString(ARG_MESSAGE, "") : ""));

        // 设置背景色标识
        view.setBackgroundColor(0x1AFF9800);

        return view;
    }
}
