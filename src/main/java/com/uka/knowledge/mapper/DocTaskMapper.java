package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.DocTask;

/**
 * 文档处理任务（{@code kg_doc_task}）的 Mapper。
 * <p>
 * uk_task_running 保证同一文档只有一个未完成任务；重试路径上撞它是预期行为，不是 bug。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocTaskMapper extends BaseMapper<DocTask> {
}
