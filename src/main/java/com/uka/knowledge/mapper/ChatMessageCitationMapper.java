package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatMessageCitation;

/**
 * 引用来源快照（{@code kg_chat_message_citation}）的 Mapper。
 * <p>
 * chunk_id 允许随分块清理置 null，但 docId/docVersionId/pageNum/excerpt 这些快照字段不得回填——它们的价值就在于是当时那一瞬间的固定值。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatMessageCitationMapper extends BaseMapper<ChatMessageCitation> {
}
