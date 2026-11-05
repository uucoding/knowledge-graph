package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.Knowledge;
import com.uka.knowledge.mapper.KnowledgeMapper;
import com.uka.knowledge.service.KnowledgeService;
import org.springframework.stereotype.Service;

/**
 * 知识库（{@code kg_knowledge}）的 Service 实现。
 * <p>
 * 库名全局唯一（uk_knowledge_name WHERE NOT is_deleted），重名会以 DuplicateKeyException 冒出；删掉后重建同名的库是允许的。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class KnowledgeServiceImpl extends BaseServiceImpl<KnowledgeMapper, Knowledge> implements KnowledgeService {
}
