package com.uka.knowledge.parser.model;

import lombok.Builder;
import lombok.Value;

/**
 * 解析告警：某页抽取失败（{@link Type#PAGE_FAILED}）或某页只有图片没有文字（{@link Type#IMAGE_ONLY_PAGE}，本轮不做 OCR）。
 * 告警不等于失败——一页坏了整体仍是成功结果，只带"有页没进来"的提示；纯图片页也必须留痕，
 * 否则空正文看起来就像文档本身是空的。
 *
 * @author uka
 * @version 1.0
 */
@Value
@Builder
public class ParseWarning {

    /** 告警类型。 */
    public enum Type {
        /** 该页解析抛异常，正文缺失。 */
        PAGE_FAILED,
        /** 该页只有图片没有文字，本轮不处理（后续 OCR 或多模态）。 */
        IMAGE_ONLY_PAGE
    }

    /** 告警类型。 */
    Type type;

    /** 相关页码；与 {@code ParsedPage.getPageNum()} 同源，非分页格式为 null。 */
    Integer pageNum;

    /** 人读的细节（异常信息或说明），可为 null。 */
    String detail;

    /** 是否是“页解析失败”——统计失败页数只认这一个判断，不要散落地比较枚举。 */
    public boolean isPageFailed() {
        return type == Type.PAGE_FAILED;
    }

    /** 供日志与 {@code error_msg} 使用的一行描述。 */
    public String describe() {
        String position = pageNum == null ? "" : "第" + pageNum + "页";
        String reason = switch (type) {
            case PAGE_FAILED -> position.isEmpty() ? "内容解析失败" : position + "解析失败";
            case IMAGE_ONLY_PAGE -> position.isEmpty() ? "内容为纯图片，未做 OCR" : position + "为纯图片，未做 OCR";
        };
        return detail == null || detail.isBlank() ? reason : reason + ": " + detail.trim();
    }
}
