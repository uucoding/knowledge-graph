package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalRun;

/**
 * 评估批次（{@code kg_eval_run}）的 Service 接口。
 * <p>
 * config 是 JSONB NOT NULL，写入必须带配置快照。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalRunService extends BaseService<EvalRun> {
}
