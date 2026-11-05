package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.EvalRun;
import com.uka.knowledge.mapper.EvalRunMapper;
import com.uka.knowledge.service.EvalRunService;
import org.springframework.stereotype.Service;

/**
 * 评估批次（{@code kg_eval_run}）的 Service 实现。
 * <p>
 * config 是 JSONB NOT NULL，写入必须带配置快照。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class EvalRunServiceImpl extends BaseServiceImpl<EvalRunMapper, EvalRun> implements EvalRunService {
}
