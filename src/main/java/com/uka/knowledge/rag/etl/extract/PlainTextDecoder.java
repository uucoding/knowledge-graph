package com.uka.knowledge.rag.etl.extract;

import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * 纯文本类文档（txt/md）的字节解码：严格 UTF-8，非法字节抛 {@link java.nio.charset.CharacterCodingException}，
 * 不做 GBK 等编码探测（{@code new String(bytes, UTF_8)} 会把非法字节静默换成 U+FFFD，不会报错）。
 * BOM 由 {@code TextCleaner} 去掉。
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
final class PlainTextDecoder {

    private PlainTextDecoder() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    static String decodeUtf8(byte[] content) throws CharacterCodingException {
        var decoder = StandardCharsets.UTF_8.newDecoder();
        decoder.onMalformedInput(CodingErrorAction.REPORT);
        decoder.onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            String text = decoder.decode(ByteBuffer.wrap(content)).toString();
            log.debug("纯文本 UTF-8 解码完成 bytes={} chars={}", content.length, text.length());
            return text;
        } catch (CharacterCodingException e) {
            log.warn("文件不是合法 UTF-8，本版本不做 GBK 等编码探测 bytes={} err={}", content.length, e.getMessage());
            throw e;
        }
    }
}
