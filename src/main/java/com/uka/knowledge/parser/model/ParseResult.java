package com.uka.knowledge.parser.model;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;

/**
 * 一次文档解析的结果，内存对象、不落库：{@code kg_doc_chunk.embedding} 是 NOT NULL 的 1024 维向量，
 * 纯解析阶段还没向量化，写不进分块表。
 * <p>
 * {@code success=true} 时 {@code pages} 是抽到的页（含空正文的页）、{@code warnings} 标记失败页与纯图片页；
 * {@code success=false} 时只有 {@code failureReason}。能打开但抽不到任何文字（整本扫描件）在策略层仍报成功，
 * 由 {@code DocumentParseService} 归一成业务失败。
 * 装配走 Lombok {@code @Builder}（{@code @Singular} 使两个列表 build 后不可变），
 * 对外只暴露 {@link #success} / {@link #fail} 两个语义工厂。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Value
@Builder
public class ParseResult {

    /** 本次解析是否成功（能不能拿到可用内容）。 */
    boolean success;

    /** 文档 ID，仅用于日志与调用方关联。 */
    Long docId;

    /** 扩展名（小写不含点）。 */
    String ext;

    /** 失败原因；{@code success=true} 时为 null。 */
    String failureReason;

    /** 抽到的页，按顺序；不可变列表。 */
    @Singular
    List<ParsedPage> pages;

    /** 页级告警（失败页、纯图片页）；不可变列表。 */
    @Singular
    List<ParseWarning> warnings;

    /** 解析成功。 */
    public static ParseResult success(Long docId, String ext, List<ParsedPage> pages, List<ParseWarning> warnings) {
        return builder().success(true).docId(docId).ext(ext)
                .pages(pages == null ? List.of() : pages)
                .warnings(warnings == null ? List.of() : warnings)
                .build();
    }

    /** 解析失败：整份文档没有可用结果。 */
    public static ParseResult fail(Long docId, String ext, String reason) {
        return builder().success(false).docId(docId).ext(ext).failureReason(reason).build();
    }

    /** 是否带任何告警（失败页或纯图片页）。 */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    /** 抽取失败的页数量。 */
    public int failedPageCount() {
        return (int) warnings.stream().filter(ParseWarning::isPageFailed).count();
    }

    /** 纯图片页数量。 */
    public int imageOnlyPageCount() {
        return warnings.size() - failedPageCount();
    }

    /** 识别到的章节标题总数。 */
    public int sectionCount() {
        return pages.stream().mapToInt(page -> page.getSections().size()).sum();
    }

    /** 是否没有任何可提取的文字。 */
    public boolean textIsEmpty() {
        return pages.stream().allMatch(ParsedPage::isBlank);
    }

    /** 一行摘要，专供日志：不打正文、不打整个对象。 */
    public String summary() {
        int chars = pages.stream().mapToInt(page -> page.getText().length()).sum();
        return "pages=" + pages.size()
                + " failed=" + failedPageCount()
                + " imageOnly=" + imageOnlyPageCount()
                + " sections=" + sectionCount()
                + " chars=" + chars;
    }
}
