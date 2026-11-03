package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatMessage;

/**
 * 对话消息（{@code kg_chat_message}）的 Mapper。
 * <p>
 * 排序一律用 seq_no，不要用雪花 id；message_count 与 last_active_time 要在插消息的同一事务内改。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
