package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.DocTask;
import com.uka.knowledge.mapper.DocTaskMapper;
import com.uka.knowledge.service.DocTaskService;
import org.springframework.stereotype.Service;

/**
 * 文档处理任务（{@code kg_doc_task}）的 Service 实现。
 * <p>
 * 审计列由 {@code MyMetaObjectHandler} 从 {@code SecurityUtils} 取当前线程身份：提交线程内即发起人，
 * 但将来的消费者工作线程拿不到请求上下文，须把发起人 id 随任务参数带过去并在工作线程内 setUserId。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class DocTaskServiceImpl extends BaseServiceImpl<DocTaskMapper, DocTask> implements DocTaskService {
}
