package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatSession;

/**
 * 对话会话（{@code kg_chat_session}）的 Service 接口。
 * <p>
 * 会话软删必须在同一事务内级联消息与引用，漏了会留下“会话已删、消息仍在”的脏数据。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatSessionService extends BaseService<ChatSession> {
}
