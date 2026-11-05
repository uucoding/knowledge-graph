package com.uka.knowledge.handler;

import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * PostgreSQL {@code jsonb} 列 ↔ Java 对象的类型处理器，用于 {@code kg_eval_run.config}
 * （{@code JSONB NOT NULL}）与 {@code kg_eval_result.retrieved_chunks}（{@code JSONB}）。
 * <p>
 * 与父类 {@code Jackson3TypeHandler} 只差写入这一处：用 {@code setObject(..., Types.OTHER)} 而不是
 * {@code setString}——PG 没有 varchar→jsonb 的赋值转换，且父类不读 {@code jdbcType}，
 * 所以在字段上标 {@code @TableField(jdbcType = JdbcType.OTHER)} 不起作用。读方向沿用父类。
 * </p>
 * <p>
 * Boot 4.1 带的是 Jackson 3（{@code tools.jackson}），父类只能是 {@code Jackson3TypeHandler}；
 * 两个构造器都要留：MyBatis 会分别按 {@code (Class)} 与 {@code (Class, Field)} 实例化，
 * 后者让父类拿到字段泛型（如 {@code List<Map<String,Object>>}）。
 * 宿主实体必须标 {@code @TableName(autoResultMap = true)}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public class JsonbTypeHandler extends Jackson3TypeHandler {

    public JsonbTypeHandler(Class<?> type) {
        super(type);
    }

    public JsonbTypeHandler(Class<?> type, Field field) {
        super(type, field);
    }

    /** 唯一的改动点：父类的 {@code setString} 换成 {@code setObject(..., Types.OTHER)}。 */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setObject(i, toJson(parameter), Types.OTHER);
    }
}
