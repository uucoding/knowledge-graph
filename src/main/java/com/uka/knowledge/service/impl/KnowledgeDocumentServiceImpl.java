package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.KnowledgeDocument;
import com.uka.knowledge.mapper.KnowledgeDocumentMapper;
import com.uka.knowledge.service.KnowledgeDocumentService;
import org.springframework.stereotype.Service;

/**
 * 文档（{@code kg_document}）的 Service 实现。
 * <p>
 * current_version_id 的切换必须与旧版本分块清理在同一事务内，且只在新版本 index_status='DONE' 之后改指针。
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
public class KnowledgeDocumentServiceImpl extends BaseServiceImpl<KnowledgeDocumentMapper, KnowledgeDocument> implements KnowledgeDocumentService {
}
