package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.ParseResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link TextParser} 的回归测试：纯文本没有版式，标题只能靠字面规则；识别不出是常态而不是错误。
 *
 * @author uka
 * @version 1.0
 */
class TextParserTest {

    private final TextParser parser = new TextParser();

    @Test
    @DisplayName("只接管 txt")
    void 扩展名匹配应精确() {
        assertThat(parser.supports("txt")).isTrue();
        assertThat(parser.supports("md")).isFalse();
    }

    @Test
    @DisplayName("编号与中文标题能被认出来，页码为 null")
    void 字面标题应被识别() {
        String txt = """
                第一章 项目背景
                一些说明文字。

                1.1 目标
                另一些说明文字。
                """;
        ParseResult result = parser.parse(1L, "txt", txt.getBytes(StandardCharsets.UTF_8));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getPages()).hasSize(1);
        assertThat(result.getPages().getFirst().getPageNum()).isNull();
        assertThat(result.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle())
                .containsExactly("第一章 项目背景", "1.1 目标");
    }

    @Test
    @DisplayName("没有任何标题的散文：解析成功且标题列表为空")
    void 无标题应返回空列表而不是失败() {
        ParseResult result = parser.parse(2L, "txt",
                "这是一段普通说明，没有编号也没有章节词。\n第二行同样普通。".getBytes(StandardCharsets.UTF_8));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.sectionCount()).isZero();
        assertThat(result.textIsEmpty()).isFalse();
    }

    @Test
    @DisplayName("空白内容解析成功但 textIsEmpty，由门面据此判失败")
    void 全空白应被标记为空文本() {
        ParseResult result = parser.parse(3L, "txt", "   \n\n\t  ".getBytes(StandardCharsets.UTF_8));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.textIsEmpty()).isTrue();
    }

    @Test
    @DisplayName("非法 UTF-8 字节判失败")
    void 非法编码应失败() {
        ParseResult result = parser.parse(4L, "txt", new byte[]{(byte) 0xC1, (byte) 0xAA, (byte) 0xD6, (byte) 0xD0});

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("UTF-8");
    }
}
