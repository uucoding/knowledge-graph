package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.Knowledge;

/**
 * 知识库（{@code kg_knowledge}）的 Mapper。
 * <p>
 * 库名全局唯一（uk_knowledge_name WHERE NOT is_deleted），重名会以 DuplicateKeyException 冒出；删掉后重建同名的库是允许的。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeMapper extends BaseMapper<Knowledge> {
}
