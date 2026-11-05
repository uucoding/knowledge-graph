package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalCase;

/**
 * 评估用例（{@code kg_eval_case}）的 Service 接口。
 * <p>
 * 用例软删后历史 kg_eval_result 仍引用它，结果行不随用例删除。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseService extends BaseService<EvalCase> {
}
