package com.uka.knowledge.rag.etl.extract;

import com.uka.knowledge.rag.etl.model.ParseResult;

/**
 * 文档解析策略：一种扩展名一个实现。门面注入 {@code List<DocumentParser>}，按 {@link #supports(String)} 取第一个命中。
 * 约定：解析不了返回 {@link ParseResult#fail}（这是业务结果，要落 {@code error_msg}）而不是抛异常；
 * 单页失败自行降级成 {@link com.uka.knowledge.rag.etl.model.ParseWarning}，不判整份文档失败。
 *
 * @author uka
 * @version 1.0
 */
public interface DocumentParser {

    /** 是否负责这个扩展名。 */
    boolean supports(String ext);

    /** 解析原件字节。 */
    ParseResult parse(Long docId, String ext, byte[] content);
}
