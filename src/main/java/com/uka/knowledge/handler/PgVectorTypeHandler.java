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
 * pgvector {@code vector} 列 ↔ {@code float[]} 的类型处理器。
 * <p>
 * 用在 {@code kg_doc_chunk.embedding}（{@code VECTOR(1024) NOT NULL}，全库唯一的向量列）。
 * MyBatis 默认不认识 vector 类型，不挂这个处理器的话：写的时候 {@code float[]} 会被当成序列化对象报错，
 * 读的时候又只能拿到一串文本，业务层被迫自己解析。
 * </p>
 * <p>
 * <b>为什么写用 {@code setObject(..., Types.OTHER)} 而不是 setString</b>：
 * pgvector 的入参是文本形式 {@code [1,2,3]}，但如果按 varchar 显式送给 PostgreSQL，
 * 会得到 {@code column "embedding" is of type vector but expression is of type character varying}
 * ——没有 varchar→vector 的赋值转换。用 {@code Types.OTHER} 让 pgjdbc 以 unknown 类型发送，
 * 服务端按目标列类型推断成 vector，维度不符则由数据库当场报错（这正是我们要的：维度由列定义锁死）。
 * </p>
 * <p>
 * <b>为什么不用 {@code com.pgvector.PGvector}/{@code org.postgresql.util.PGobject}</b>：
 * pom 里 postgresql 驱动是 {@code runtime} scope，编译期引不到这些类；
 * 为一个转换动作把依赖提到 compile scope 不值得。文本形式两边都是 pgvector 官方接受的输入。
 * </p>
 * <p>
 * 实例化：MyBatis 会优先找 {@code (Class)} 构造器，找不到才用无参构造器；
 * 本处理器的目标类型固定是 {@code float[]}，不需要知道宿主类，所以只留默认无参构造。
 * 若要在 SELECT 中生效，宿主实体必须标 {@code @TableName(autoResultMap = true)}，
 * 否则字段上的 typeHandler 只作用于 INSERT/UPDATE，查询回来的向量恒为 null。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public class PgVectorTypeHandler extends BaseTypeHandler<float[]> {

    /**
     * 写入向量。
     *
     * @param ps 语句
     * @param i 参数序号（1 基）
     * @param parameter 向量，非 null
     * @param jdbcType 声明的 jdbc 类型，本实现不使用该参数（原因见类注释）
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, float[] parameter, JdbcType jdbcType)
            throws SQLException {
        // VectorUtils.toText 会拒绝空向量与 NaN/Infinity，异常在这里冒出来比写进 HNSW 图后再清理便宜得多。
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

    /**
     * pgjdbc 对未知类型（vector）的 {@code getString} 返回其规范文本 {@code [1,2,3]}；
     * 列为 NULL 时返回 null，这里保持 null 而不是零长度数组，
     * 以便调用方区分“没查到”与“空向量”。
     */
    private float[] toVector(String text) {
        return VectorUtils.parse(text);
    }
}
