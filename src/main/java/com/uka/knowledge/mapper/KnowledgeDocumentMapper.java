package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.KnowledgeDocument;

/**
 * 文档（{@code kg_document}）的 Mapper。
 * <p>
 * current_version_id 的切换必须与旧版本分块清理在同一事务内，且只在新版本 index_status='DONE' 之后改指针。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeDocumentMapper extends BaseMapper<KnowledgeDocument> {
}
