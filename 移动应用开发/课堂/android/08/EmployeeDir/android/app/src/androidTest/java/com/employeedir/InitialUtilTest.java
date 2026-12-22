package com.employeedir;

import static org.junit.Assert.assertEquals;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.employeedir.data.InitialUtil;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * 分组字母派生的设备端测试（必须在设备上跑：依赖 android.icu.text.Transliterator）。
 *
 * 来历：Han-Latin 音译输出带声调（"ān"），早期实现直接扫 ASCII 会跳过 'ā' 取到后面的辅音，
 * "安然" 被判成 N —— 这条测试钉住的就是「先剥音标、再取首字母」。
 */
@RunWith(AndroidJUnit4.class)
public class InitialUtilTest {

    @Test
    public void chineseSurnamesUsePinyinInitial() {
        assertEquals('Z', InitialUtil.of("张三"));
        assertEquals('A', InitialUtil.of("安然"));
        assertEquals('C', InitialUtil.of("陈晓"));
        assertEquals('X', InitialUtil.of("徐磊"));
        assertEquals('M', InitialUtil.of("马超"));
    }

    @Test
    public void latinNamesUppercaseFirstLetter() {
        assertEquals('T', InitialUtil.of("Tom"));
        assertEquals('Z', InitialUtil.of("zhang"));
    }

    @Test
    public void nonLetterFallsBackToHash() {
        assertEquals('#', InitialUtil.of("3M"));
        assertEquals('#', InitialUtil.of(""));
        assertEquals('#', InitialUtil.of(null));
    }
}
