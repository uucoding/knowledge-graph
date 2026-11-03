package com.uka.knowledge.handler;

import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * PostgreSQL {@code jsonb} 列 ↔ Java 对象的类型处理器。
 * <p>
 * 用在 {@code kg_eval_run.config}（{@code JSONB NOT NULL}，检索与生成配置快照）
 * 与 {@code kg_eval_result.retrieved_chunks}（{@code JSONB}，本次召回的分块坐标数组）。
 * </p>
 * <p>
 * <b>为什么要自己写一个子类，而不是直接用 MyBatis-Plus 自带的 {@code Jackson3TypeHandler}</b>：
 * 父类链条上的 {@code AbstractJsonTypeHandler#setNonNullParameter} 是无条件
 * {@code ps.setString(i, toJson(x))}，并且<b>完全忽略传进来的 jdbcType</b>
 * （3.5.17 反编译确认）。于是 JSON 字符串以 varchar 类型送达服务端，
 * 而 PostgreSQL 没有 varchar→jsonb 的赋值转换，INSERT 会当场失败：
 * </p>
 * <pre>
 * ERROR:  column "config" is of type jsonb but expression is of type character varying
 * HINT:   You will need to rewrite or cast the expression.
 * </pre>
 * <p>
 * 因此在字段上写 {@code @TableField(jdbcType = JdbcType.OTHER)} 是<b>无效</b>的——那个值根本没被读。
 * 唯一有效的改法就是覆写写入方法，改用 {@code setObject(..., Types.OTHER)}
 * 让 pgjdbc 以 unknown 类型发送，由服务端按目标列推断为 jsonb。
 * 读方向保持父类行为（{@code getString} 拿 jsonb 的文本再解析）不变。
 * </p>
 * <p>
 * Jackson 版本：Spring Boot 4.1 带的是 Jackson 3（{@code tools.jackson}），classpath 上没有 Jackson 2 的
 * databind，所以父类必须是 {@code Jackson3TypeHandler}；用 {@code JacksonTypeHandler} 会在运行时找不到类。
 * 同理不要调 {@code setObjectMapper} 去塞自定义 mapper——那会影响所有使用该静态实例的 JSONB 字段。
 * </p>
 * <p>
 * 两个构造器都要留：MyBatis 实例化类型处理器时会依次尝试 {@code (Class)} 与无参构造，
 * MyBatis-Plus 在有字段上下文的情况下会用 {@code (Class, Field)}；
 * 子类不继承构造器，缺哪个就在哪条路径上炸。带上 {@code (Class, Field)} 还能让父类拿到
 * 字段的完整泛型（例如 {@code List<Map<String,Object>>}），解析出正确的元素类型而不是 LinkedHashMap 的裸列表。
 * </p>
 * <p>
 * 宿主实体必须标 {@code @TableName(autoResultMap = true)}，否则字段上的 typeHandler 不参与结果映射，
 * 读回来的 JSONB 恒为 null。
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

    /**
     * 唯一的改动点：把父类的 {@code setString} 换成 {@code setObject(..., Types.OTHER)}。
     *
     * @param ps 语句
     * @param i 参数序号（1 基）
     * @param parameter 待序列化的对象（Map / List 等）
     * @param jdbcType 声明的 jdbc 类型，父类本就没用它，这里同样不用
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object parameter, JdbcType jdbcType)
            throws SQLException {
        // toJson 由父类提供（Jackson 3 序列化），失败时抛运行时异常，不在这里吞掉。
        ps.setObject(i, toJson(parameter), Types.OTHER);
    }
}
