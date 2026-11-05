package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalResult;

/**
 * 评估结果（{@code kg_eval_result}）的 Service 接口。
 * <p>
 * hit 为 null 表示该用例跑挂了，既不算命中也不算未命中；统计时别把 null 塌成 false。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalResultService extends BaseService<EvalResult> {
}
