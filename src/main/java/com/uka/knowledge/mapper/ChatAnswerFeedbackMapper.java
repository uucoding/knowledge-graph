package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.ChatAnswerFeedback;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）的 Mapper。
 * <p>
 * 一人对一条答案只有一条生效反馈（uk_feedback_msg_user WHERE NOT is_deleted）；取消用软删，不要往 feedback 里塞 0。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatAnswerFeedbackMapper extends BaseMapper<ChatAnswerFeedback> {
}
