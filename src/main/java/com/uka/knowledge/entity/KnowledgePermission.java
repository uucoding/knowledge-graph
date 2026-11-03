package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库授权（{@code kg_knowledge_permission}）：一行 = 一个主体对一个知识库的一种权限。
 * <p>
 * 撤销授权是 UPDATE 置软删，不物理删，保留“授予过又被撤销”的留痕；唯一索引只覆盖未删行，
 * 因此同一主体可以反复授予→撤销→再授予。
 * </p>
 * <p>
 * 权限级别的包含关系（ADMIN&gt;WRITE&gt;READ）由应用实现：表里只存被授予的那一级，
 * “有 ADMIN 但没有单独的 READ 行”是正常数据，判定时必须自己展开包含关系。
 * 本表也不含部门树，{@code DEPARTMENT} 记录要落到具体人由应用或身份源展开。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_knowledge_permission")
public class KnowledgePermission extends BaseEntity {

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}；一个库可有多行授权。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /**
     * 被授予主体类型，{@code business_type VARCHAR(20) NOT NULL}；
     * {@code DEPARTMENT}=整个部门，{@code USER}=单个人；由 {@code ck_perm_business_type} 限定。
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 被授予主体 ID，{@code business_id VARCHAR(64) NOT NULL}（多态，含义随 {@link #businessType}）；
     * 是 userId 的字符串形式或部门 ID 原样字符串。
     */
    @TableField("business_id")
    private String businessId;

    /**
     * 权限级别，{@code permission VARCHAR(10) NOT NULL}；取值 {@code READ}/{@code WRITE}/{@code ADMIN}，
     * 由 {@code ck_perm_permission} 限定。与 {@code knowledgeId + businessType + businessId}
     * 构成 {@code uk_perm_grant}（仅未删行）。
     */
    private String permission;
}
