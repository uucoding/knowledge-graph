package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.EvalCaseExpect;

/**
 * 期望命中分块（{@code kg_eval_case_expect}）的 Mapper。
 * <p>
 * 重建索引后靠 doc_id + page_num + content_sha256 重新认领 chunk_id，所以这三个锚点写入时必须填全。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface EvalCaseExpectMapper extends BaseMapper<EvalCaseExpect> {
}
