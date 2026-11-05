package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.PageSection;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 章节标题识别：把"看得出来的标题行"标成带层级的 {@link com.uka.knowledge.rag.etl.model.PageSection}，供后续分层块切割。
 * 只认三条规则：{@code 第X章/篇/部} 为 1 级、{@code 第X节} 为 2 级、数字编号按点数定层级（封顶 6）。
 * 防误报：整行超过 {@value #MAX_TITLE_LENGTH} 字符或以句读结尾的一律不算标题。
 * 不剔除目录页、不组装层级树，也不认 Markdown 的 {@code #}（那是 {@link MarkdownParser} 的职责）。
 *
 * @author uka
 * @version 1.0
 */
final class SectionDetector {

    /** 标题行长度上限：超过它就不是“标题”，是拿编号开头的正文句子。 */
    private static final int MAX_TITLE_LENGTH = 40;

    /** 中文卷章：{@code 第一章 绪论}、{@code 第2篇}。“第”与数词之间允许空格（排版本常见），数词允许中文/阿拉伯混排。 */
    private static final Pattern CHINESE_CHAPTER =
            Pattern.compile("^第\\s*[零一二三四五六七八九十百千万两\\d]{1,8}\\s*[章篇部](?:[、，。．]|\\s+)?(\\S.{0,38})?$");

    /** 中文节：{@code 第一节 测试环境} → 比章低一级。 */
    private static final Pattern CHINESE_SECTION =
            Pattern.compile("^第\\s*[零一二三四五六七八九十百千万两\\d]{1,8}\\s*节(?:[、，。．]|\\s+)?(\\S.{0,38})?$");

    /**
     * 数字编号：{@code 1 概述}、{@code 1. 概述}、{@code 1.2 方法}、{@code 1.2.3、细节}。
     * 编号每段限 1~3 位（四位数是年份而不是章号，{@code 2023 年业绩回顾} 不该被当成标题），
     * 编号与标题之间允许 “点+空格” 这种两个分隔符连写的常见写法。
     */
    private static final Pattern NUMBERED =
            Pattern.compile("^(\\d{1,3}(?:\\.\\d{1,3})*)(?:[.、．]\\s*|\\s+)(\\S.{0,38})$");

    private SectionDetector() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /** 逐行扫描文本，收集识别到的标题行。 */
    static List<PageSection> detect(String cleanedText) {
        List<PageSection> sections = new ArrayList<>();
        if (cleanedText == null || cleanedText.isEmpty()) {
            return sections;
        }
        for (String line : cleanedText.split("\n")) {
            PageSection section = detectLine(line);
            if (section != null) {
                sections.add(section);
            }
        }
        return sections;
    }

    /** 判断单行是否为标题。 */
    static PageSection detectLine(String line) {
        if (line == null) {
            return null;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_TITLE_LENGTH) {
            return null;
        }
        if (endsWithPunctuation(trimmed)) {
            return null;
        }
        Matcher numbered = NUMBERED.matcher(trimmed);
        if (numbered.matches()) {
            int level = Math.min(numbered.group(1).split("\\.").length, PageSection.MAX_LEVEL);
            return PageSection.builder().level(level).title(trimmed).build();
        }
        if (CHINESE_SECTION.matcher(trimmed).matches()) {
            return PageSection.builder().level(2).title(trimmed).build();
        }
        if (CHINESE_CHAPTER.matcher(trimmed).matches()) {
            return PageSection.builder().level(1).title(trimmed).build();
        }
        return null;
    }

    /** 句读结尾说明这是句子而不是标题。问号/叹号/句号/逗号/分号/顿号，中英都算。 */
    private static boolean endsWithPunctuation(String line) {
        char last = line.charAt(line.length() - 1);
        return "。！？；.,;!?、".indexOf(last) >= 0;
    }
}
