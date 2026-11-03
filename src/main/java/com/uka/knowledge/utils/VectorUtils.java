package com.uka.knowledge.utils;

/**
 * pgvector 的 {@code vector} 文本形式与 {@code float[]} 之间的转换。
 * <p>
 * 文本形式就是一层方括号包裹的逗号分隔浮点数：{@code [1,2,3]}。这是 pgvector 的输入/输出表示，
 * 不是我们自创的格式，因此不引入额外依赖：
 * </p>
 * <ul>
 *   <li>写：{@link #toText(float[])} 的结果用 {@code PreparedStatement.setObject(i, text, Types.OTHER)} 送出去，
 *       PostgreSQL 按目标列类型（vector）把它当 unknown 字面量转成 vector。
 *       刻意不用 {@code com.pgvector.PGvector}/{@code PGobject}——那两个类要引用 {@code org.postgresql}，
 *       而 pom 里 postgresql 是 <b>runtime scope</b>，编译期引不到（引了就是给 pom 加依赖）。</li>
 *   <li>读：{@code ResultSet.getString()} 拿到的就是同一段文本，再用 {@link #parse(String)} 还原。
 *       pgvector 类型不会被 pgjdbc 自动映射成对象，按字符串读是最稳的路径。</li>
 * </ul>
 * <p>
 * 维度：{@code kg_doc_chunk.embedding} 的列定义是 {@code VECTOR(1024)}，维度由<b>列定义</b>锁死
 * （{@code application.yml} 里 {@code spring.ai.vectorstore.pgvector.dimensions=1024} 只服务于 Spring AI
 * 自动建的那张 vector_store，对本表不生效）。维度不符时数据库会直接报错，所以本类不重复硬编码校验，
 * 只在提前能便宜发现的地方用 {@link #requireDimension(float[], int)}。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public final class VectorUtils {

    /**
     * 当前向量模型 {@code bge-m3} 的输出维度，与列定义 {@code VECTOR(1024)} 同值。
     * 换 embedding 模型必须连同列定义一起全量重建索引，不能只改这个数字。
     */
    public static final int EMBEDDING_DIMENSION = 1024;

    private VectorUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * {@code float[]} → pgvector 文本 {@code [1,2,3]}。
     * <p>
     * 拒绝空向量和 NaN/Infinity：{@code vector_cosine_ops} 的余弦距离遇到全零向量会算出 NaN，
     * 与其让一条脏向量进了 HNSW 图（全量索引，删起来要重建），不如在写入这一侧就拦住。
     * </p>
     *
     * @param vector 向量，非空且至少一个分量、所有分量都是有限值
     * @return pgvector 文本形式
     */
    public static String toText(float[] vector) {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("向量不能为空");
        }
        StringBuilder sb = new StringBuilder(vector.length * 12 + 2);
        sb.append('[');
        for (int i = 0; i < vector.length; i++) {
            float v = vector[i];
            if (Float.isNaN(v) || Float.isInfinite(v)) {
                throw new IllegalArgumentException("向量第 " + i + " 个分量不是有限值：" + v);
            }
            if (i > 0) {
                sb.append(',');
            }
            // Float.toString 产出最短可还原表示（0.1 而不是 0.10000000149011612），文本更短、TOAST 更省。
            sb.append(Float.toString(v));
        }
        return sb.append(']').toString();
    }

    /**
     * pgvector 文本 {@code [1,2,3]} → {@code float[]}。
     * <p>
     * 兼容空向量 {@code []}（返回长度 0 的数组）与前后空白；不带方括号的输入按非法处理，
     * 免得把上游格式变化静默吞成“维度不对”。
     * </p>
     *
     * @param text 数据库返回的向量文本
     * @return 向量；text 为 null 时返回 null（让调用方区分“没查”和“空向量”）
     */
    public static float[] parse(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.length() < 2 || trimmed.charAt(0) != '[' || trimmed.charAt(trimmed.length() - 1) != ']') {
            throw new IllegalArgumentException("不是合法的 pgvector 文本：" + abbreviate(trimmed));
        }
        String body = trimmed.substring(1, trimmed.length() - 1).trim();
        if (body.isEmpty()) {
            return new float[0];
        }
        String[] parts = body.split(",");
        float[] vector = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Float.parseFloat(parts[i].trim());
        }
        return vector;
    }

    /**
     * 维度断言：给入库前的调用点用，让错误信息指向“模型与列定义不匹配”而不是数据库的一行报错。
     *
     * @param vector 向量
     * @param dimension 期望维度
     * @throws IllegalArgumentException 维度不符
     */
    public static void requireDimension(float[] vector, int dimension) {
        if (vector == null || vector.length != dimension) {
            throw new IllegalArgumentException("向量维度应为 " + dimension
                    + "，实际为 " + (vector == null ? "null" : vector.length)
                    + "；embedding 模型与 VECTOR(" + dimension + ") 列定义必须一致");
        }
    }

    private static String abbreviate(String text) {
        return text.length() <= 64 ? text : text.substring(0, 64) + "...";
    }
}
