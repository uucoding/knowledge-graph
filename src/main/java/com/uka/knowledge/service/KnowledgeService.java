package com.uka.knowledge.service;

import com.uka.knowledge.entity.Knowledge;

/**
 * 知识库（{@code kg_knowledge}）的 Service 接口。
 * <p>
 * 库名全局唯一（uk_knowledge_name WHERE NOT is_deleted），重名会以 DuplicateKeyException 冒出；删掉后重建同名的库是允许的。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeService extends BaseService<Knowledge> {
}
