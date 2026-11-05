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
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class KnowledgeDocumentServiceImpl extends BaseServiceImpl<KnowledgeDocumentMapper, KnowledgeDocument> implements KnowledgeDocumentService {
}
