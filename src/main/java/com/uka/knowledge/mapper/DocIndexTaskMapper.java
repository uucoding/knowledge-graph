package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.DocIndexTask;

/**
 * 索引任务（{@code kg_doc_index_task}）的 Mapper。
 * <p>
 * uk_task_running 保证同一文档只有一个未完成任务；重试路径上撞它是预期行为，不是 bug。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocIndexTaskMapper extends BaseMapper<DocIndexTask> {
}
