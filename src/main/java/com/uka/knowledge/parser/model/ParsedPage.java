package com.uka.knowledge.parser.model;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;

/**
 * 一页：页码 + 清洗后的正文 + 页内章节标题。
 * {@code pageNum} 与 {@code kg_doc_chunk.page_num} 同语义：PDF 从 1 起，docx/txt/md 为 null（不谎报页码）。
 * 正文为空串是合法状态（纯图片页），要不要提示由 {@link ParseWarning} 表达；{@code text} 不为 null。
 *
 * @author uka
 * @version 1.0
 */
@Value
@Builder
public class ParsedPage {

    /** 页码，1 起；null 表示该格式不分页。 */
    Integer pageNum;

    /** 页正文（已清洗），不为 null。 */
    String text;

    /** 页内章节标题，按出现顺序；不可变列表。 */
    @Singular
    List<PageSection> sections;

    /** 本页是否没有可用文字。 */
    public boolean isBlank() {
        return text.isBlank();
    }
}
