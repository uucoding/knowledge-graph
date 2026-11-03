package com.uka.knowledge.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 十六进制摘要工具。
 * <p>
 * 库里有三个列被 CHECK 约束卡死了格式，本类是它们唯一的写入口：
 * <ul>
 *   <li>{@code kg_stored_file.sha256}（{@code ck_stored_file_sha256}）——原件字节指纹，秒传/判重/下载校验都看它，
 *       所以同名不同内容算两个文件；</li>
 *   <li>{@code kg_doc_chunk.content_sha256}（{@code ck_chunk_sha256}）——分块正文指纹，
 *       重建索引时用来判断内容是否真的变了，也是历史引用与评估用例在分块行被清掉后的重新认领锚点；</li>
 *   <li>{@code kg_eval_case_expect.content_sha256}（{@code ck_expect_sha256}）——同一算法同一语义，两处必须一致。</li>
 * </ul>
 * 三个约束的正则都是 {@code ^[0-9a-f]{64}$}：<b>小写</b>十六进制，不是 Base64、不是大写
 * （{@code BigInteger.toString(16)} 和 {@code Formatter("%02X")} 都会产出大写而被数据库拒绝）。
 * </p>
 * <p>
 * 关于读取：列类型是 {@code CHAR(64)}，只有存进长度不足的值时 PG 才会用空格补齐到 64。
 * 本类产出恰好 64 字符，且 CHECK 已挡住短值，因此正常数据不需要 trim；
 * 但手工回填或迁移过的历史值仍可能带尾空格，比较与展示前先 trim 一次。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public final class Sha256Utils {

    /**
     * 小写字母表：刻意不用 {@code Integer.toHexString} 拼接，避免大小写混用踩 CHECK。
     */
    private static final char[] HEX_LOWER = "0123456789abcdef".toCharArray();

    /**
     * SHA-256 是 JCA 规范要求每个实现都必须支持的算法，取不到实例意味着运行时被裁剪过。
     */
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
     * 对文本按 UTF-8 编码求摘要——分块正文（{@code content}）指纹必须走这个入口，
     * 用平台默认编码会让同一文本在不同机器上算出不同指纹，重建索引时会被误判成“内容变了”。
     *
     * @param text 文本，null 视为空串
     * @return 64 字符小写十六进制
     */
    public static String hexUtf8(String text) {
        return hex(text == null ? new byte[0] : text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 判断是否是合法的摘要字符串（长度 64 且只含小写十六进制），与数据库 CHECK 同口径。
     * 提前校验能把格式问题拦在应用层，而不是等一条 UPDATE 报 23514。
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
            // MessageDigest 实例非线程安全，所以每次调用新建，不做静态缓存。
            return MessageDigest.getInstance(ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("运行环境不支持 " + ALGORITHM, e);
        }
    }
}
