package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatSessionKnowledge;

/**
 * 会话-知识库关联（{@code kg_chat_session_knowledge}）的 Mapper。
 * <p>
 * 检索前用它取 knowledgeIds；结果为空时必须直接拒答，不能退化成全库检索。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatSessionKnowledgeMapper extends BaseMapper<ChatSessionKnowledge> {
}
