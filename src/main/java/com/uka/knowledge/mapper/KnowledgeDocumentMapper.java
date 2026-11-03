package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.KnowledgeDocument;

/**
 * 文档（{@code kg_document}）的 Mapper。
 * <p>
 * current_version_id 的切换必须与旧版本分块清理在同一事务内，且只在新版本 index_status='DONE' 之后改指针。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeDocumentMapper extends BaseMapper<KnowledgeDocument> {
}
