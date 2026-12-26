package com.example.pixelblog.common.util;

/**
 * 文本统计工具：字数与阅读时长
 * <p>中文按字统计，英文 / 数字按词统计；阅读速度约 300 字/分钟</p>
 */
public final class TextStats {

    /** 阅读速度：每分钟约 300 字 */
    private static final int WORDS_PER_MINUTE = 300;

    private TextStats() {
    }

    public static int countWords(final String plainText) {
        if (plainText == null || plainText.isBlank()) {
            return 0;
        }
        int count = 0;
        boolean inWord = false;
        for (int i = 0; i < plainText.length(); i++) {
            final char c = plainText.charAt(i);
            if (isHan(c)) {
                count++;
                inWord = false;
            } else if (Character.isLetterOrDigit(c)) {
                if (!inWord) {
                    count++;
                    inWord = true;
                }
            } else {
                inWord = false;
            }
        }
        return count;
    }

    public static int readingMinutes(final int wordCount) {
        if (wordCount <= 0) {
            return 1;
        }
        return Math.max(1, (int) Math.ceil((double) wordCount / WORDS_PER_MINUTE));
    }

    private static boolean isHan(final char c) {
        return Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN;
    }
}
