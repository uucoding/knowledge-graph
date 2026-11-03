package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）：点赞/点踩，用于答案效果评估。
 * <p>
 * 反馈的唯一来源是本表：早期版本在消息行上也放过一个 {@code feedback} 列，两处都能写必然出现双写矛盾。
 * </p>
 * <p>
 * “取消反馈”用软删表达，不用 0 表达——{@code ck_feedback_value} 只接受 1/-1，
 * 而唯一索引只覆盖未删行，所以撤销后可以再反馈。
 * </p>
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
