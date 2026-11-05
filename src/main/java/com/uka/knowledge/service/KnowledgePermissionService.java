package com.uka.knowledge.service;

import com.uka.knowledge.entity.KnowledgePermission;

/**
 * 知识库授权（{@code kg_knowledge_permission}）的 Service 接口。
 * <p>
 * 撤销授权是软删（置 is_deleted = true）；因 uk_perm_grant 带 NOT is_deleted 谓词，同一主体可以反复授予→撤销→再授予。
 * </p>
 * <p>
 * 单表 CRUD、分页与 {@code removeByIdWithFill} 由 {@code BaseService} 提供，本期不预置业务方法。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public interface KnowledgePermissionService extends BaseService<KnowledgePermission> {
}
