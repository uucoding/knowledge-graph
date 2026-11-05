package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalResult;

/**
 * 评估结果（{@code kg_eval_result}）的 Mapper。
 * <p>
 * hit 为 null 表示该用例跑挂了，既不算命中也不算未命中；统计时别把 null 塌成 false。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalResultMapper extends BaseMapper<EvalResult> {
}
