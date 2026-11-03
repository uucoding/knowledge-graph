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
 * 16 张 {@code kg_*} 表的公共列：主键、四个审计列、软删列。
 * <p>
 * 只放每张表都长一样的六列，业务列一律在各自实体里。库内不放触发器与函数，
 * 所以 {@code create_by/create_time/update_by/update_time} 与软删初值
 * 全部由 {@code MyMetaObjectHandler} 在同一笔写入里填。
 * </p>
 * <p>
 * {@code create_by/update_by} 没有数据库默认值是刻意的：给 0/-1 会让“没带用户上下文”的写入静默成功，
 * 审计字段从此不可信；宁可让 INSERT 报 NOT NULL 违反。取不到身份时按约定落 SYSTEM=0
 * （{@code SecurityUtils}），运维与回填脚本必须显式声明。
 * </p>
 * <p>
 * <b>单一时钟前提</b>：时间列是 {@code TIMESTAMP}（不带时区）。数据库默认值 {@code now()} 按
 * <em>会话时区</em>折算，应用写入按 <em>JVM 时区</em>取值，两者不一致时同一行的
 * {@code create_time} 与 {@code updateTime} 会差整个时区。现在三处都钉成 Asia/Shanghai：
 * {@code application.yml} 的 {@code hikari.connection-init-sql}、{@code pom.xml} 里
 * spring-boot 插件的 {@code jvmArguments}、surefire 的 {@code argLine}。
 * {@code java -jar} 与 IDEA 运行配置不继承后两者，部署时要自己加。
 * 不要改成 {@code TIMESTAMPTZ}，也不要删这些参数。
 * </p>
 * <p>
 * <b>软删为什么必须同时满足两个条件</b>：MyBatis-Plus 的全局 {@code logic-delete-field}
 * 比的是<em>实体属性名</em>（{@code TableFieldInfo} 里 {@code property.equals(...)}），不是列名，
 * 所以 {@code application.yml} 配的是 {@code deleted}；而注解的 {@code value/delval} 是原样拼进
 * SQL 的字面量，列类型是 BOOLEAN，就必须写 {@code false}/{@code true}——留 {@code 1/0} 会让每条查询
 * 报 {@code operator does not exist: boolean = integer}（响亮失败，不会静默跑错）。
 * 两个条件任一失配，表现都是删除退化成物理 DELETE、且查询不再过滤已删行。
 * </p>
 * <p>
 * 子类写法固定：{@code @Data} + {@code @EqualsAndHashCode(callSuper = true)} +
 * {@code @TableName("kg_xxx")}。{@code callSuper} 不能省，否则 equals/hashCode 忽略父类字段。
 * </p>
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
