package com.uka.knowledge.utils;

/**
 * pgvector 的 {@code vector} 文本形式（{@code [1,2,3]}）与 {@code float[]} 互转。
 * <ul>
 *   <li>写：{@link #toText(float[])} 配合 {@code setObject(i, text, Types.OTHER)} 送出；</li>
 *   <li>读：{@code ResultSet.getString()} 的文本交 {@link #parse(String)} 还原。</li>
 * </ul>
 * 维度由列定义决定：{@code kg_doc_chunk.embedding} 是 {@code VECTOR(1024)}，
 * {@code application.yml} 里的 {@code spring.ai.vectorstore.pgvector.dimensions} 只作用于 Spring AI
 * 自动建的 {@code vector_store} 表，对本表不生效。
 *
 * @author uka
 * @version 1.0
 */
public final class VectorUtils {

    /** bge-m3 的输出维度，与列定义 {@code VECTOR(1024)} 同值。 */
    public static final int EMBEDDING_DIMENSION = 1024;

    private VectorUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * {@code float[]} → pgvector 文本 {@code [1,2,3]}。
     *
     * @param vector 非空数组，分量必须都是有限值
     * @return pgvector 文本形式
     * @throws IllegalArgumentException 空向量或出现 NaN/Infinity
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
            // Float.toString 产出最短可还原表示
            sb.append(Float.toString(v));
        }
        return sb.append(']').toString();
    }

    /**
     * pgvector 文本 {@code [1,2,3]} → {@code float[]}，兼容前后空白与空向量 {@code []}。
     *
     * @param text 数据库返回的向量文本；为 null 时返回 null
     * @return 向量
     * @throws IllegalArgumentException 缺方括号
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
     * 维度校验，供入库前的调用点使用。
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
