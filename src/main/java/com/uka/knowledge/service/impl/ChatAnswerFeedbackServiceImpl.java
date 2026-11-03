package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.ChatAnswerFeedback;
import com.uka.knowledge.mapper.ChatAnswerFeedbackMapper;
import com.uka.knowledge.service.ChatAnswerFeedbackService;
import org.springframework.stereotype.Service;

/**
 * 答案反馈（{@code kg_chat_answer_feedback}）的 Service 实现。
 * <p>
 * 一人对一条答案只有一条生效反馈（uk_feedback_msg_user WHERE NOT is_deleted）；取消用软删，不要往 feedback 里塞 0。
 * </p>
 * <p>
 * 需要依赖注入时用 {@code @RequiredArgsConstructor} + final 字段，不要字段注入；
 * 跨表的“同一事务内完成”约定必须由具体方法自己标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class ChatAnswerFeedbackServiceImpl extends BaseServiceImpl<ChatAnswerFeedbackMapper, ChatAnswerFeedback> implements ChatAnswerFeedbackService {
}
