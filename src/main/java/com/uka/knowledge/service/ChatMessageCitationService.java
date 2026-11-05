package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatMessageCitation;

/**
 * 引用来源快照（{@code kg_chat_message_citation}）的 Service 接口。
 * <p>
 * chunk_id 允许随分块清理置 null，但 docId/docVersionId/pageNum/excerpt 这些快照字段不得回填——它们的价值就在于是当时那一瞬间的固定值。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageCitationService extends BaseService<ChatMessageCitation> {
}
