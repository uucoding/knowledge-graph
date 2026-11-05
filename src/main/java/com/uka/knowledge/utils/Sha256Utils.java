package com.uka.knowledge.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 十六进制摘要工具，产出 64 字符<b>小写</b>十六进制。
 * <p>
 * 三列的格式由数据库 CHECK 按同一正则 {@code ^[0-9a-f]{64}$} 限定，本类是它们唯一的写入口：
 * <ul>
 *   <li>{@code kg_stored_file.sha256}（{@code ck_stored_file_sha256}）——原件字节指纹；</li>
 *   <li>{@code kg_doc_chunk.content_sha256}（{@code ck_chunk_sha256}）——分块正文指纹；</li>
 *   <li>{@code kg_eval_case_expect.content_sha256}（{@code ck_expect_sha256}）——期望内容指纹。</li>
 * </ul>
 * </p>
 * <p>
 * 这些列是 {@code CHAR(64)}，长度不足的值由 PG 补空格到 64；比较与展示前先 trim。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public final class Sha256Utils {

    private static final char[] HEX_LOWER = "0123456789abcdef".toCharArray();

    private static final String ALGORITHM = "SHA-256";

    private Sha256Utils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 对原始字节求摘要，返回 64 字符小写十六进制。
     *
     * @param bytes 原始字节，null 视为空输入（与 {@code new byte[0]} 同结果）
     * @return 64 字符小写十六进制
     */
    public static String hex(byte[] bytes) {
        MessageDigest digest = newDigest();
        byte[] result = digest.digest(bytes == null ? new byte[0] : bytes);
        // 每个字节铺成 2 个十六进制字符；无符号右移 4 位取高位，& 0x0F 取低位。
        char[] chars = new char[result.length * 2];
        for (int i = 0; i < result.length; i++) {
            int v = result[i] & 0xFF;
            chars[i * 2] = HEX_LOWER[v >>> 4];
            chars[i * 2 + 1] = HEX_LOWER[v & 0x0F];
        }
        return new String(chars);
    }

    /**
     * 对文本按 UTF-8 编码求摘要——分块正文（{@code content}）的指纹走这个入口。
     *
     * @param text 文本，null 视为空串
     * @return 64 字符小写十六进制
     */
    public static String hexUtf8(String text) {
        return hex(text == null ? new byte[0] : text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 是否是合法的摘要字符串（长度 64 且只含小写十六进制），与数据库 CHECK 同口径。
     *
     * @param value 待校验值
     * @return true 表示满足 {@code ^[0-9a-f]{64}$}
     */
    public static boolean isHex64(String value) {
        if (value == null || value.length() != 64) {
            return false;
        }
        for (int i = 0; i < 64; i++) {
            char c = value.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f');
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static MessageDigest newDigest() {
        try {
            // MessageDigest 实例非线程安全，每次调用新建
            return MessageDigest.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("运行环境不支持 " + ALGORITHM, e);
        }
    }
}
