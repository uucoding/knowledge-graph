package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.DocVersion;

/**
 * 文档索引版本（{@code kg_doc_version}）的 Mapper。
 * <p>
 * 参与召回的条件是 index_status='DONE' 且被 kg_document.current_version_id 指向，两个条件缺一不可。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface DocVersionMapper extends BaseMapper<DocVersion> {
}
