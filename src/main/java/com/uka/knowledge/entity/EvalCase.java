package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评估用例（{@code kg_eval_case}）：问题 + 期望答案，按知识库归集。
 * <p>
 * 用例废弃是软删，而历史评估结果仍然引用它——结果不随用例删除，
 * 否则评估趋势里会出现凭空消失的样本，前后两批就没法比较了。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_eval_case")
public class EvalCase extends BaseEntity {

    /** 逻辑外键 → {@code kg_knowledge.id}，{@code knowledge_id BIGINT NOT NULL}（{@code idx_case_knowledge}）；用例只在该库范围内检索。 */
    @TableField("knowledge_id")
    private Long knowledgeId;

    /** 问题原文，{@code question TEXT NOT NULL}。 */
    private String question;

    /** 期望答案文本，{@code expected_answer TEXT}，可为 null（纯检索命中类用例不需要）。 */
    @TableField("expected_answer")
    private String expectedAnswer;
}
