package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 期望命中的分块（{@code kg_eval_case_expect}）：一条用例可以有多个期望命中，各带期望排名。
 * <p>
 * 定位方式是“可空的外键 + 三个稳定锚点”：早期版本用一个 chunk_id 数组存期望命中，
 * 每次重建索引就全部失效。现在 {@code chunkId} 允许为 null，重建后靠
 * {@code docId + pageNum + contentSha256} 重新认领——所以标注时这三个锚点必须填全，
 * 否则用例在第一次重建索引后就再也对不上任何分块。
 * </p>
 * <p>
 * {@code expectRank} 是 1 基排名（旧列名 {@code rank} 是 SQL 保留字且没说基序），用例内唯一。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_eval_case_expect")
public class EvalCaseExpect extends BaseEntity {

    /** 逻辑外键 → {@code kg_eval_case.id}，{@code case_id BIGINT NOT NULL}；与 {@link #expectRank} 构成 {@code uk_expect_case_rank}（仅未删行）。 */
    @TableField("case_id")
    private Long caseId;

    /** 逻辑外键 → {@code kg_doc_chunk.id}，{@code chunk_id BIGINT}，可为 null：分块被清理后置空，此时靠其余三个锚点定位。 */
    @TableField("chunk_id")
    private Long chunkId;

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}（{@code idx_expect_doc}）。 */
    @TableField("doc_id")
    private Long docId;

    /** 页码锚点，{@code page_num INT}，{@code ck_expect_page CHECK (page_num IS NULL OR page_num >= 1)}；非分页文档为 null。 */
    @TableField("page_num")
    private Integer pageNum;

    /** 内容指纹锚点，{@code content_sha256 CHAR(64)}，可为 null；非 null 时由 {@code ck_expect_sha256 ~ '^[0-9a-f]{64}$'} 限定，与 {@code kg_doc_chunk.content_sha256} 同算法同语义。 */
    @TableField("content_sha256")
    private String contentSha256;

    /** 期望排名，1 基，{@code expect_rank INT NOT NULL DEFAULT 1}，{@code ck_expect_rank CHECK (expect_rank >= 1)}；用于 MRR 计算。 */
    @TableField("expect_rank")
    private Integer expectRank;
}
