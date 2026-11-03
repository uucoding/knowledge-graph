package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文档（{@code kg_document}）：一份上传文件的解析与索引主体。
 * <p>
 * 三段数据分属三张表：文件字节在 {@code kg_stored_file}（多态 {@code business_type='DOC'}），
 * 索引结果在 {@code kg_doc_version} + {@code kg_doc_chunk}，本表只持有状态与当前版本指针。
 * </p>
 * <p>
 * 状态字段分成两段是刻意设计：本表的 {@code processStatus} 只覆盖“上传→解析文本”，
 * 索引阶段的 {@code indexStatus} 在版本表，两段不重叠，避免同一状态被两处写、两处读。
 * 同理失败原因分开存：解析失败在本表 {@code errorMsg}，索引失败在版本表 {@code errorMsg}。
 * </p>
 * <p>
 * 版本指针的写入顺序是硬约束：<em>新版本 {@code indexStatus='DONE'} 之后</em>才改
 * {@link #currentVersionId}，且切换与旧版本分块清理必须在同一事务内——检索靠这个指针排除旧版本分块。
 * 文件名不做唯一约束：同一库内重名允许，重复上传走同一文档的新版本；要拦重复上传请用
 * {@code kg_stored_file.sha256} 做内容判重，比文件名可靠。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_document")
public class KnowledgeDocument extends BaseEntity {

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}（{@code idx_doc_knowledge}）；检索与权限的过滤边界。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /** 展示文件名（含扩展名），{@code file_name VARCHAR(255) NOT NULL}；不唯一（{@code idx_doc_name} 为普通索引）。 */
    @TableField("file_name")
    private String fileName;

    /** 扩展名，{@code ext VARCHAR(20) NOT NULL}；小写、不含点，由应用显式校验后写入。 */
    private String ext;

    /** 原始文件字节数，{@code file_size BIGINT NOT NULL}，{@code ck_doc_file_size CHECK (file_size >= 0)}。 */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 解析阶段状态，{@code process_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'}；
     * 取值 {@code PENDING}/{@code PARSING}/{@code PARSE_DONE}/{@code PARSE_FAILED}，
     * 由 {@code ck_doc_process_status} 限定。
     */
    @TableField("process_status")
    private String processStatus;

    /**
     * 当前生效版本，逻辑外键 → {@code kg_doc_version.id}，{@code current_version_id BIGINT}；
     * null=尚未产生任何索引版本。
     */
    @TableField("current_version_id")
    private Long currentVersionId;

    /** 当前版本的 token 总量，{@code token_count INT NOT NULL DEFAULT 0}，{@code ck_doc_token_count CHECK (token_count >= 0)}；版本切换时同事务改写。 */
    @TableField("token_count")
    private Integer tokenCount;

    /** 解析失败原因，{@code error_msg TEXT}，可为 null。 */
    @TableField("error_msg")
    private String errorMsg;
}
