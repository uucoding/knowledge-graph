package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalResult;

/**
 * 评估结果（{@code kg_eval_result}）的 Mapper。
 * <p>
 * hit 为 null 表示该用例跑挂了，既不算命中也不算未命中；统计时别把 null 塌成 false。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalResultMapper extends BaseMapper<EvalResult> {
}
