package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.uka.knowledge.handler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 评估批次（{@code kg_eval_run}）：一次评估的实体与其配置快照。
 * <p>
 * {@code autoResultMap = true} 不能删：{@link JsonbTypeHandler} 只有开启自动结果映射才参与 SELECT，
 * 否则 {@code config} 写得进去、读回来恒为 null。JSONB 的写入陷阱见该处理器的类注释。
 * </p>
 * <p>
 * 批次标识与配置必须落成结构化字段，而不是塞进一个 {@code eval_version} 字符串：
 * 没有配置快照的结果无法复现，所以 {@code config} 是 NOT NULL；
 * 一次批次只评一个库（{@code uk_run_name} 的库内唯一也因此成立）。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "kg_eval_run", autoResultMap = true)
public class EvalRun extends BaseEntity {

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}；与 {@link #runName} 构成 {@code uk_run_name}（仅未删行）。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /** 批次名，{@code run_name VARCHAR(50) NOT NULL}，库内唯一，人读标识。 */
    @TableField("run_name")
    private String runName;

    /**
     * 检索与生成配置快照，{@code config JSONB NOT NULL}，由 {@link JsonbTypeHandler} 映射为
     * {@code Map<String,Object>}（结构不固定，随检索策略演进）。
     */
    @TableField(value = "config", typeHandler = JsonbTypeHandler.class)
    private Map<String, Object> config;

    /** 本次参与评估的用例数，{@code case_count INT NOT NULL DEFAULT 0}，{@code ck_run_count} 要求两计数均 &gt;= 0；跑完同事务回写。 */
    @TableField("case_count")
    private Integer caseCount;

    /** 命中用例数，{@code hit_count INT NOT NULL DEFAULT 0}；只统计 {@code hit = true} 的结果行，跑挂的 null 行不算。 */
    @TableField("hit_count")
    private Integer hitCount;

    /** 批次结束时间，{@code finish_time TIMESTAMP}；null=进行中或已中断（两者在本表里都表现为 null）。 */
    @TableField("finish_time")
    private LocalDateTime finishTime;
}
