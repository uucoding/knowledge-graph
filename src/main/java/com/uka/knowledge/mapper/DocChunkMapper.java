package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.DocChunk;

/**
 * 文档分块与向量（{@code kg_doc_chunk}）的 Mapper。
 * <p>
 * 全库唯一的向量表。embedding 默认不查（select=false），需要时显式点名；批量写入用 saveBatch(list, 500)——每个向量行都要进 HNSW 图，单事务行数越多越慢。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocChunkMapper extends BaseMapper<DocChunk> {
}
