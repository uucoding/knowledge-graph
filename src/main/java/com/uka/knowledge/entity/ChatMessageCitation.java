package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 引用来源（{@code kg_chat_message_citation}）：每条 ASSISTANT 消息出处的快照。
 * {@link #docId}、{@link #docVersionId}、{@link #pageNum}、{@link #excerpt} 是答案生成时刻的固定值，不得回填；
 * 对应的 {@code kg_doc_chunk} 行被清理后，本行仍能展示出处。
 * {@code knowledgeId} 冗余在此用于按库统计；文档删除后本表保留。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_chat_message_citation")
public class ChatMessageCitation extends BaseEntity {

    /** 逻辑外键 → {@code kg_chat_message.id}（该行的 {@code role} 必须是 {@code ASSISTANT}），{@code message_id BIGINT NOT NULL}。 */
    @TableField("message_id")
    private Long messageId;

    /** 逻辑外键 → {@code kg_doc_chunk.id}，{@code chunk_id BIGINT}，可为 null：分块被清理后置空（{@code idx_cite_chunk} 只覆盖非 null 行）。 */
    @TableField("chunk_id")
    private Long chunkId;

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}（{@code idx_cite_doc}）。 */
    @TableField("doc_id")
    private Long docId;

    /** 逻辑外键 → {@code kg_doc_version.id}，{@code doc_version_id BIGINT NOT NULL}：当时那一版索引的坐标。 */
    @TableField("doc_version_id")
    private Long docVersionId;

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}（{@code idx_cite_knowledge}）。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /** 页码快照，{@code page_num INT}，{@code ck_cite_page CHECK (page_num IS NULL OR page_num >= 1)}；非分页文档为 null。 */
    @TableField("page_num")
    private Integer pageNum;

    /** 章节标题快照，{@code section_title VARCHAR(500)}，可为 null，超长由应用截断。分块表 {@code kg_doc_chunk.section_title} 是 TEXT，两处类型不同。 */
    @TableField("section_title")
    private String sectionTitle;

    /** 原文摘录快照，{@code excerpt TEXT NOT NULL}。 */
    private String excerpt;

    /**
     * 召回相似度，{@code score NUMERIC(6,5)}，取值 0~1
     * （{@code ck_cite_score CHECK (score >= 0 AND score <= 1)}），可为 null=未记录。
     * 口径是 {@code 1 - cosine_distance}，该值本身可能为负，落库前必须 clamp。
     */
    private BigDecimal score;

    /**
     * 消息内引用序号，1 起，{@code citation_no INT NOT NULL}，{@code ck_cite_no CHECK (citation_no >= 1)}，
     * 唯一约束 {@code uk_cite_no ON (message_id, citation_no)}——该索引不带软删谓词，
     * 所以已删引用的序号不能被复用。
     */
    @TableField("citation_no")
    private Integer citationNo;
}
