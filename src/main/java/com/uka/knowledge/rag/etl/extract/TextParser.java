package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.PageSection;
import com.uka.knowledge.rag.etl.model.ParsedPage;
import com.uka.knowledge.rag.etl.model.ParseResult;
import com.uka.knowledge.utils.TextCleaner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.CharacterCodingException;
import java.util.List;

/**
 * 纯文本解析（{@code txt}）：整篇作为一个不分页的页返回，标题只靠 {@code SectionDetector} 的字面规则。
 * 纯文本没有版式信息，识别不到标题是常态，此时 {@code sections} 为空列表，由分块阶段按长度切。
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@Component
public class TextParser implements DocumentParser {

    @Override
    public boolean supports(String ext) {
        return "txt".equals(ext);
    }

    @Override
    public ParseResult parse(Long docId, String ext, byte[] content) {
        log.info("纯文本解析开始 docId={} bytes={}", docId, content.length);
        String raw;
        try {
            raw = PlainTextDecoder.decodeUtf8(content);
        } catch (CharacterCodingException e) {
            return ParseResult.fail(docId, ext, "文本不是合法 UTF-8（GBK 等编码暂不支持）：" + e.getMessage());
        }
        String text = TextCleaner.clean(raw);
        List<PageSection> sections = SectionDetector.detect(text);
        ParseResult result = ParseResult.success(docId, ext,
                List.of(ParsedPage.builder().text(text).sections(sections).build()), List.of());
        log.info("纯文本解析结束 docId={} {}", docId, result.summary());
        return result;
    }
}
