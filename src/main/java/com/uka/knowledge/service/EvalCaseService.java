package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalCase;

/**
 * 评估用例（{@code kg_eval_case}）的 Service 接口。
 * <p>
 * 用例软删后历史 kg_eval_result 仍引用它，结果不随用例删除，否则趋势里会出现凭空消失的样本。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseService extends BaseService<EvalCase> {
}
