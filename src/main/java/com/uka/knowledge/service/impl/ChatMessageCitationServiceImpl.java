package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.ChatMessageCitation;
import com.uka.knowledge.mapper.ChatMessageCitationMapper;
import com.uka.knowledge.service.ChatMessageCitationService;
import org.springframework.stereotype.Service;

/**
 * 引用来源快照（{@code kg_chat_message_citation}）的 Service 实现。
 * <p>
 * chunk_id 允许随分块清理置 null，但 docId/docVersionId/pageNum/excerpt 这些快照字段不得回填——它们的价值就在于是当时那一瞬间的固定值。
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
public class ChatMessageCitationServiceImpl extends BaseServiceImpl<ChatMessageCitationMapper, ChatMessageCitation> implements ChatMessageCitationService {
}
