package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.PageSection;
import com.uka.knowledge.rag.etl.model.ParsedPage;
import com.uka.knowledge.rag.etl.model.ParseResult;
import com.uka.knowledge.utils.TextCleaner;
import lombok.extern.slf4j.Slf4j;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.springframework.stereotype.Component;

import java.nio.charset.CharacterCodingException;
import java.util.ArrayList;
import java.util.List;

/**
 * Markdown 解析（{@code md}）：整篇作为一个不分页的页返回，标题层级取 CommonMark AST 的 {@link Heading}。
 * 代码围栏内的 {@code #} 不产标题，Setext（下一行 {@code ===}）与闭合式 {@code ## 标题 ##} 都能识别。
 * 正文是清洗后的原文，不剥 markdown 记号、不压行。
 * 开头的 YAML front matter 从正文与标题识别里去掉；未闭合的 {@code ---} 按正文处理。
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@Component
public class MarkdownParser implements DocumentParser {

    /**
     * Parser 可跨线程复用，做成静态常量省掉每篇文档的重建开销。
     */
    private static final Parser MARKDOWN_PARSER = Parser.builder().build();

    @Override
    public boolean supports(String ext) {
        return "md".equals(ext) || "markdown".equals(ext);
    }

    @Override
    public ParseResult parse(Long docId, String ext, byte[] content) {
        log.info("Markdown 解析开始 docId={} bytes={}", docId, content.length);
        String raw;
        try {
            raw = PlainTextDecoder.decodeUtf8(content);
        } catch (CharacterCodingException e) {
            return ParseResult.fail(docId, ext, "Markdown 不是合法 UTF-8 文本：" + e.getMessage());
        }
        String text = stripFrontMatter(TextCleaner.clean(raw));
        List<PageSection> sections = collectHeadings(text);
        ParseResult result = ParseResult.success(docId, ext,
                List.of(ParsedPage.builder().text(text).sections(sections).build()), List.of());
        log.info("Markdown 解析结束 docId={} {}", docId, result.summary());
        return result;
    }

    /**
     * 遍历 AST 收标题：层级就是 {@code Heading.getLevel()}，标题文本取叶子节点的原始字面量。
     */
    private List<PageSection> collectHeadings(String markdown) {
        List<PageSection> sections = new ArrayList<>();
        Node document = MARKDOWN_PARSER.parse(markdown);
        document.accept(new AbstractVisitor() {
            @Override
            public void visit(Heading heading) {
                String title = TextCleaner.clean(headingText(heading));
                if (!title.isEmpty()) {
                    sections.add(PageSection.builder().level(heading.getLevel()).title(title).build());
                }
            }
        });
        return sections;
    }

    /**
     * 拼接标题里的文本字面量。{@code TextContentRenderer} 会把行内代码渲染成带引号的文本，
     * 引号属于渲染产物，不进 {@code section_title}。
     */
    private String headingText(Heading heading) {
        StringBuilder title = new StringBuilder();
        heading.accept(new AbstractVisitor() {
            @Override
            public void visit(Text text) {
                title.append(text.getLiteral());
            }

            @Override
            public void visit(Code code) {
                title.append(code.getLiteral());
            }

            @Override
            public void visit(SoftLineBreak breakNode) {
                title.append(' ');
            }

            @Override
            public void visit(HardLineBreak breakNode) {
                title.append(' ');
            }
        });
        return title.toString();
    }

    /**
     * 去掉开头的 YAML front matter（{@code ---} 到下一个 {@code ---} 或 {@code ...}）；找不到结束分隔符时原样返回。
     */
    private String stripFrontMatter(String text) {
        if (!text.startsWith("---")) {
            return text;
        }
        String[] lines = text.split("\n", -1);
        if (lines.length < 2 || !lines[0].equals("---")) {
            return text;
        }
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].equals("---") || lines[i].equals("...")) {
                StringBuilder rest = new StringBuilder();
                for (int j = i + 1; j < lines.length; j++) {
                    rest.append(lines[j]).append('\n');
                }
                return TextCleaner.clean(rest.toString());
            }
        }
        return text;
    }
}
