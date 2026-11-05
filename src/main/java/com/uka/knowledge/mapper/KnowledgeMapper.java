package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.Knowledge;

/**
 * 知识库（{@code kg_knowledge}）的 Mapper。
 * <p>
 * 库名全局唯一（uk_knowledge_name WHERE NOT is_deleted），重名会以 DuplicateKeyException 冒出；删掉后重建同名的库是允许的。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeMapper extends BaseMapper<Knowledge> {
}
