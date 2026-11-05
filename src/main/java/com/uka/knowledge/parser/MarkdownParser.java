package com.uka.knowledge.parser;

import com.uka.knowledge.parser.model.PageSection;
import com.uka.knowledge.parser.model.ParsedPage;
import com.uka.knowledge.parser.model.ParseResult;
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
 * 用 AST 而不是行正则，是为了让代码围栏内的 {@code #}、Setext 标题（下一行 {@code ===}）、
 * 闭合式 {@code ## 标题 ##} 这几类由规范实现判定，而不是靠我们补规则。
 * 正文仍是清洗后的原文（不剥 markdown 记号、不压行）——行边界要留给章节路径与后续分层块。
 * 文件开头的 YAML front matter 属于元数据，从正文与标题识别里一起去掉；未闭合的 {@code ---} 按正文处理。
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
     * 拼接标题里的文本字面量。不用 {@code TextContentRenderer}：它会把行内代码渲染成带引号的
     * {@code "docker compose"}，那种引号是渲染产物，不该进 {@code section_title}。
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
     * 去掉开头的 YAML front matter（{@code ---} 到下一个 {@code ---} 或 {@code ...}）。
     * 找不到结束分隔符就当正文：未闭合的 {@code ---} 更可能是文档里的分隔线。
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
