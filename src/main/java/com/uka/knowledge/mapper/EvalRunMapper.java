package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalRun;

/**
 * 评估批次（{@code kg_eval_run}）的 Mapper。
 * <p>
 * config 是 JSONB NOT NULL：没有配置快照的批次不可复现，宁可插入报错也不要留空。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalRunMapper extends BaseMapper<EvalRun> {
}
