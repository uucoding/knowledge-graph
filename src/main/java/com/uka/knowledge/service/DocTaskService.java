package com.uka.knowledge.service;

import com.uka.knowledge.entity.DocTask;

/**
 * 文档处理任务（{@code kg_doc_task}）的 Service 接口。
 * <p>
 * uk_task_running 保证同一文档只有一个未完成任务；重试路径上撞它是预期行为，不是 bug。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocTaskService extends BaseService<DocTask> {
}
