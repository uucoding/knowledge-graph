package com.uka.knowledge.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文档处理任务状态（{@code kg_doc_task.task_status}，约束 {@code ck_task_status}）。
 * <p>
 * 常量名即落库值，写库取 {@code name()}；改常量名要同步改表约束与历史数据。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Getter
@RequiredArgsConstructor
public enum DocTaskStatus {

    /** 已入队，未领取。 */
    PENDING("排队中"),

    /** 执行中。 */
    RUNNING("执行中"),

    /** 成功结束。 */
    DONE("已完成"),

    /** 失败结束。 */
    FAILED("已失败"),

    /** 人工取消。 */
    CANCELED("已取消");

    /** 中文名，供界面与导出使用；日志与数据库都用 name()。 */
    private final String label;
}
