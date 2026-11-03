package com.uka.knowledge.service;

import com.uka.knowledge.entity.EvalRun;

/**
 * 评估批次（{@code kg_eval_run}）的 Service 接口。
 * <p>
 * config 是 JSONB NOT NULL：没有配置快照的批次不可复现，宁可插入报错也不要留空。
 * </p>
 * <p>
 * 继承 {@code BaseService} 后即拥有单表 CRUD、分页与 {@code removeByIdWithFill}；本期不预置业务方法。
 * 将来加方法时写在本接口与对应实现里，不要往 {@code BaseService} 塞——基类只放跨表通用的东西。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalRunService extends BaseService<EvalRun> {
}
