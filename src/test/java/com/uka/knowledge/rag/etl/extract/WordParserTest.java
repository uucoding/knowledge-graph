package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.ParseResult;
import com.uka.knowledge.rag.etl.model.ParseWarning;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link WordParser} 的回归测试：两条标题判定路径（样式 ID 与样式显示名）、表格摊平、图片忽略、整档失败。
 * <p>
 * 样本用 POI 自己的写 API 现造；中文显示名用 {@code 标题 1}，因为中文版 Word 存的就是这个，
 * 而 {@code styleId} 常常是 {@code a1} 这种哈希式的编号——只认 {@code Heading1} 会漏掉真实文档。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
class WordParserTest {

    private final WordParser parser = new WordParser();

    @Test
    @DisplayName("只接管 docx，不接管老 doc")
    void 扩展名匹配应精确() {
        assertThat(parser.supports("docx")).isTrue();
        assertThat(parser.supports("doc")).isFalse();
    }

    @Test
    @DisplayName("样式 ID 形式的 Heading1 与正文都进结果，页码为 null")
    void 样式ID标题应被识别() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            heading(document, "Heading1", "部署范围");
            body(document, "本文说明部署范围与限制。");
            heading(document, "Heading2", "环境要求");
            body(document, "需要 PostgreSQL 与 Redis。");
            document.write(out);
        }

        ParseResult result = parser.parse(1L, "docx", out.toByteArray());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getWarnings()).isEmpty();
        assertThat(result.getPages()).hasSize(1);
        assertThat(result.getPages().getFirst().getPageNum()).isNull();
        assertThat(result.getPages().getFirst().getSections()).extracting("level", "title")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "部署范围"),
                        org.assertj.core.groups.Tuple.tuple(2, "环境要求"));
        assertThat(result.getPages().getFirst().getText()).contains("需要 PostgreSQL 与 Redis。");
    }

    @Test
    @DisplayName("中文版样式名 标题 1 配合任意 styleId 也要认出来")
    void 样式显示名标题应被识别() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            document.createStyles().addStyle(namedStyle("a1", "标题 1"));
            XWPFParagraph paragraph = document.createParagraph();
            paragraph.setStyle("a1");
            paragraph.createRun().setText("系统架构");
            body(document, "架构图见附录。");
            document.write(out);
        }

        ParseResult result = parser.parse(2L, "docx", out.toByteArray());

        assertThat(result.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle()).containsExactly("系统架构");
        assertThat(result.getPages().getFirst().getSections().getFirst().getLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("没标样式的 第一章 靠字面规则兜底")
    void 手打标题应被兜底识别() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            body(document, "第一章 项目背景");
            body(document, "正文内容。");
            document.write(out);
        }

        ParseResult result = parser.parse(3L, "docx", out.toByteArray());

        assertThat(result.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle()).containsExactly("第一章 项目背景");
    }

    @Test
    @DisplayName("表格内容摊平成文本，不整块丢失")
    void 表格文本应被收录() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFTable table = document.createTable(2, 2);
            table.getRow(0).getCell(0).setText("季度");
            table.getRow(0).getCell(1).setText("营收");
            table.getRow(1).getCell(0).setText("一季度");
            table.getRow(1).getCell(1).setText("1200");
            document.write(out);
        }

        ParseResult result = parser.parse(4L, "docx", out.toByteArray());

        String text = result.getPages().getFirst().getText();
        assertThat(text).contains("季度", "营收", "一季度", "1200");
        assertThat(text).contains("季度 | 营收");
    }

    @Test
    @DisplayName("只有图片没有文字的 docx 挂纯图片告警")
    void 全图片文档应被提示() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (XWPFDocument document = new XWPFDocument()) {
            BufferedImage picture = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(picture, "png", png);
            document.createParagraph().createRun()
                    .addPicture(new ByteArrayInputStream(png.toByteArray()), XWPFDocument.PICTURE_TYPE_PNG,
                            "shot", Units.toEMU(20), Units.toEMU(20));
            document.write(out);
        }

        ParseResult result = parser.parse(5L, "docx", out.toByteArray());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.textIsEmpty()).isTrue();
        assertThat(result.getWarnings().getFirst().getType()).isEqualTo(ParseWarning.Type.IMAGE_ONLY_PAGE);
        assertThat(result.getWarnings().getFirst().getPageNum()).isNull();
    }

    @Test
    @DisplayName("不是 docx 的字节整档失败而不是抛异常")
    void 损坏文件应返回失败结果() {
        ParseResult result = parser.parse(6L, "docx", "not a docx".getBytes());

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("Word 无法打开");
    }

    private void heading(XWPFDocument document, String styleId, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setStyle(styleId);
        paragraph.createRun().setText(text);
    }

    private void body(XWPFDocument document, String text) {
        document.createParagraph().createRun().setText(text);
    }

    /**
     * 造一条只有显示名的样式：真实文档里 styleId 与显示名是分开的两件事。
     */
    private XWPFStyle namedStyle(String styleId, String displayName) {
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle ctStyle =
                org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle.Factory.newInstance();
        ctStyle.setStyleId(styleId);
        ctStyle.addNewName().setVal(displayName);
        return new XWPFStyle(ctStyle);
    }
}
