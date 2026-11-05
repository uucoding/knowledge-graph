package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatAnswerFeedback;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）的 Mapper。
 * <p>
 * 一人对一条答案只有一条生效反馈（uk_feedback_msg_user WHERE NOT is_deleted）；取消反馈即软删该行。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatAnswerFeedbackMapper extends BaseMapper<ChatAnswerFeedback> {
}
