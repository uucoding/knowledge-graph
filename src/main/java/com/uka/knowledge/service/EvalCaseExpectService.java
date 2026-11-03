package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalCaseExpect;

/**
 * 期望命中分块（{@code kg_eval_case_expect}）的 Service 接口。
 * <p>
 * 重建索引后靠 doc_id + page_num + content_sha256 重新认领 chunk_id，所以这三个锚点写入时必须填全。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseExpectService extends BaseService<EvalCaseExpect> {
}
