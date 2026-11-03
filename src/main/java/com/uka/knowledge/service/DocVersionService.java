package com.uka.knowledge.service;

import com.uka.knowledge.entity.DocVersion;

/**
 * 文档索引版本（{@code kg_doc_version}）的 Service 接口。
 * <p>
 * 参与召回的条件是 index_status='DONE' 且被 kg_document.current_version_id 指向，两个条件缺一不可。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocVersionService extends BaseService<DocVersion> {
}
