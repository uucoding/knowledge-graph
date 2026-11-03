package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 索引任务（{@code kg_doc_index_task}）：文档解析完成后入队，由消费者线程或调度器领取。
 * <p>
 * 本表最关键的是并发约束：{@code uk_task_running ON (doc_id) WHERE task_status IN ('PENDING','RUNNING')}
 * 保证同一文档同时只有一个未完成任务——并发重建会互相覆盖 {@code kg_document.current_version_id}，
 * 所以交给数据库拒绝，而不是靠应用加锁。重试路径上撞它是预期行为，表现为 {@code DuplicateKeyException}。
 * </p>
 * <p>
 * 任务与版本分工：重试次数与耗时在本表，最终结论写在 {@code kg_doc_version.error_msg}；
 * {@code docVersionId} 在创建任务时就预先发号，领取后不得改指其它版本，否则分块会写进别的版本里。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_doc_index_task")
public class DocIndexTask extends BaseEntity {

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}；{@code uk_task_running} 的分组键。 */
    @TableField("doc_id")
    private Long docId;

    /** 本任务写入的目标版本，逻辑外键 → {@code kg_doc_version.id}，{@code doc_version_id BIGINT}；null=尚未建版本。 */
    @TableField("doc_version_id")
    private Long docVersionId;

    /** 任务类型，{@code task_type VARCHAR(20) NOT NULL DEFAULT 'INDEX'}；取值 {@code INDEX}（首次）/{@code REINDEX}（重建），由 {@code ck_task_type} 限定。 */
    @TableField("task_type")
    private String taskType;

    /**
     * 任务状态，{@code task_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'}；
     * 取值 {@code PENDING}/{@code RUNNING}/{@code DONE}/{@code FAILED}/{@code CANCELED}，由 {@code ck_task_status} 限定。
     * 前两者计入 {@code uk_task_running}，也是 {@code idx_task_queue} 部分索引的覆盖范围。
     */
    @TableField("task_status")
    private String taskStatus;

    /** 已重试次数，{@code retry_count INT NOT NULL DEFAULT 0}，受 {@code ck_task_retry CHECK (retry_count <= max_retry)} 约束。 */
    @TableField("retry_count")
    private Integer retryCount;

    /** 最大重试次数，{@code max_retry INT NOT NULL DEFAULT 3}。 */
    @TableField("max_retry")
    private Integer maxRetry;

    /** 最近一次失败原因，{@code error_msg TEXT}，可为 null。 */
    @TableField("error_msg")
    private String errorMsg;

    /** 开始执行时间，{@code start_time TIMESTAMP}；null=还没跑过。 */
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 终态时间（DONE/FAILED/CANCELED），{@code finish_time TIMESTAMP}，可为 null。 */
    @TableField("finish_time")
    private LocalDateTime finishTime;
}
