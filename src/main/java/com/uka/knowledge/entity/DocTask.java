package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文档处理任务（{@code kg_doc_task}）：解析与索引共用一张任务表，由 {@code taskType} 区分阶段。
 * <p>
 * {@code uk_task_running ON (doc_id) WHERE task_status IN ('PENDING','RUNNING')} 保证同一文档只有一个未完成任务，
 * 撞它是预期行为，表现为 {@code DuplicateKeyException}，不靠应用加锁。
 * 重试次数与耗时在本表，终态结论分写：{@code PARSE} 在 {@code kg_document.error_msg}，索引在 {@code kg_doc_version.error_msg}；
 * {@code docVersionId} 只对索引任务有意义，{@code PARSE} 恒为 null。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_doc_task")
public class DocTask extends BaseEntity {

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}；{@code uk_task_running} 的分组键。 */
    @TableField("doc_id")
    private Long docId;

    /** 本任务写入的目标版本，逻辑外键 → {@code kg_doc_version.id}，{@code doc_version_id BIGINT}；索引任务预先发号，{@code PARSE} 任务恒为 null。 */
    @TableField("doc_version_id")
    private Long docVersionId;

    /** 任务类型，{@code task_type VARCHAR(20) NOT NULL DEFAULT 'INDEX'}；取值见 {@link com.uka.knowledge.enums.DocTaskType}，由 {@code ck_task_type} 限定。 */
    @TableField("task_type")
    private String taskType;

    /**
     * 任务状态，{@code task_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'}；
     * 取值见 {@link com.uka.knowledge.enums.DocTaskStatus}，由 {@code ck_task_status} 限定。
     * {@code PENDING}+{@code RUNNING} 计入 {@code uk_task_running}，也是 {@code idx_task_queue} 部分索引的覆盖范围。
     */
    @TableField("task_status")
    private String taskStatus;

    /** 已重试次数，{@code retry_count INT NOT NULL DEFAULT 0}，受 {@code ck_task_retry CHECK (retry_count <= max_retry)} 约束。 */
    @TableField("retry_count")
    private Integer retryCount;

    /** 最大重试次数，{@code max_retry INT NOT NULL DEFAULT 3}。 */
    @TableField("max_retry")
    private Integer maxRetry;

    /** 最近一次失败原因，{@code error_msg TEXT}，可为 null；终态结论分写在本表所属阶段的业务表。 */
    @TableField("error_msg")
    private String errorMsg;

    /** 开始执行时间，{@code start_time TIMESTAMP}；null=还没跑过。 */
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 终态时间（DONE/FAILED/CANCELED），{@code finish_time TIMESTAMP}，可为 null。 */
    @TableField("finish_time")
    private LocalDateTime finishTime;
}
