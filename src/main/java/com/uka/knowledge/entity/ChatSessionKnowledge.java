package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会话勾选的知识库（{@code kg_chat_session_knowledge}）：会话与知识库的多对多关联。
 * <p>
 * 检索前用它取 knowledgeIds。<em>查出来为空时必须直接拒答，不能退化成全库检索</em>——
 * “没勾选库”和“库里没查到”是两回事，混起来会让答案来自用户根本没授权的范围。
 * 解除勾选走软删，唯一索引只覆盖未删行，所以允许解除后重新勾选。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_chat_session_knowledge")
public class ChatSessionKnowledge extends BaseEntity {

    /** 逻辑外键 → {@code kg_chat_session.id}，{@code session_id BIGINT NOT NULL}。 */
    @TableField("session_id")
    private Long sessionId;

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}（{@code idx_session_kb_knowledge}）。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /** 选中顺序，0 起，{@code sort_no INT NOT NULL DEFAULT 0}，{@code ck_session_kb_sort CHECK (sort_no >= 0)}。 */
    @TableField("sort_no")
    private Integer sortNo;
}
