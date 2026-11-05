package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.ChatSession;
import com.uka.knowledge.mapper.ChatSessionMapper;
import com.uka.knowledge.service.ChatSessionService;
import org.springframework.stereotype.Service;

/**
 * 对话会话（{@code kg_chat_session}）的 Service 实现。
 * <p>
 * 会话软删必须在同一事务内级联消息与引用，漏了会留下“会话已删、消息仍在”的脏数据。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class ChatSessionServiceImpl extends BaseServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {
}
