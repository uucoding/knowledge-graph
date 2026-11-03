package com.uka.knowledge.handler;

import com.uka.knowledge.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 全局异常处理：把数据库层的约束冲突翻译成前端能弹出来的中文提示。
 * <p>
 * 为什么在这个阶段就要有它：本库<b>没有 FOREIGN KEY、没有触发器</b>，
 * 完整性全靠 16 组 {@code ck_*} CHECK、若干 {@code uk_*} 局部唯一索引和 NOT NULL 兜底。
 * 也就是说业务上的“重名”“重复授权”“同文档已有未完成任务”这些情况，
 * 最终都会以 Spring 的 DAO 异常形式冒出来。不接住的话，默认错误页把 SQL 原文吐给前端，
 * 而 {@code knowledge-ui/src/api/request.js} 只在 {@code code != 200} 时才弹 {@code message}，等于用户什么也看不见。
 * </p>
 * <p>
 * HTTP 状态一律保持 200，靠响应体里的 {@code code} 区分成败：这是前端 request.js 的判定方式，
 * 改成 4xx/5xx 会走 axios 的 error 分支，中文 message 反而弹不出来。
 * </p>
 * <p>
 * 返回给用户的 message 只含<b>约束名</b>与中文说明，不含 SQL 原文与参数值
 * （库里可能是别人的文档正文）；完整异常只进日志。
 * </p>
 * <p>
 * 注意：pom 里没有 {@code spring-boot-starter-validation}，所以本期没有
 * {@code MethodArgumentNotValidException}/{@code @Valid} 分支——加校验依赖时再来补。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 唯一约束冲突信息里的约束名，PG 原文形如
     * {@code duplicate key value violates unique constraint "uk_knowledge_name"}。
     */
    private static final Pattern UNIQUE_CONSTRAINT =
            Pattern.compile("unique constraint \"([^\"]+)\"");

    /**
     * CHECK 冲突信息里的约束名，形如 {@code violates check constraint "ck_doc_file_size"}。
     */
    private static final Pattern CHECK_CONSTRAINT =
            Pattern.compile("check constraint \"([^\"]+)\"");

    /**
     * NOT NULL 冲突信息里的列名，形如 {@code null value in column "create_by" of relation "kg_knowledge"}。
     */
    private static final Pattern NOT_NULL_COLUMN =
            Pattern.compile("null value in column \"([^\"]+)\"");

    /**
     * 唯一索引冲突：重复的库名、重复授权、同一文档已有未完成任务（{@code uk_task_running}）等。
     *
     * @param e 冲突异常
     * @return 带约束名的失败响应
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        String detail = deepestMessage(e);
        String constraint = match(UNIQUE_CONSTRAINT, detail);
        log.warn("唯一约束冲突 constraint={}, detail={}", constraint, detail, e);
        return Result.fail(40901, constraint == null
                ? "数据已存在，请勿重复提交"
                : "数据已存在（违反唯一约束 " + constraint + "）");
    }

    /**
     * 数据完整性冲突：CHECK 不满足（如 {@code version_no >= 1}、{@code sha256 ~ '^[0-9a-f]{64}$'}）
     * 或 NOT NULL 违反（最典型的是审计列没填上）。
     *
     * @param e 冲突异常
     * @return 带约束/列名的失败响应
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String detail = deepestMessage(e);
        String constraint = match(CHECK_CONSTRAINT, detail);
        String column = match(NOT_NULL_COLUMN, detail);
        // SQLSTATE 一并打日志：23514=check_violation，23502=not_null_violation，23503=foreign_key（本库无外键，出现即说明有人加了约束）。
        log.warn("数据完整性冲突 sqlState={}, constraint={}, column={}, detail={}",
                sqlState(e), constraint, column, detail, e);
        if (constraint != null) {
            return Result.fail(40001, "取值不合法（违反约束 " + constraint + "）");
        }
        if (column != null) {
            // create_by/update_by 走到这里，基本就是调用点漏了用户上下文且没落到 SYSTEM 兜底上。
            return Result.fail(40002, "缺少必填字段 " + column);
        }
        return Result.fail(400, "数据校验未通过");
    }

    /**
     * 兜底：不把堆栈或 SQL 原文吐给前端，只留一条可报障的中文提示，完整异常进日志。
     *
     * @param e 未预期的异常
     * @return 失败响应
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("未处理异常", e);
        return Result.fail("服务器内部错误，请稍后再试");
    }

    /**
     * 取异常链最里层的原因——Spring 会把 PG 的原始错误包在两三层下面，
     * 只有最里层才有约束名。
     */
    private String deepestMessage(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? "" : cause.getMessage();
    }

    /**
     * 从异常链里捞 JDBC 的 SQLSTATE；只依赖 {@link SQLException} 接口，
     * 不引用 {@code org.postgresql} 下的类（该依赖是 runtime scope，编译期不可见）。
     */
    private String sqlState(Throwable e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof SQLException sqlException) {
                return sqlException.getSQLState();
            }
            cause = cause.getCause() == cause ? null : cause.getCause();
        }
        return null;
    }

    private String match(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }
}
