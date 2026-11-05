package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.KnowledgePermission;

/**
 * 知识库授权（{@code kg_knowledge_permission}）的 Mapper。
 * <p>
 * 撤销授权是软删（置 is_deleted = true）；因 uk_perm_grant 带 NOT is_deleted 谓词，同一主体可以反复授予→撤销→再授予。
 * </p>
 * <p>
 * SQL 全部来自 {@code BaseMapper}，本期不加自定义语句；由 {@code MybatisPlusConfig} 的 {@code @MapperScan} 注册，接口上不标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgePermissionMapper extends BaseMapper<KnowledgePermission> {
}
