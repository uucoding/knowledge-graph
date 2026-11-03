package com.uka.knowledge.service;

import com.uka.knowledge.entity.ChatAnswerFeedback;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）的 Service 接口。
 * <p>
 * 一人对一条答案只有一条生效反馈（uk_feedback_msg_user WHERE NOT is_deleted）；取消用软删，不要往 feedback 里塞 0。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface ChatAnswerFeedbackService extends BaseService<ChatAnswerFeedback> {
}
