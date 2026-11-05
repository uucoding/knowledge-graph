package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文档（{@code kg_document}）：一份上传文件的解析与索引主体。
 * 三段数据分属三张表：文件字节在 {@code kg_stored_file}（多态 {@code business_type='DOC'}），
 * 索引结果在 {@code kg_doc_version} + {@code kg_doc_chunk}，本表只持有状态与当前版本指针。
 * {@code processStatus} 覆盖“上传→解析文本”，索引段的状态与失败原因在版本表。
 * 版本指针在新版本 {@code indexStatus='DONE'} 之后才改，切换与旧版本分块清理在同一事务内。
 * 文件名不做唯一约束；拦重复上传用 {@code kg_stored_file.sha256}。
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
     * 取值见 {@link com.uka.knowledge.enums.DocumentProcessStatus}，由 {@code ck_doc_process_status} 限定。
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
