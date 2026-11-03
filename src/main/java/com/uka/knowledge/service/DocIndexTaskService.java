package com.uka.knowledge.service;

import com.uka.knowledge.entity.DocIndexTask;

/**
 * 索引任务（{@code kg_doc_index_task}）的 Service 接口。
 * <p>
 * uk_task_running 保证同一文档只有一个未完成任务；重试路径上撞它是预期行为，不是 bug。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocIndexTaskService extends BaseService<DocIndexTask> {
}
