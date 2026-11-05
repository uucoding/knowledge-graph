package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.ParsedPage;
import com.uka.knowledge.rag.etl.model.ParseResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link MarkdownParser} 的回归测试：标题层级、代码围栏内的假标题、以及“只支持 UTF-8”的失败路径。
 *
 * @author uka
 * @version 1.0
 */
class MarkdownParserTest {

    private final MarkdownParser parser = new MarkdownParser();

    @Test
    @DisplayName("只接管 md 与 markdown 扩展名")
    void 扩展名匹配应精确() {
        assertThat(parser.supports("md")).isTrue();
        assertThat(parser.supports("markdown")).isTrue();
        assertThat(parser.supports("txt")).isFalse();
        assertThat(parser.supports(null)).isFalse();
    }

    @Test
    @DisplayName("ATX 标题按井号个数定层级，正文整体是一个不分页的页")
    void 井号标题应被识别() {
        String md = """
                # 部署手册

                前言段落。

                ## 环境要求

                ### 数据库

                正文
                """;
        ParseResult result = parser.parse(1L, "md", md.getBytes(StandardCharsets.UTF_8));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getWarnings()).isEmpty();
        assertThat(result.getPages()).hasSize(1);
        ParsedPage page = result.getPages().getFirst();
        // Markdown 不分页：页码必须是 null，不能谎报成第 1 页
        assertThat(page.getPageNum()).isNull();
        assertThat(page.getSections()).extracting("level", "title")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "部署手册"),
                        org.assertj.core.groups.Tuple.tuple(2, "环境要求"),
                        org.assertj.core.groups.Tuple.tuple(3, "数据库"));
        assertThat(page.getText()).contains("前言段落。");
    }

    @Test
    @DisplayName("代码围栏里的 # 注释不是标题，围栏未闭合时一路当代码")
    void 围栏内不应产标题() {
        String md = """
                # 真标题

                ```bash
                # 这是 shell 注释
                ## 也像标题
                echo ok
                """;
        ParseResult result = parser.parse(2L, "md", md.getBytes(StandardCharsets.UTF_8));

        assertThat(result.getPages().getFirst().getSections())
                .extracting(title -> title.getTitle()).containsExactly("真标题");
        // 正文仍完整保留，围栏内容没有被丢掉，只是不参与标题识别
        assertThat(result.getPages().getFirst().getText()).contains("echo ok");
    }

    @Test
    @DisplayName("Setext 标题（下一行 === / ---）按 underline 定层级")
    void setext标题应被识别() {
        String md = """
                部署手册
                ==========

                环境要求
                --------

                正文
                """;
        ParseResult result = parser.parse(4L, "md", md.getBytes(StandardCharsets.UTF_8));

        assertThat(result.getPages().getFirst().getSections()).extracting("level", "title")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "部署手册"),
                        org.assertj.core.groups.Tuple.tuple(2, "环境要求"));
    }

    @Test
    @DisplayName("闭合式 ## 标题 ## 与带行内代码的标题，标题文本不残留记号")
    void 标题文本应被干净提取() {
        String md = """
                ## 部署手册 ##

                ### 用 `docker compose` 启动

                正文
                """;
        ParseResult result = parser.parse(5L, "md", md.getBytes(StandardCharsets.UTF_8));

        assertThat(result.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle())
                .containsExactly("部署手册", "用 docker compose 启动");
    }

    @Test
    @DisplayName("开头的 YAML front matter 从正文与标题里一起去掉，未闭合的分隔线仍当正文")
    void frontmatter应被剥离() {
        String withFrontMatter = """
                ---
                title: 部署手册
                tags:
                  - 运维
                ---

                # 真实标题

                正文
                """;
        ParseResult stripped = parser.parse(6L, "md", withFrontMatter.getBytes(StandardCharsets.UTF_8));

        assertThat(stripped.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle()).containsExactly("真实标题");
        assertThat(stripped.getPages().getFirst().getText()).doesNotContain("title: 部署手册").contains("正文");

        // 没有结束分隔符时，开头的 --- 只是一条分隔线，不能把整篇正文吃掉
        String unclosed = """
                ---

                # 还是标题

                正文
                """;
        ParseResult kept = parser.parse(7L, "md", unclosed.getBytes(StandardCharsets.UTF_8));

        assertThat(kept.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle()).containsExactly("还是标题");
        assertThat(kept.getPages().getFirst().getText()).contains("正文");
    }

    @Test
    @DisplayName("非 UTF-8 字节判失败，而不是静默产出乱码")
    void 非法编码应失败() {
        byte[] gbk = "第一章 绪论".getBytes(java.nio.charset.Charset.forName("GBK"));

        ParseResult result = parser.parse(3L, "md", gbk);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("UTF-8");
        assertThat(result.getPages()).isEmpty();
    }
}
