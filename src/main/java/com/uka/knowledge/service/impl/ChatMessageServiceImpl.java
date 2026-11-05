package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.ChatMessage;
import com.uka.knowledge.mapper.ChatMessageMapper;
import com.uka.knowledge.service.ChatMessageService;
import org.springframework.stereotype.Service;

/**
 * 对话消息（{@code kg_chat_message}）的 Service 实现。
 * <p>
 * 排序一律用 seq_no，不要用雪花 id；message_count 与 last_active_time 要在插消息的同一事务内改。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class ChatMessageServiceImpl extends BaseServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {
}
