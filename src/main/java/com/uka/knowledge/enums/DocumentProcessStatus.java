package com.uka.knowledge.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文档解析阶段状态（{@code kg_document.process_status}，约束 {@code ck_doc_process_status}）。
 * <p>
 * 常量名即落库值，写库取 {@code name()}；只覆盖“上传 → 解析出文本”这一段，
 * 索引阶段的状态与失败原因都在 {@code kg_doc_version}。
 * 这里的 {@link #PENDING} 与 {@code DocTaskStatus.PENDING} 落库字符串相同但分属不同列，不可混用。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Getter
@RequiredArgsConstructor
public enum DocumentProcessStatus {

    /** 已登记，未开始解析。 */
    PENDING("待解析"),

    /** 解析中。 */
    PARSING("解析中"),

    /** 解析出可用文本。 */
    PARSE_DONE("解析完成"),

    /** 解析失败。 */
    PARSE_FAILED("解析失败");

    /** 中文名，供界面与导出使用；日志与数据库都用 name()。 */
    private final String label;
}
