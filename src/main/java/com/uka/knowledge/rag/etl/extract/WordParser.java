package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.PageSection;
import com.uka.knowledge.rag.etl.model.ParsedPage;
import com.uka.knowledge.rag.etl.model.ParseResult;
import com.uka.knowledge.rag.etl.model.ParseWarning;
import com.uka.knowledge.utils.TextCleaner;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.BodyElementType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Word 解析（poi-ooxml，仅 {@code docx}）：按文档体顺序遍历段落与表格，整篇作为一个不分页的页返回（{@code pageNum} 为 null）。
 * 标题两级判定：先认样式（{@code Heading 1} 或中文版 {@code 标题 1}，styleId 与显示名都要看），
 * 样式缺失时回退到 {@code SectionDetector} 的字面规则。
 * 限制：只支持 {@code docx}，不支持 {@code .doc}；表格摊平成文本行，不保留行列结构；图片忽略不告警。
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@Component
public class WordParser implements DocumentParser {

    /** 样式 ID 直接带级别的情形，如 {@code Heading1}。 */
    private static final Pattern HEADING_STYLE_ID = Pattern.compile("^[Hh]eading([1-6])$");

    /** 样式显示名带级别的情形：英文 {@code heading 1}、中文版 {@code 标题 1}。 */
    private static final Pattern HEADING_STYLE_NAME = Pattern.compile("^(?:heading|标题)\\s*([1-6])$");

    @Override
    public boolean supports(String ext) {
        return "docx".equals(ext);
    }

    @Override
    public ParseResult parse(Long docId, String ext, byte[] content) {
        log.info("Word 解析开始 docId={} bytes={}", docId, content.length);
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content))) {
            List<PageSection> sections = new ArrayList<>();
            StringBuilder text = new StringBuilder();
            for (var element : document.getBodyElements()) {
                if (element.getElementType() == BodyElementType.PARAGRAPH) {
                    appendParagraph(document, (XWPFParagraph) element, text, sections);
                } else if (element instanceof XWPFTable table) {
                    appendTable(table, text);
                }
            }
            String cleaned = TextCleaner.clean(text.toString());
            List<ParseWarning> warnings = new ArrayList<>();
            if (cleaned.isEmpty() && !document.getAllPictures().isEmpty()) {
                log.warn("Word 文档只有图片没有文字，未做内容抽取，建议后续用 OCR 或多模态模型处理 docId={} pictures={}",
                        docId, document.getAllPictures().size());
                warnings.add(ParseWarning.builder().type(ParseWarning.Type.IMAGE_ONLY_PAGE)
                        .detail("文档含 " + document.getAllPictures().size() + " 张图片，无文字").build());
            }
            ParseResult result = ParseResult.success(docId, ext,
                    List.of(ParsedPage.builder().text(cleaned).sections(sections).build()), warnings);
            log.info("Word 解析结束 docId={} {}", docId, result.summary());
            return result;
        } catch (Exception e) {
            log.warn("Word 打开失败 docId={} bytes={} err={}", docId, content.length, e.toString());
            return ParseResult.fail(docId, ext, "Word 无法打开（仅支持 docx）：" + e.getMessage());
        }
    }

    /** 段落：识别标题样式或编号标题，正文追加到 {@code text}。 */
    private void appendParagraph(XWPFDocument document, XWPFParagraph paragraph, StringBuilder text, List<PageSection> sections) {
        String raw = paragraph.getText();
        if (raw == null || raw.isBlank()) {
            return;
        }
        String line = TextCleaner.clean(raw);
        if (line.isEmpty()) {
            return;
        }
        text.append(line).append('\n');
        Integer level = headingLevel(document, paragraph);
        if (level != null) {
            sections.add(PageSection.builder().level(level).title(line).build());
            return;
        }
        // 没标样式时退回“看字面”：作者手打的 第一章 / 1.2 概述
        PageSection detected = SectionDetector.detectLine(line);
        if (detected != null) {
            sections.add(detected);
        }
    }

    /** 表格摊平：每行输出「单元格1 | 单元格2」形式的一行文本，行尾换行。 */
    private void appendTable(XWPFTable table, StringBuilder text) {
        for (XWPFTableRow row : table.getRows()) {
            List<String> cells = new ArrayList<>();
            row.getTableCells().forEach(cell -> {
                String value = TextCleaner.clean(cell.getText());
                if (!value.isEmpty()) {
                    cells.add(value);
                }
            });
            if (!cells.isEmpty()) {
                text.append(String.join(" | ", cells)).append('\n');
            }
        }
    }

    /** 由段落样式判定标题层级。 */
    private Integer headingLevel(XWPFDocument document, XWPFParagraph paragraph) {
        String styleId = paragraph.getStyle();
        if (styleId == null || styleId.isBlank()) {
            return null;
        }
        Matcher idMatcher = HEADING_STYLE_ID.matcher(styleId);
        if (idMatcher.matches()) {
            return Integer.parseInt(idMatcher.group(1));
        }
        XWPFStyles styles = document.getStyles();
        if (styles == null) {
            return null;
        }
        XWPFStyle style = styles.getStyle(styleId);
        if (style == null || style.getName() == null) {
            return null;
        }
        // 显示名大小写与全半角都不稳定，统一小写去空白后再比
        String name = style.getName().trim().toLowerCase(Locale.ROOT).replace("．", ".");
        Matcher nameMatcher = HEADING_STYLE_NAME.matcher(name);
        return nameMatcher.matches() ? Integer.parseInt(nameMatcher.group(1)) : null;
    }
}
