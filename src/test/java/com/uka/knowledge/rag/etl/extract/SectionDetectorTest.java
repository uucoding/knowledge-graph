package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.PageSection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link SectionDetector} 的回归测试：既要“该认的认出来”，也要“不该认的别认”——
 * 误报会把正文句子当成章节喂给分层块，比漏报更难发现。
 *
 * @author uka
 * @version 1.0
 */
class SectionDetectorTest {

    @Test
    @DisplayName("中文章/篇/部首一级，节二级")
    void 中文章节应有层级() {
        assertThat(SectionDetector.detectLine("第一章 绪论")).isNotNull();
        assertThat(SectionDetector.detectLine("第一章 绪论").getLevel()).isEqualTo(1);
        assertThat(SectionDetector.detectLine("第二节").getLevel()).isEqualTo(2);
        assertThat(SectionDetector.detectLine("第 3 篇 方法论").getLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("数字编号按点数定层级，封顶 6")
    void 数字编号层级按段数() {
        assertThat(SectionDetector.detectLine("1 概述").getLevel()).isEqualTo(1);
        assertThat(SectionDetector.detectLine("1. 概述").getLevel()).isEqualTo(1);
        assertThat(SectionDetector.detectLine("2.1 测试环境").getLevel()).isEqualTo(2);
        assertThat(SectionDetector.detectLine("1.2.3 采集流程").getLevel()).isEqualTo(3);
        assertThat(SectionDetector.detectLine("1.2.3.4.5.6.7 过深编号").getLevel()).isEqualTo(6);
    }

    @Test
    @DisplayName("正文句子、年份开头、带句读的长行都不算标题")
    void 不该认的不能认() {
        assertThat(SectionDetector.detectLine("1. 本方法用于将文档切分成多个块，并保留页码与章节信息以便溯源，后续由向量模型编码。")).isNull();
        assertThat(SectionDetector.detectLine("2023 年业绩回顾")).isNull();
        assertThat(SectionDetector.detectLine("第三，还需要考虑并发。")).isNull();
        assertThat(SectionDetector.detectLine("")).isNull();
        assertThat(SectionDetector.detectLine(null)).isNull();
    }

    @Test
    @DisplayName("逐行扫描整段文本，按出现顺序返回标题")
    void 整段扫描应保序() {
        String text = "前言\n\n第一章 环境准备\n内容一\n1.1 依赖清单\n内容二\n第二章 部署\n内容三";
        List<PageSection> sections = SectionDetector.detect(text);
        assertThat(sections).extracting(PageSection::getTitle)
                .containsExactly("第一章 环境准备", "1.1 依赖清单", "第二章 部署");
        assertThat(sections).extracting(PageSection::getLevel).containsExactly(1, 2, 1);
    }

    @Test
    @DisplayName("空文本与 null 返回空列表而不是 null")
    void 空输入应返回空列表() {
        assertThat(SectionDetector.detect(null)).isEmpty();
        assertThat(SectionDetector.detect("")).isEmpty();
    }
}
