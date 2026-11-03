package com.uka.knowledge.mapper;

import com.uka.knowledge.entity.KnowledgePermission;

/**
 * 知识库授权（{@code kg_knowledge_permission}）的 Mapper。
 * <p>
 * 撤销授权是软删（置 is_deleted = true）；因 uk_perm_grant 带 NOT is_deleted 谓词，同一主体可以反复授予→撤销→再授予。
 * </p>
 * <p>
 * 本期不加自定义 SQL：单表读写、分页与带审计的逻辑删除都由 {@code BaseMapper} 提供。
 * 注册方式是 {@code MybatisPlusConfig} 上的 {@code @MapperScan}，不要再给接口标 {@code @Mapper}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgePermissionMapper extends BaseMapper<KnowledgePermission> {
}
