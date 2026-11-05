package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）：点赞/点踩，用于答案效果评估；反馈只存在本表。
 * {@code ck_feedback_value} 接受 1/-1，取消反馈是软删本行；唯一索引 {@code uk_feedback_msg_user}
 * 只覆盖未删行，因此撤销后可以再次反馈。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_chat_answer_feedback")
public class ChatAnswerFeedback extends BaseEntity {

    /** 逻辑外键 → {@code kg_chat_message.id}（该行的 {@code role} 必须是 {@code ASSISTANT}），{@code message_id BIGINT NOT NULL}。 */
    @TableField("message_id")
    private Long messageId;

    /** 反馈人（雪花 userId），{@code user_id BIGINT NOT NULL}；与 {@code createBy} 组成 {@code uk_feedback_msg_user}（仅未删行）。 */
    @TableField("user_id")
    private Long userId;

    /**
     * 反馈值，{@code feedback SMALLINT NOT NULL}，只能是 {@code 1}=有用 / {@code -1}=无用
     * （{@code ck_feedback_value}）。它不是布尔开关，所以类型是 Integer；
     * “没表过态”由软删表达，不允许写 0。
     */
    private Integer feedback;

    /** 文字反馈，{@code remark TEXT}，可为 null。列名不叫 {@code comment}，以免与 SQL 注释语句混淆。 */
    private String remark;
}
