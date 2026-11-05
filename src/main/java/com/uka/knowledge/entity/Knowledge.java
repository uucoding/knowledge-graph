package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库（{@code kg_knowledge}）：文档、分块、检索范围与权限的顶层容器。
 * 表名由 {@code @TableName} 钉住：注解带 value 时不叠加全局 {@code table-prefix}。
 * 库名全局唯一（{@code uk_knowledge_name}），不按归属方分组。
 * {@code kg_document}、{@code kg_doc_chunk}、{@code kg_chat_message_citation}、{@code kg_eval_*}
 * 都以 {@code knowledge_id} 指向本表；库里没有外键，删库不级联清理这些行。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_knowledge")
public class Knowledge extends BaseEntity {

    /**
     * 知识库名称，{@code name VARCHAR(100) NOT NULL}；全局唯一
     * （{@code uk_knowledge_name ON (name) WHERE NOT is_deleted}），仅约束未删行，
     * 因此可以“删掉再建同名”。重名抛 {@code DuplicateKeyException}。
     */
    private String name;

    /**
     * 归属主体类型，{@code business_type VARCHAR(20) NOT NULL}；取值 {@code DEPARTMENT}/{@code USER}，
     * 由 {@code ck_knowledge_business_type} 限定，新增取值必须先改数据库约束。
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 归属主体 ID，{@code business_id VARCHAR(64) NOT NULL}，配合 {@link #businessType} 解释：
     * {@code DEPARTMENT} 为部门 ID 字符串，{@code USER} 为 userId 字符串。
     * 与 {@code create_by}（BIGINT）比较时需由应用完成类型转换。
     */
    @TableField("business_id")
    private String businessId;

    /**
     * 是否对全员开放，{@code is_public BOOLEAN NOT NULL DEFAULT FALSE}。
     * 属性名是 {@code isPublic}（{@code public} 是 Java 关键字，不能直接用作字段名）；
     * {@code Boolean isPublic} 的 getter 为 {@code getIsPublic()}，推导列名恰为 {@code is_public}。
     */
    private Boolean isPublic;

    /** 知识库说明，{@code description TEXT}，可为 null。 */
    private String description;
}
