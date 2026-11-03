package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.EvalResult;
import com.uka.knowledge.mapper.EvalResultMapper;
import com.uka.knowledge.service.EvalResultService;
import org.springframework.stereotype.Service;

/**
 * 评估结果（{@code kg_eval_result}）的 Service 实现。
 * <p>
 * hit 为 null 表示该用例跑挂了，既不算命中也不算未命中；统计时别把 null 塌成 false。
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
public class EvalResultServiceImpl extends BaseServiceImpl<EvalResultMapper, EvalResult> implements EvalResultService {
}
