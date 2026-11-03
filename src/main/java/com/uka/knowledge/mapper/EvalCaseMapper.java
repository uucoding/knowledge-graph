package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalCase;

/**
 * 评估用例（{@code kg_eval_case}）的 Mapper。
 * <p>
 * 用例软删后历史 kg_eval_result 仍引用它，结果不随用例删除，否则趋势里会出现凭空消失的样本。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseMapper extends BaseMapper<EvalCase> {
}
