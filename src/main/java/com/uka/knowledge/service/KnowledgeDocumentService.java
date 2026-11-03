package com.uka.knowledge.service;

import com.uka.knowledge.entity.KnowledgeDocument;

/**
 * 文档（{@code kg_document}）的 Service 接口。
 * <p>
 * current_version_id 的切换必须与旧版本分块清理在同一事务内，且只在新版本 index_status='DONE' 之后改指针。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgeDocumentService extends BaseService<KnowledgeDocument> {
}
