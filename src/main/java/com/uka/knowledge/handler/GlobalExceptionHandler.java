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
 * 全局异常处理：把数据库约束冲突翻译成中文提示。
 * <p>
 * HTTP 状态一律 200，成败靠响应体的 {@code code} 区分。
 * 返回的 {@code message} 只含约束名与中文说明，不含 SQL 原文与参数值；完整异常进日志。
 * 响应码：40901 唯一约束、40001 CHECK、40002 NOT NULL、400 其它完整性、500 未预期异常。
 * pom 里没有 {@code spring-boot-starter-validation}，因此没有 {@code @Valid} 分支。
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

    /** 唯一约束冲突（如 {@code uk_knowledge_name}、{@code uk_task_running}），返回 40901。 */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        String detail = deepestMessage(e);
        String constraint = match(UNIQUE_CONSTRAINT, detail);
        log.warn("唯一约束冲突 constraint={}, detail={}", constraint, detail, e);
        return Result.fail(40901, constraint == null
                ? "数据已存在，请勿重复提交"
                : "数据已存在（违反唯一约束 " + constraint + "）");
    }

    /** 数据完整性冲突：CHECK 违反返回 40001，NOT NULL 违反返回 40002，其余 400。 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String detail = deepestMessage(e);
        String constraint = match(CHECK_CONSTRAINT, detail);
        String column = match(NOT_NULL_COLUMN, detail);
        // SQLSTATE：23514=check_violation，23502=not_null_violation，23503=foreign_key_violation
        log.warn("数据完整性冲突 sqlState={}, constraint={}, column={}, detail={}",
                sqlState(e), constraint, column, detail, e);
        if (constraint != null) {
            return Result.fail(40001, "取值不合法（违反约束 " + constraint + "）");
        }
        if (column != null) {
            // 常见来源是 create_by/update_by 没填上
            return Result.fail(40002, "缺少必填字段 " + column);
        }
        return Result.fail(400, "数据校验未通过");
    }

    /** 兜底：返回 500 与固定中文提示，完整异常进日志。 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("未处理异常", e);
        return Result.fail("服务器内部错误，请稍后再试");
    }

    /** 取异常链最里层的 message：约束名只出现在那里。 */
    private String deepestMessage(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? "" : cause.getMessage();
    }

    /** 从异常链里取 JDBC SQLSTATE，只依赖 {@link SQLException}，不引用 runtime scope 的驱动类。 */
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
