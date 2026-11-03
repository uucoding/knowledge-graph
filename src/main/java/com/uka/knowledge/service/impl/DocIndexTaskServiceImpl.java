package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.DocIndexTask;
import com.uka.knowledge.mapper.DocIndexTaskMapper;
import com.uka.knowledge.service.DocIndexTaskService;
import org.springframework.stereotype.Service;

/**
 * 索引任务（{@code kg_doc_index_task}）的 Service 实现。
 * <p>
 * uk_task_running 保证同一文档只有一个未完成任务；重试路径上撞它是预期行为，不是 bug。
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
public class DocIndexTaskServiceImpl extends BaseServiceImpl<DocIndexTaskMapper, DocIndexTask> implements DocIndexTaskService {
}
