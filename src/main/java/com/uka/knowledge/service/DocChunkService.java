package com.uka.knowledge.service;

import com.uka.knowledge.entity.DocChunk;

/**
 * 文档分块与向量（{@code kg_doc_chunk}）的 Service 接口。
 * <p>
 * 全库唯一的向量表。embedding 默认不查（select=false），需要时显式点名；批量写入用 saveBatch(list, 500)——每个向量行都要进 HNSW 图，单事务行数越多越慢。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocChunkService extends BaseService<DocChunk> {
}
