package com.uka.knowledge.utils;

import java.util.regex.Pattern;

/**
 * 文本清洗：压掉抽取结果里不影响语义的空白，避免污染分块与向量。
 * 规则：CRLF/CR 归一为 LF；制表符与不换行空格（U+00A0）换成普通空格；去 BOM；
 * 行内连续空格压成一个、行尾空白删除；连续空行最多留一个；首尾空行删除。
 * <b>行首缩进保留</b>（Markdown 缩进代码块靠它），不做软换行合并与全半角归一。
 *
 * @author uka
 * @version 1.0
 */
public final class TextCleaner {

    /** 不换行空格 U+00A0：语义是空格，但既不匹配普通空格也不匹配 \s。 */
    private static final char NO_BREAK_SPACE = (char) 0xA0;

    /** BOM U+FEFF：出现在部分 UTF-8 文件开头，留着会让同一句话有两种指纹。 */
    private static final String BYTE_ORDER_MARK = String.valueOf((char) 0xFEFF);

    /** 行内 2 个及以上空格。制表符与不换行空格已提前换成普通空格，所以这里只认空格。 */
    private static final Pattern SPACE_RUN = Pattern.compile(" {2,}");

    /** 行尾空白（此时行尾只可能是空格）。 */
    private static final Pattern TRAILING_SPACE = Pattern.compile(" +$");

    private TextCleaner() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /** 清洗文本。 */
    public static String clean(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n')
                .replace('\t', ' ').replace(NO_BREAK_SPACE, ' ')
                .replace(BYTE_ORDER_MARK, "");
        String[] lines = normalized.split("\n", -1);
        StringBuilder cleaned = new StringBuilder(normalized.length());
        boolean pendingBlank = false;
        for (String line : lines) {
            int indent = 0;
            while (indent < line.length() && line.charAt(indent) == ' ') {
                indent++;
            }
            String body = line.substring(indent);
            if (body.isEmpty()) {
                // 连续空行只留一个：还没落空行时留一个，已经有就不再加
                if (cleaned.length() > 0) {
                    pendingBlank = true;
                }
                continue;
            }
            if (pendingBlank) {
                cleaned.append('\n');
                pendingBlank = false;
            }
            body = SPACE_RUN.matcher(body).replaceAll(" ");
            body = TRAILING_SPACE.matcher(body).replaceAll("");
            if (body.isEmpty()) {
                continue;
            }
            cleaned.append(" ".repeat(indent)).append(body).append('\n');
        }
        if (cleaned.length() > 0 && cleaned.charAt(cleaned.length() - 1) == '\n') {
            cleaned.setLength(cleaned.length() - 1);
        }
        return cleaned.toString();
    }
}
