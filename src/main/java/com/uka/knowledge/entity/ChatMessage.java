package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 对话消息（{@code kg_chat_message}）：用户提问与模型回答按会话内顺序存放。
 * <p>
 * <b>会话内排序一律用 {@link #seqNo}，不要用主键</b>：雪花 ID 依赖机器时钟，回拨或跨节点并发
 * 不保证单调，用它排序会偶发串序且难以复现；{@code idx_msg_session_time} 只服务时间范围查询，
 * 同一毫秒内的两条消息分不出先后。
 * </p>
 * <p>
 * 正文与思考链分开存有两个理由：前端要把思考过程折叠展示；思考文本里充满假设与自我否定，
 * <em>不能参与下一轮的 RAG 上下文拼接</em>。引用表与反馈表的 {@code message_id} 只应指向
 * {@code role='ASSISTANT'} 的行，数据库管不了这条，由应用保证。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_chat_message")
public class ChatMessage extends BaseEntity {

    /** 逻辑外键 → {@code kg_chat_session.id}，{@code session_id BIGINT NOT NULL}。 */
    @TableField("session_id")
    private Long sessionId;

    /** 会话内序号，1 起，{@code seq_no INT NOT NULL}，{@code ck_msg_seq CHECK (seq_no >= 1)}，会话内唯一（{@code uk_msg_seq}，仅未删行）。 */
    @TableField("seq_no")
    private Integer seqNo;

    /** 角色，{@code role VARCHAR(20) NOT NULL}；取值 {@code USER}/{@code ASSISTANT}/{@code SYSTEM}，由 {@code ck_msg_role} 限定。 */
    private String role;

    /** 消息正文（Markdown 原文），{@code content TEXT NOT NULL}。 */
    private String content;

    /** 思考链原文，{@code thought TEXT}，可为 null。 */
    private String thought;

    /** 本条消息 token 估算值，{@code token_count INT NOT NULL DEFAULT 0}，{@code ck_msg_token CHECK (token_count >= 0)}。 */
    @TableField("token_count")
    private Integer tokenCount;

    /** 生成耗时（毫秒），{@code latency_ms INT NOT NULL DEFAULT 0}，{@code ck_msg_latency CHECK (latency_ms >= 0)}；USER 消息为 0。 */
    @TableField("latency_ms")
    private Integer latencyMs;
}
