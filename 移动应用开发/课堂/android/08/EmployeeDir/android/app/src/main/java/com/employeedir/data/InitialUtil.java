package com.employeedir.data;

import android.icu.text.Transliterator;

import java.text.Normalizer;

/**
 * 姓名 → 分组字母。
 *
 * 规则（顺序）：
 * 1. 首字符是拉丁字母 → 大写（"Tom" → T）；
 * 2. 汉字 → 用系统 ICU 的 "Han-Latin" 音译拿拼音首字母（"张三" → zhāng → Z）；
 *    android.icu 在 API 24+ 提供，取不到（老系统/音译失败）时退到第 3 步；
 * 3. 其余（数字/符号/空）→ '#'。
 *
 * 注意：这只是「新增/改名时」的客户端派生；已有员工的 initial 来自数据库。
 */
public final class InitialUtil {

    private InitialUtil() {
    }
    public static char of(String name) {
        if (name == null) return '#';
        String n = name.trim();
        if (n.isEmpty()) return '#';

        char c = n.charAt(0);
        if (c >= 'a' && c <= 'z') return Character.toUpperCase(c);
        if (c >= 'A' && c <= 'Z') return c;

        char pinyin = pinyinInitial(String.valueOf(c));
        return pinyin != 0 ? pinyin : '#';
    }

    /**
     * 单字 → 拼音首字母；失败返回 0。
     *
     * 坑：Han-Latin 的输出带声调（"ān"、"zhāng"），'ā' 不是 a-z，直接扫 ASCII 会把
     * 首字母漏掉、取到后面的辅音（"安然" 曾被判成 N）。必须先剥掉组合音标再取首字母。
     */
    private static char pinyinInitial(String han) {
        try {
            Transliterator transliterator = Transliterator.getInstance("Han-Latin");
            String latin = transliterator.transliterate(han);
            latin = Normalizer.normalize(latin, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
            for (int i = 0; i < latin.length(); i++) {
                char ch = Character.toLowerCase(latin.charAt(i));
                if (ch >= 'a' && ch <= 'z') return Character.toUpperCase(ch);
            }
        } catch (Throwable ignored) {
            // 部分 ROM 没有 Han-Latin，忽略；调用方退到 '#'
        }
        return 0;
    }
}
