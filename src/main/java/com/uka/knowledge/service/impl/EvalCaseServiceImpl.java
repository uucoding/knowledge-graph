package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.EvalCase;
import com.uka.knowledge.mapper.EvalCaseMapper;
import com.uka.knowledge.service.EvalCaseService;
import org.springframework.stereotype.Service;

/**
 * 评估用例（{@code kg_eval_case}）的 Service 实现。
 * <p>
 * 用例软删后历史 kg_eval_result 仍引用它，结果行不随用例删除。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class EvalCaseServiceImpl extends BaseServiceImpl<EvalCaseMapper, EvalCase> implements EvalCaseService {
}
