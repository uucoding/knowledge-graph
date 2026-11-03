package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatMessageCitation;

/**
 * 引用来源快照（{@code kg_chat_message_citation}）的 Service 接口。
 * <p>
 * chunk_id 允许随分块清理置 null，但 docId/docVersionId/pageNum/excerpt 这些快照字段不得回填——它们的价值就在于是当时那一瞬间的固定值。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageCitationService extends BaseService<ChatMessageCitation> {
}
