package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.ChatSessionKnowledge;
import com.uka.knowledge.mapper.ChatSessionKnowledgeMapper;
import com.uka.knowledge.service.ChatSessionKnowledgeService;
import org.springframework.stereotype.Service;

/**
 * 会话-知识库关联（{@code kg_chat_session_knowledge}）的 Service 实现。
 * <p>
 * 检索前用它取 knowledgeIds；结果为空时必须直接拒答，不能退化成全库检索。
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
public class ChatSessionKnowledgeServiceImpl extends BaseServiceImpl<ChatSessionKnowledgeMapper, ChatSessionKnowledge> implements ChatSessionKnowledgeService {
}
