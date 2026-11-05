package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 16 张 {@code kg_*} 表的公共列：主键、四个审计列、软删列；业务列在各自实体里。
 * 库内不放触发器与函数，{@code create_by/create_time/update_by/update_time} 与软删初值由
 * {@code MyMetaObjectHandler} 在同一笔写入里填；{@code create_by/update_by} 没有数据库默认值。
 * 时间列是 {@code TIMESTAMP}（不带时区），时区在 {@code application.yml}、{@code pom.xml} 的
 * {@code jvmArguments} 与 surefire {@code argLine} 三处钉成 Asia/Shanghai。
 * {@code logic-delete-field} 配的是属性名 {@code deleted}，注解的 {@code value/delval} 是 {@code false}/{@code true}
 * （列是 PG BOOLEAN）。这些约定的完整口径见 AGENTS.md。
 * 子类写法：{@code @Data} + {@code @EqualsAndHashCode(callSuper = true)} + {@code @TableName("kg_xxx")}。
 *
 * @author uka
 * @version 1.0
 */
@Data
@NoArgsConstructor
public abstract class BaseEntity {

    /** 主键，{@code id BIGINT NOT NULL}（{@code pk_kg_xxx}）；值由应用侧雪花算法产生，数据库无序列/自增。 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 创建人（雪花 userId），{@code create_by BIGINT NOT NULL}，无数据库默认值；
     * insert 时由填充器写入，无身份上下文时为 SYSTEM=0。各表的业务语义见对应子类的类注释。
     */
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 创建时间，{@code create_time TIMESTAMP NOT NULL DEFAULT now()}，写入后不再变更；
     * {@code TIMESTAMP} 不带时区，时区前提见类注释。
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 最后操作人，{@code update_by BIGINT NOT NULL}，无数据库默认值；insert 与 update 都改写，
     * 逻辑删除也算一次操作（须走 {@code removeByIdWithFill(entity)}，传 id 的删除不填）。
     */
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

    /**
     * 最后更新时间，{@code update_time TIMESTAMP NOT NULL DEFAULT now()}，由填充器写入，
     * 业务代码不要手工赋值；{@code TIMESTAMP} 不带时区，时区前提见类注释。
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志，列名 {@code is_deleted BOOLEAN NOT NULL DEFAULT FALSE}：
     * {@code false}=正常，{@code true}=已删除。属性名去掉 {@code is} 前缀，列名由
     * {@code @TableField} 指定；{@code @TableLogic} 的取值匹配规则见类注释。
     */
    @TableLogic(value = "false", delval = "true")
    @TableField(value = "is_deleted", fill = FieldFill.INSERT)
    private Boolean deleted;
}
