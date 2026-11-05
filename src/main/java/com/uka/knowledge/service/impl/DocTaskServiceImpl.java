package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.DocTask;
import com.uka.knowledge.mapper.DocTaskMapper;
import com.uka.knowledge.service.DocTaskService;
import org.springframework.stereotype.Service;

/**
 * 文档处理任务（{@code kg_doc_task}）的 Service 实现。
 * <p>
 * 审计列的身份取自 {@code SecurityUtils} 的当前线程值；消费者工作线程没有请求上下文，
 * 需把发起人 id 随任务参数带过去并在工作线程内 {@code setUserId}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class DocTaskServiceImpl extends BaseServiceImpl<DocTaskMapper, DocTask> implements DocTaskService {
}
