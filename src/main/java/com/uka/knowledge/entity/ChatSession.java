package com.uka.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 对话会话（{@code kg_chat_session}）：一组消息与其检索范围（{@code kg_chat_session_knowledge}）的容器。
 * 会话软删时消息与引用需在同一事务内一并置已删（库里没有级联动作）。
 * {@code userId} 是归属人，{@code createBy} 是操作人；本库无用户表，身份来自外部身份源。
 *
 * @author uka
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("kg_chat_session")
public class ChatSession extends BaseEntity {

    /** 会话归属人（雪花 userId），{@code user_id BIGINT NOT NULL}；会话列表按它过滤。 */
    @TableField("user_id")
    private Long userId;

    /** 会话标题，{@code title VARCHAR(200)}，可为 null；为 null 时列表显示“新会话”（由应用赋值，不写进库）。 */
    private String title;

    /** 消息条数，{@code message_count INT NOT NULL DEFAULT 0}，{@code ck_session_msg_count CHECK (message_count >= 0)}；插消息时同事务 +1。 */
    @TableField("message_count")
    private Integer messageCount;

    /** 最近活跃时间，{@code last_active_time TIMESTAMP NOT NULL DEFAULT now()}；发消息时同事务更新，列表按它倒序（{@code idx_session_user}）。 */
    @TableField("last_active_time")
    private LocalDateTime lastActiveTime;
}
