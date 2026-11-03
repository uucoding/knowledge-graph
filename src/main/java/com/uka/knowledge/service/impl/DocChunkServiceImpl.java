package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.DocChunk;
import com.uka.knowledge.mapper.DocChunkMapper;
import com.uka.knowledge.service.DocChunkService;
import org.springframework.stereotype.Service;

/**
 * 文档分块与向量（{@code kg_doc_chunk}）的 Service 实现。
 * <p>
 * 全库唯一的向量表。embedding 默认不查（select=false），需要时显式点名；批量写入用 saveBatch(list, 500)——每个向量行都要进 HNSW 图，单事务行数越多越慢。
 * </p>
 * <p>
 * 需要依赖注入时用 {@code @RequiredArgsConstructor} + final 字段，不要字段注入；
 * 跨表的“同一事务内完成”约定必须由具体方法自己标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class DocChunkServiceImpl extends BaseServiceImpl<DocChunkMapper, DocChunk> implements DocChunkService {
}
