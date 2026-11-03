package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatMessage;

/**
 * 对话消息（{@code kg_chat_message}）的 Service 接口。
 * <p>
 * 排序一律用 seq_no，不要用雪花 id；message_count 与 last_active_time 要在插消息的同一事务内改。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageService extends BaseService<ChatMessage> {
}
