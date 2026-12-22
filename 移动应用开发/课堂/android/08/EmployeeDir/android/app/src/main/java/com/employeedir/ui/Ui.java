package com.employeedir.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.employeedir.data.Api;
import com.google.android.material.snackbar.Snackbar;

/**
 * 一堆小工具：dp/sp、主题色解析、Snackbar、圆形头像加载。
 * 主题色一律从 ?attr 读，深色模式自动跟随。
 */
public final class Ui {

    public static final int ATTR_SURFACE = com.google.android.material.R.attr.colorSurface;
    public static final int ATTR_SURFACE_CONTAINER_LOW = com.google.android.material.R.attr.colorSurfaceContainerLow;
    public static final int ATTR_SURFACE_CONTAINER_HIGH = com.google.android.material.R.attr.colorSurfaceContainerHigh;
    public static final int ATTR_ON_SURFACE = com.google.android.material.R.attr.colorOnSurface;
    public static final int ATTR_ON_SURFACE_VARIANT = com.google.android.material.R.attr.colorOnSurfaceVariant;
    public static final int ATTR_OUTLINE_VARIANT = com.google.android.material.R.attr.colorOutlineVariant;
    public static final int ATTR_PRIMARY = androidx.appcompat.R.attr.colorPrimary;
    public static final int ATTR_PRIMARY_CONTAINER = com.google.android.material.R.attr.colorPrimaryContainer;
    public static final int ATTR_ON_PRIMARY_CONTAINER = com.google.android.material.R.attr.colorOnPrimaryContainer;

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static float sp(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().scaledDensity;
    }

    /** 解析主题属性（如 ?attr/colorSurface）为具体颜色 */
    public static int color(Context context, int attr) {
        TypedArray ta = context.obtainStyledAttributes(new int[]{attr});
        int value = ta.getColor(0, Color.BLACK);
        ta.recycle();
        return value;
    }

    public static void snackbar(View anchor, String message) {
        if (anchor == null) return;
        Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT).show();
    }

    /**
     * 圆形头像：无 avatarUrl → 直接清空，露出底下的姓氏首字；
     * 有 URL → Glide 圆裁，占位/失败都保持透明（同样露出首字）。
     */
    public static void loadAvatar(ImageView view, String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isEmpty()) {
            view.setImageDrawable(null);
            return;
        }
        ColorDrawable transparent = new ColorDrawable(Color.TRANSPARENT);
        Glide.with(view)
                .load(Api.absolute(avatarUrl))
                .placeholder(transparent)
                .error(transparent)
                .circleCrop()
                .into(view);
    }
}
