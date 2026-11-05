package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatSessionKnowledge;

/**
 * 会话-知识库关联（{@code kg_chat_session_knowledge}）的 Mapper。
 * <p>
 * 检索前用它取 knowledgeIds；结果为空时必须直接拒答，不能退化成全库检索。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatSessionKnowledgeMapper extends BaseMapper<ChatSessionKnowledge> {
}
