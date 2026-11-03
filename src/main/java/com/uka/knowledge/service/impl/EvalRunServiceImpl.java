package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.EvalRun;
import com.uka.knowledge.mapper.EvalRunMapper;
import com.uka.knowledge.service.EvalRunService;
import org.springframework.stereotype.Service;

/**
 * 评估批次（{@code kg_eval_run}）的 Service 实现。
 * <p>
 * config 是 JSONB NOT NULL：没有配置快照的批次不可复现，宁可插入报错也不要留空。
 * </p>
 * <p>
 * 需要依赖注入时用 {@code @RequiredArgsConstructor} + final 字段，不要字段注入；
 * 跨表的“同一事务内完成”约定必须由具体方法自己标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class EvalRunServiceImpl extends BaseServiceImpl<EvalRunMapper, EvalRun> implements EvalRunService {
}
