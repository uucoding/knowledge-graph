package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.ParsedPage;
import com.uka.knowledge.rag.etl.model.ParseResult;
import com.uka.knowledge.rag.etl.model.ParseWarning;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link PdfParser} 的回归测试：页码顺序、页级失败隔离、纯图片页告警、整档失败。
 * <p>
 * 样本用 PDFBox 自己的写 API 现造，标题一律用 ASCII 编号（{@code 1. Overview} 这类）——
 * PDFBox 写中文要内嵌字体，造出来测的是字体而不是解析；中文标题规则由
 * {@code SectionDetectorTest} 覆盖。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
class PdfParserTest {

    private final PdfParser parser = new PdfParser();

    @Test
    @DisplayName("只接管 pdf")
    void 扩展名匹配应精确() {
        assertThat(parser.supports("pdf")).isTrue();
        assertThat(parser.supports("docx")).isFalse();
    }

    @Test
    @DisplayName("多页文档逐页给出页码与正文，顺序为 1..n")
    void 页码应连续且从一起() throws IOException {
        byte[] pdf = buildPdf(List.of("1. Overview\nAlpha body text", "Second page body", "1.1 Detail\nGamma body text"));

        ParseResult result = parser.parse(1L, "pdf", pdf);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getWarnings()).isEmpty();
        assertThat(result.getPages()).extracting(ParsedPage::getPageNum).containsExactly(1, 2, 3);
        assertThat(result.getPages().get(0).getText()).contains("Alpha body text");
        assertThat(result.getPages().getFirst().getSections())
                .extracting(section -> section.getTitle()).containsExactly("1. Overview");
        assertThat(result.getPages().get(2).getSections())
                .extracting(section -> section.getLevel()).containsExactly(2);
    }

    @Test
    @DisplayName("单页抽取抛异常只影响该页：该页留空并挂告警，其余页照常返回")
    void 页级失败不应拖垮整篇() throws IOException {
        byte[] pdf = buildPdf(List.of("First page body", "Second page body", "Third page body"));
        // 唯一的注入点：抽第二页时抛异常，模拟坏内容流
        PdfParser brokenSecondPage = new PdfParser() {
            @Override
            protected String extractPageText(PDDocument document, int pageNo) throws IOException {
                if (pageNo == 2) {
                    throw new IOException("simulated page failure");
                }
                return super.extractPageText(document, pageNo);
            }
        };

        ParseResult result = brokenSecondPage.parse(2L, "pdf", pdf);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.failedPageCount()).isEqualTo(1);
        assertThat(result.getPages()).extracting(ParsedPage::getPageNum).containsExactly(1, 2, 3);
        assertThat(result.getPages().get(1).isBlank()).isTrue();
        assertThat(result.getPages().getFirst().getText()).contains("First page body");
        assertThat(result.getPages().get(2).getText()).contains("Third page body");
        ParseWarning warning = result.getWarnings().getFirst();
        assertThat(warning.getType()).isEqualTo(ParseWarning.Type.PAGE_FAILED);
        assertThat(warning.getPageNum()).isEqualTo(2);
        assertThat(warning.describe()).contains("第2页");
    }

    @Test
    @DisplayName("只有图片的页挂 IMAGE_ONLY_PAGE 告警并留空正文")
    void 纯图片页应被提示() throws IOException {
        byte[] pdf = buildPdfWithImagePage();

        ParseResult result = parser.parse(3L, "pdf", pdf);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.imageOnlyPageCount()).isEqualTo(1);
        assertThat(result.getWarnings().getFirst().getType()).isEqualTo(ParseWarning.Type.IMAGE_ONLY_PAGE);
        assertThat(result.getWarnings().getFirst().getPageNum()).isEqualTo(2);
        assertThat(result.getPages().get(1).isBlank()).isTrue();
        // 纯图片不等于解析失败：整体仍成功，只是没有可用文字
        assertThat(result.textIsEmpty()).isFalse();
    }

    @Test
    @DisplayName("整本都是图片时正文为空，交由门面判失败")
    void 全图片文档应标记为空文本() throws IOException {
        byte[] pdf = buildPdfWithImagePageOnly();

        ParseResult result = parser.parse(4L, "pdf", pdf);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.textIsEmpty()).isTrue();
        assertThat(result.imageOnlyPageCount()).isEqualTo(result.getPages().size());
    }

    @Test
    @DisplayName("不是 PDF 的字节整档失败，而不是抛异常")
    void 损坏文件应返回失败结果() {
        ParseResult result = parser.parse(5L, "pdf", "this is definitely not a pdf".getBytes());

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("PDF 无法打开");
        assertThat(result.getPages()).isEmpty();
    }

    @Test
    @DisplayName("零字节输入也是失败结果，不抛空指针")
    void 空字节应返回失败结果() {
        ParseResult result = parser.parse(6L, "pdf", new byte[0]);

        assertThat(result.isSuccess()).isFalse();
    }

    /**
     * 用 PDFBox 写 API 造多页 PDF，每页一段文本。
     */
    private byte[] buildPdf(List<String> pageTexts) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            for (String pageText : pageTexts) {
                PDPage page = new PDPage();
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.beginText();
                    stream.setFont(font, 12);
                    stream.newLineAtOffset(50, 700);
                    String[] lines = pageText.split("\n");
                    for (int i = 0; i < lines.length; i++) {
                        stream.showText(lines[i]);
                        if (i < lines.length - 1) {
                            stream.newLineAtOffset(0, -18);
                        }
                    }
                    stream.endText();
                }
            }
            document.save(out);
            return out.toByteArray();
        }
    }

    /**
     * 第一页有文字、第二页只有图片。
     */
    private byte[] buildPdfWithImagePage() throws IOException {
        byte[] textPdf = buildPdf(List.of("First page body"));
        try (PDDocument document = org.apache.pdfbox.Loader.loadPDF(textPdf); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            appendImagePage(document);
            document.save(out);
            return out.toByteArray();
        }
    }

    /**
     * 整本只有图片页。
     */
    private byte[] buildPdfWithImagePageOnly() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            appendImagePage(document);
            appendImagePage(document);
            document.save(out);
            return out.toByteArray();
        }
    }

    private void appendImagePage(PDDocument document) throws IOException {
        PDPage page = new PDPage();
        document.addPage(page);
        PDImageXObject image = PDImageXObject.createFromByteArray(document, tinyPng(), "shot");
        try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
            stream.drawImage(image, 100, 500, 200, 200);
        }
    }

    private byte[] tinyPng() throws IOException {
        BufferedImage picture = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(picture, "png", out);
            return out.toByteArray();
        }
    }
}
