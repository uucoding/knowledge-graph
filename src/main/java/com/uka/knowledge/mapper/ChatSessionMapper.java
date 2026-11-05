package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatSession;

/**
 * 对话会话（{@code kg_chat_session}）的 Mapper。
 * <p>
 * 会话软删必须在同一事务内级联消息与引用，漏了会留下“会话已删、消息仍在”的脏数据。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}
