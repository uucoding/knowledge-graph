package com.uka.knowledge.service.impl;

import com.uka.knowledge.entity.KnowledgePermission;
import com.uka.knowledge.mapper.KnowledgePermissionMapper;
import com.uka.knowledge.service.KnowledgePermissionService;
import org.springframework.stereotype.Service;

/**
 * 知识库授权（{@code kg_knowledge_permission}）的 Service 实现。
 * <p>
 * 撤销授权是软删（置 is_deleted = true）；因 uk_perm_grant 带 NOT is_deleted 谓词，同一主体可以反复授予→撤销→再授予。
 * </p>
 * <p>
 * 需要依赖注入时用 {@code @RequiredArgsConstructor} + final 字段，不要字段注入；
 * 跨表的“同一事务内完成”约定必须由具体方法自己标 {@code @Transactional}，基类不带事务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Service
public class KnowledgePermissionServiceImpl extends BaseServiceImpl<KnowledgePermissionMapper, KnowledgePermission> implements KnowledgePermissionService {
}
