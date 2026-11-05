package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalRun;

/**
 * 评估批次（{@code kg_eval_run}）的 Mapper。
 * <p>
 * config 是 JSONB NOT NULL，写入必须带配置快照。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalRunMapper extends BaseMapper<EvalRun> {
}
