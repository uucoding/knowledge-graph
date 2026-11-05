package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.uka.knowledge.handler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 评估结果（{@code kg_eval_result}）：一行 = 一个批次里的一个用例。
 * {@code autoResultMap = true} 让 {@link JsonbTypeHandler} 参与 SELECT。
 * {@code hit} 是三态：{@code true} 命中、{@code false} 未命中、{@code null} 该用例执行失败；
 * 统计时 null 行既不计入分子也不计入分母。
 * {@code (runId, caseId)} 在未删行内唯一（{@code uk_result_run_case}）：同批次重跑同一用例是冲突，重跑开新批次。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "kg_eval_result", autoResultMap = true)
public class EvalResult extends BaseEntity {

    /** 逻辑外键 → {@code kg_eval_run.id}，{@code run_id BIGINT NOT NULL}。 */
    @TableField("run_id")
    private Long runId;

    /** 逻辑外键 → {@code kg_eval_case.id}，{@code case_id BIGINT NOT NULL}（{@code idx_result_case}）；与 {@code runId} 构成 {@code uk_result_run_case}。 */
    @TableField("case_id")
    private Long caseId;

    /** 是否命中，{@code hit BOOLEAN}：{@code true}=命中，{@code false}=未命中，{@code null}=该用例评估失败。 */
    private Boolean hit;

    /** 命中时的召回排名，1 基，{@code hit_rank INT}，{@code ck_result_rank CHECK (hit_rank IS NULL OR hit_rank >= 1)}；null=未命中或失败。 */
    @TableField("hit_rank")
    private Integer hitRank;

    /** 本次生成的答案全文，{@code actual_answer TEXT}，可为 null（跑挂时没有答案）。 */
    @TableField("actual_answer")
    private String actualAnswer;

    /**
     * 本次召回的分块坐标数组，{@code retrieved_chunks JSONB}，可为 null，
     * 由 {@link JsonbTypeHandler} 映射为 {@code List<Map<String,Object>>}
     * （形如 {@code [{"chunkId":..,"docId":..,"score":..}]}）。
     */
    @TableField(value = "retrieved_chunks", typeHandler = JsonbTypeHandler.class)
    private List<Map<String, Object>> retrievedChunks;

    /** RAGAS Faithfulness，{@code faithfulness DOUBLE PRECISION}，0~1（{@code ck_result_score}），null=未评。 */
    private Double faithfulness;

    /** RAGAS Answer Relevancy，{@code answer_relevancy DOUBLE PRECISION}，0~1（{@code ck_result_score}），null=未评。 */
    @TableField("answer_relevancy")
    private Double answerRelevancy;

    /** 本用例端到端耗时（毫秒），{@code latency_ms INT NOT NULL DEFAULT 0}，{@code ck_result_latency CHECK (latency_ms >= 0)}。 */
    @TableField("latency_ms")
    private Integer latencyMs;
}
