package com.example.pixelblog.common.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextStatsTest {

    @Test
    void countWords_shouldCountHanCharsAndLatinWords() {
        assertThat(TextStats.countWords("你好世界")).isEqualTo(4);
        // Hello / world / 你 / 好
        assertThat(TextStats.countWords("Hello world 你好")).isEqualTo(4);
        assertThat(TextStats.countWords("  ")).isZero();
        assertThat(TextStats.countWords(null)).isZero();
    }

    @Test
    void readingMinutes_shouldBeAtLeastOneAndCeilBy300() {
        assertThat(TextStats.readingMinutes(0)).isEqualTo(1);
        assertThat(TextStats.readingMinutes(300)).isEqualTo(1);
        assertThat(TextStats.readingMinutes(301)).isEqualTo(2);
    }
}
