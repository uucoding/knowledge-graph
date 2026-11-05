package com.uka.knowledge.parser;

import com.uka.knowledge.parser.model.PageSection;
import com.uka.knowledge.parser.model.ParsedPage;
import com.uka.knowledge.parser.model.ParseResult;
import com.uka.knowledge.parser.model.ParseWarning;
import com.uka.knowledge.utils.TextCleaner;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF 解析（pdfbox 3.x）：逐页抽文本，页码从 1 起写进结果，供分块与引用溯源。
 * 每页单独 try/catch：坏一页只留一个 {@code PAGE_FAILED} 告警并把该页占位为空，其余页照常返回。
 * 正文为空且页内有图像 XObject 时判为扫描页，留 {@code IMAGE_ONLY_PAGE} 告警提示后续 OCR。
 * 限制：不识别表格线；不解析加密 PDF（依赖里没有 BouncyCastle）。
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@Component
public class PdfParser implements DocumentParser {

    @Override
    public boolean supports(String ext) {
        return "pdf".equals(ext);
    }

    @Override
    public ParseResult parse(Long docId, String ext, byte[] content) {
        try (PDDocument document = Loader.loadPDF(content)) {
            int pageCount = document.getNumberOfPages();
            log.info("PDF 解析开始 docId={} bytes={} pages={}", docId, content.length, pageCount);
            List<ParsedPage> pages = new ArrayList<>(pageCount);
            List<ParseWarning> warnings = new ArrayList<>();
            for (int pageNo = 1; pageNo <= pageCount; pageNo++) {
                ParsedPage page = parsePage(docId, document, pageNo, warnings);
                if (page.isBlank() && containsImage(docId, document, pageNo)) {
                    log.warn("第{}页为纯图片已跳过内容抽取，建议后续用 OCR 或多模态模型处理 docId={}", pageNo, docId);
                    warnings.add(ParseWarning.builder()
                            .type(ParseWarning.Type.IMAGE_ONLY_PAGE).pageNum(pageNo).build());
                }
                pages.add(page);
            }
            ParseResult result = ParseResult.success(docId, ext, pages, warnings);
            log.info("PDF 解析结束 docId={} {}", docId, result.summary());
            return result;
        } catch (InvalidPasswordException e) {
            log.warn("PDF 已加密，无法解析 docId={} err={}", docId, e.getMessage());
            return ParseResult.fail(docId, ext, "PDF 已加密或需要口令，暂不支持解析");
        } catch (IOException | RuntimeException e) {
            log.warn("PDF 打开失败 docId={} bytes={} err={}", docId, content.length, e.toString());
            return ParseResult.fail(docId, ext, "PDF 无法打开：" + e.getMessage());
        }
    }

    /** 抽单页文本并识别章节；失败只影响本页。 */
    private ParsedPage parsePage(Long docId, PDDocument document, int pageNo, List<ParseWarning> warnings) {
        try {
            String text = TextCleaner.clean(extractPageText(document, pageNo));
            List<PageSection> sections = SectionDetector.detect(text);
            return ParsedPage.builder().pageNum(pageNo).text(text).sections(sections).build();
        } catch (Exception e) {
            log.warn("第{}页解析失败，其余页继续 docId={} err={}", pageNo, docId, e.toString());
            warnings.add(ParseWarning.builder()
                    .type(ParseWarning.Type.PAGE_FAILED).pageNum(pageNo).detail(e.getMessage()).build());
            return ParsedPage.builder().pageNum(pageNo).text("").build();
        }
    }

    /**
     * 用 {@link PDFTextStripper} 抽指定页的原始文本。
     * {@code setSortByPosition(true)} 按版面坐标排序，否则标题可能落到它管辖的正文之后；
     * 换行/段落分隔符钉成 {@code \n}／{@code \n\n}，避免平台差异影响切行；页标记保持默认空串，页码由逐页循环给出。
     * protected 是给测试构造“单页失败”的注入口。
     */
    protected String extractPageText(PDDocument document, int pageNo) throws IOException {
        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setStartPage(pageNo);
        stripper.setEndPage(pageNo);
        stripper.setSortByPosition(true);
        stripper.setLineSeparator("\n");
        stripper.setParagraphEnd("\n\n");
        return stripper.getText(document);
    }

    /** 页面资源里是否有图像 XObject。 */
    private boolean containsImage(Long docId, PDDocument document, int pageNo) {
        try {
            PDPage page = document.getPage(pageNo - 1);
            PDResources resources = page.getResources();
            if (resources == null) {
                return false;
            }
            for (COSName name : resources.getXObjectNames()) {
                PDXObject xObject = resources.getXObject(name);
                if (xObject instanceof PDImageXObject) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("读取第{}页图像资源失败，按无图处理 docId={} err={}", pageNo, docId, e.toString());
            return false;
        }
    }
}
