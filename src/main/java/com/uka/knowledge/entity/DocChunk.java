package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.uka.knowledge.handler.PgVectorTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文档分块（{@code kg_doc_chunk}）：最小检索单元，同时是全库唯一的向量存储本体。
 * <p>
 * <b>{@code autoResultMap = true} 不能删</b>：{@link PgVectorTypeHandler} 挂在 {@code (Class)} 构造器上，
 * 只有开启自动结果映射才参与 SELECT；否则向量写得进去、读出来恒为 null。
 * </p>
 * <p>
 * <b>{@code select = false} 的理由</b>：1024 维向量的文本形式约 4KB/行，列表与上下文拼接都不需要它。
 * 该选项只影响 SELECT 列表，不影响 INSERT——本列 NOT NULL，传 null 会炸在数据库。
 * 需要向量时用 {@code lambdaQuery().select(DocChunk::getEmbedding)} 显式点名。
 * </p>
 * <p>
 * <b>维度与模型</b>：{@code embedding} 的维度由列定义 {@code VECTOR(1024)} 锁死，
 * {@code application.yml} 里 Spring AI 的 {@code dimensions} 配置对本表不生效；
 * 换 embedding 模型必须全量重建，写入维度不符由数据库当场拒绝。
 * </p>
 * <p>
 * <b>冗余 {@code knowledge_id} 的理由</b>：检索必须先按库过滤再取 topK，
 * 否则 pgvector 的 HNSW 会在过滤后丢召回（实测 20 个库时 top20 只覆盖 10 个库，
 * 把 {@code hnsw.ef_search} 从 20 调到 400 也不改善），所以把这一列摊平到分块行。
 * </p>
 * <p>
 * <b>生命周期</b>：分块随索引重建而失效，历史引用（{@code kg_chat_message_citation}）与评估用例
 * （{@code kg_eval_case_expect}）都不得只靠本表主键定位，要靠 {@code doc_id + page_num + content_sha256}
 * 重新认领。HNSW 是全量索引，软删行仍留在图里，检索 SQL 必须自己带 {@code NOT is_deleted} 谓词。
 * 本表没有全文检索列：{@code to_tsvector('simple')} 在 PG16 下会把整句中文切成 1 个 token，
 * 查“图谱”“构建”都是 0 行，中文按词检索靠它做不到。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "kg_doc_chunk", autoResultMap = true)
public class DocChunk extends BaseEntity {

    /** 逻辑外键 → {@code kg_document.id}，{@code doc_id BIGINT NOT NULL}（{@code idx_chunk_doc}）。 */
    @TableField("doc_id")
    private Long docId;

    /** 逻辑外键 → {@code kg_doc_version.id}，{@code doc_version_id BIGINT NOT NULL}；与 {@link #chunkIndex} 构成 {@code uk_chunk_version}。 */
    @TableField("doc_version_id")
    private Long docVersionId;

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}（{@code idx_chunk_knowledge}）；必须与所属文档的库一致。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /**
     * 版本内分块顺序，0 起，{@code chunk_index INT NOT NULL}，{@code ck_chunk_index CHECK (chunk_index >= 0)}；
     * 与 {@code docVersionId} 构成 {@code uk_chunk_version ON (doc_version_id, chunk_index)}——
     * 该索引不带软删谓词，是全表唯一。
     */
    @TableField("chunk_index")
    private Integer chunkIndex;

    /** 分块原文，{@code content TEXT NOT NULL}；检索结果与答案上下文直接取这一列。 */
    private String content;

    /**
     * 分块向量，{@code embedding VECTOR(1024) NOT NULL}；Java 类型 {@code float[]}，
     * 由 {@link PgVectorTypeHandler} 与 pgvector 文本形式互转。默认不出现在 SELECT 结果里（原因见类注释）。
     */
    @TableField(value = "embedding", typeHandler = PgVectorTypeHandler.class, select = false)
    private float[] embedding;

    /** 产出本行向量的模型名，{@code embedding_model VARCHAR(64) NOT NULL}；应与所属版本的同名列一致。 */
    @TableField("embedding_model")
    private String embeddingModel;

    /** 来源页码，{@code page_num INT}，{@code ck_chunk_page CHECK (page_num IS NULL OR page_num >= 1)}；PDF 从 1 起，非分页文档（txt/md）为 null。 */
    @TableField("page_num")
    private Integer pageNum;

    /** 章节/标题路径，{@code section_title TEXT}，可为 null 或空串。 */
    @TableField("section_title")
    private String sectionTitle;

    /** 本块 token 估算值，{@code token_count INT NOT NULL DEFAULT 0}，{@code ck_chunk_token CHECK (token_count >= 0)}。 */
    @TableField("token_count")
    private Integer tokenCount;

    /** 正文指纹，{@code content_sha256 CHAR(64) NOT NULL}，格式由 {@code ck_chunk_sha256 ~ '^[0-9a-f]{64}$'} 限定（小写十六进制）。 */
    @TableField("content_sha256")
    private String contentSha256;
}
