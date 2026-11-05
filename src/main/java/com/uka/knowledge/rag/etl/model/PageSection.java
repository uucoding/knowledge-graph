package com.uka.knowledge.rag.etl.model;

import lombok.Builder;
import lombok.Value;

/**
 * 章节标题：层级（1~{@value #MAX_LEVEL}）+ 已清洗的标题行，字段形状对齐 {@code kg_doc_chunk.section_title}。
 * 层级只是"这行像第几级标题"的静态判断，不代表文档结构树；构造方负责传入已清洗的标题与范围内的层级。
 *
 * @author uka
 * @version 1.0
 */
@Value
@Builder
public class PageSection {

    /** 层级上限：标题识别只到六级（与 Markdown 的 {@code ######} 对齐），更深的编号按六级处理。 */
    public static final int MAX_LEVEL = 6;

    /** 标题层级，1~6。 */
    int level;

    /** 标题行原文（已清洗）。 */
    String title;
}
