package com.uka.knowledge.handler;

import com.uka.knowledge.utils.VectorUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * pgvector {@code vector} 列 ↔ {@code float[]} 的类型处理器，用于 {@code kg_doc_chunk.embedding}
 * （{@code VECTOR(1024) NOT NULL}，全库唯一的向量列）。
 * <p>
 * 写：{@code setObject(i, "[1,2,3]", Types.OTHER)}，由服务端按目标列推断为 vector；
 * 按 varchar 送出会被拒（PG 没有 varchar→vector 的赋值转换），维度不符也由数据库当场报错。
 * 读：{@code getString} 的文本交 {@link VectorUtils#parse(String)}，列为 NULL 时返回 null。
 * </p>
 * <p>
 * 目标类型固定是 {@code float[]}，所以只留无参构造。
 * 该处理器参与 SELECT 的前提是宿主实体标了 {@code @TableName(autoResultMap = true)}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public class PgVectorTypeHandler extends BaseTypeHandler<float[]> {

    /** 写入向量；{@code jdbcType} 不使用，空向量与 NaN/Infinity 由 {@link VectorUtils#toText} 拒绝。 */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, float[] parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setObject(i, VectorUtils.toText(parameter), Types.OTHER);
    }

    @Override
    public float[] getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toVector(rs.getString(columnName));
    }

    @Override
    public float[] getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toVector(rs.getString(columnIndex));
    }

    @Override
    public float[] getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toVector(cs.getString(columnIndex));
    }

    /** 规范文本 {@code [1,2,3]} → 向量；NULL 列返回 null，与空向量 {@code []} 区分。 */
    private float[] toVector(String text) {
        return VectorUtils.parse(text);
    }
}
