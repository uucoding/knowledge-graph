package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文档索引版本（{@code kg_doc_version}）：每次（重）建索引产生一行，是分块行的分组与状态载体。
 * <p>
 * 一个文档会有多行版本，但同时只有一行参与召回：<em>{@code indexStatus='DONE'}</em> 且
 * <em>被 {@code kg_document.current_version_id} 指向</em>，两个条件缺一不可。
 * 废弃版本的分块应已清理，否则就是可检索的脏数据。
 * </p>
 * <p>
 * {@code versionNo} 只是文档内的展示序号，跨文档会大量重号、软删废弃后还会出现空洞，
 * 因此数据关联一律用主键；换 embedding 模型要按版本清理旧向量，新旧模型向量不能混在同一列里比较。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_doc_version")
public class DocVersion extends BaseEntity {

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}（{@code idx_dv_doc}）。 */
    @TableField("doc_id")
    private Long docId;

    /** 文档内版本号，{@code version_no INT NOT NULL}，{@code ck_dv_version_no CHECK (version_no >= 1)}，同文档唯一（{@code uk_dv_version}，仅未删行）。 */
    @TableField("version_no")
    private Integer versionNo;

    /**
     * 索引阶段状态，{@code index_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'}；
     * 取值 {@code PENDING}/{@code INDEXING}/{@code DONE}/{@code FAILED}，由 {@code ck_dv_index_status} 限定。
     */
    @TableField("index_status")
    private String indexStatus;

    /** 该版本的分块数，{@code chunk_count INT NOT NULL DEFAULT 0}，{@code ck_dv_chunk_count CHECK (chunk_count >= 0)}；分块写完后同事务回写。 */
    @TableField("chunk_count")
    private Integer chunkCount;

    /** 该版本全部分块的 token 之和，{@code token_count INT NOT NULL DEFAULT 0}，{@code ck_dv_token_count CHECK (token_count >= 0)}。 */
    @TableField("token_count")
    private Integer tokenCount;

    /** 索引失败原因，{@code error_msg TEXT}，可为 null；重试次数与耗时在 {@code kg_doc_index_task}。 */
    @TableField("error_msg")
    private String errorMsg;

    /** 本版本使用的向量模型名（如 {@code bge-m3}），{@code embedding_model VARCHAR(64) NOT NULL}；应与分块行的同名列一致。 */
    @TableField("embedding_model")
    private String embeddingModel;

    /** 索引完成时间，{@code indexed_time TIMESTAMP}；null=尚未完成。 */
    @TableField("indexed_time")
    private LocalDateTime indexedTime;
}
