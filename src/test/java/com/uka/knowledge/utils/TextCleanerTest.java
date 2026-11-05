package com.uka.knowledge.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link TextCleaner} 的回归测试：噪声要压掉，结构要留下。
 * BOM 与不换行空格用常量拼进用例，直接贴进源码不可见。
 *
 * @author uka
 * @version 1.0
 */
class TextCleanerTest {

    @Test
    @DisplayName("空值、空串与纯空白都归一成空串")
    void null与空白应归一() {
        assertThat(TextCleaner.clean(null)).isEmpty();
        assertThat(TextCleaner.clean("")).isEmpty();
        assertThat(TextCleaner.clean("   \t\n  ")).isEmpty();
    }

    @Test
    @DisplayName("行内多空格与制表符压成一个空格")
    void 行内空白应被压缩() {
        assertThat(TextCleaner.clean("知识\t\t图谱   构建")).isEqualTo("知识 图谱 构建");
        assertThat(TextCleaner.clean("a b")).isEqualTo("a b");
    }

    @Test
    @DisplayName("CRLF 与孤立 CR 都归一成 LF")
    void 换行符应统一() {
        assertThat(TextCleaner.clean("第一行\r\n第二行\r第三行")).isEqualTo("第一行\n第二行\n第三行");
    }

    @Test
    @DisplayName("连续空行最多保留一个，行尾空白删除")
    void 空行与行尾空白应被收拾() {
        assertThat(TextCleaner.clean("段落一\n\n\n\n段落二   \n段落三")).isEqualTo("段落一\n\n段落二\n段落三");
    }

    @Test
    @DisplayName("首尾空行删除，但行首缩进保留（代码块靠它）")
    void 缩进应保留而首尾空行应删除() {
        assertThat(TextCleaner.clean("\n\n  def f():\n    return 1\n\n")).isEqualTo("  def f():\n    return 1");
    }

    @Test
    @DisplayName("BOM 与不换行空格也要清掉")
    void 特殊空白字符应被处理() {
        assertThat(TextCleaner.clean("﻿你好  世界")).isEqualTo("你好 世界");
        assertThat(TextCleaner.clean("只有行尾空白   ")).isEqualTo("只有行尾空白");
    }
}
