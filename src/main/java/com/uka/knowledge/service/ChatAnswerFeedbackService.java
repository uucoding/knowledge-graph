package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatAnswerFeedback;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）的 Service 接口。
 * <p>
 * 一人对一条答案只有一条生效反馈（uk_feedback_msg_user WHERE NOT is_deleted）；取消反馈即软删该行。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatAnswerFeedbackService extends BaseService<ChatAnswerFeedback> {
}
