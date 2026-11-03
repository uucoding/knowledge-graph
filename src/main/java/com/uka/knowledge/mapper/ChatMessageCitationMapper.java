package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatMessageCitation;

/**
 * 引用来源快照（{@code kg_chat_message_citation}）的 Mapper。
 * <p>
 * chunk_id 允许随分块清理置 null，但 docId/docVersionId/pageNum/excerpt 这些快照字段不得回填——它们的价值就在于是当时那一瞬间的固定值。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageCitationMapper extends BaseMapper<ChatMessageCitation> {
}
