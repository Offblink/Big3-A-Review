package com.and01.chapter07;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;
import com.bumptech.glide.Glide;
public class GlideActivity extends AppCompatActivity {

    private ImageView ivImage;
    private Button btnLoad;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_glide);

        ivImage = findViewById(R.id.iv_glide_image);
        btnLoad = findViewById(R.id.btn_load_image);

        // 页面左上角"← 返回"：直接关掉本页，回到 HttpUrlActivity
        // （系统返回键 / 手势返回效果一样，这只是个看得见的入口）
        findViewById(R.id.btn_glide_back).setOnClickListener(v -> finish());

        // 这是一个请求随机返回图片的URL
        btnLoad.setOnClickListener(v -> {
            String imageUrl = "https://picsum.photos/400/300?random="
                    + System.currentTimeMillis();
            loadWithGlide(imageUrl);
        });
    }

    private void loadWithGlide(String url) {
        Glide.with(this)
                .load(url)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_delete)
                .circleCrop() // 圆形剪裁
                .into(ivImage);
    }
}