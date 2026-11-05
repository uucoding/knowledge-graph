package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalCase;

/**
 * 评估用例（{@code kg_eval_case}）的 Mapper。
 * <p>
 * 用例软删后历史 kg_eval_result 仍引用它，结果行不随用例删除。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseMapper extends BaseMapper<EvalCase> {
}
