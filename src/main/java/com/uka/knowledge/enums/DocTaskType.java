package com.uka.knowledge.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文档处理任务类型（{@code kg_doc_task.task_type}，约束 {@code ck_task_type}，默认 {@code 'INDEX'}）。
 * <p>
 * 常量名即落库值，写库取 {@code name()}；{@code PARSE} 只写文档表的解析段，
 * {@code INDEX}/{@code REINDEX} 才写版本表。改常量名要同步改表约束与历史数据。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Getter
@RequiredArgsConstructor
public enum DocTaskType {

    /** 解析原件为带页码与章节的文本。 */
    PARSE("文档解析"),

    /** 首次切块并向量化。 */
    INDEX("首次索引"),

    /** 重建索引，新建 version_no。 */
    REINDEX("索引重建");

    /** 中文名，供界面与导出使用；日志与数据库都用 name()。 */
    private final String label;
}
