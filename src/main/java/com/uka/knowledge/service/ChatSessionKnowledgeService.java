package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatSessionKnowledge;

/**
 * 会话-知识库关联（{@code kg_chat_session_knowledge}）的 Service 接口。
 * <p>
 * 检索前用它取 knowledgeIds；结果为空时必须直接拒答，不能退化成全库检索。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatSessionKnowledgeService extends BaseService<ChatSessionKnowledge> {
}
