package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.EvalCaseExpect;
import com.uka.knowledge.mapper.EvalCaseExpectMapper;
import com.uka.knowledge.service.EvalCaseExpectService;
import org.springframework.stereotype.Service;

/**
 * 期望命中分块（{@code kg_eval_case_expect}）的 Service 实现。
 * <p>
 * 重建索引后靠 doc_id + page_num + content_sha256 重新认领 chunk_id，所以这三个锚点写入时必须填全。
 * </p>
 * <p>
 * 依赖注入用 {@code @RequiredArgsConstructor} + final 字段；事务由具体方法自标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class EvalCaseExpectServiceImpl extends BaseServiceImpl<EvalCaseExpectMapper, EvalCaseExpect> implements EvalCaseExpectService {
}
