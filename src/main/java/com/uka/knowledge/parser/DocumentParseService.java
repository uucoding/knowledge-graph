package com.uka.knowledge.parser;

import com.uka.knowledge.entity.DocTask;
import com.uka.knowledge.enums.DocTaskStatus;
import com.uka.knowledge.enums.DocTaskType;
import com.uka.knowledge.enums.DocumentProcessStatus;
import com.uka.knowledge.entity.KnowledgeDocument;
import com.uka.knowledge.entity.StoredFile;
import com.uka.knowledge.parser.model.ParseResult;
import com.uka.knowledge.service.DocTaskService;
import com.uka.knowledge.service.KnowledgeDocumentService;
import com.uka.knowledge.service.StoredFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档解析统一入口：按扩展名交给对应 {@link DocumentParser}，并维护任务表与文档表的状态机。
 * <p>
 * 只做入队与状态流转，不做消费（消费者/调度器留空）。方法上不标 {@code @Transactional}：
 * 解析可达分钟级，且异常回滚会把已落的 FAILED 一起抹掉，所以每个状态写各自提交。
 * </p>
 * <p>
 * 只写解析段状态（{@code kg_document.process_status}），不碰版本表与 {@code index_status}。
 * 撞 {@code uk_task_running}（同文档已有未完成任务）时返回失败结果，并且不改写文档状态——
 * 那个状态属于正在跑的另一个任务。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Slf4j
@Service
public class DocumentParseService {

    private final List<DocumentParser> parsers;
    private final DocTaskService docTaskService;
    private final KnowledgeDocumentService documentService;
    private final StoredFileService storedFileService;

    /** 原件所在的本地根目录，{@code LOCAL} 后端的 {@code object_key} 相对它。 */
    private final Path uploadRoot;

    /**
     * {@code uploadPath} 必须手写在构造参数上：Lombok 不会把字段上的 {@code @Value} 拷进
     * {@code @RequiredArgsConstructor} 生成的参数，换成 Lombok 注解后 {@code uploadRoot} 会是 null。
     */
    public DocumentParseService(List<DocumentParser> parsers,
                                DocTaskService docTaskService,
                                KnowledgeDocumentService documentService,
                                StoredFileService storedFileService,
                                @Value("${file.upload-path:./uploads}") String uploadPath) {
        this.parsers = parsers;
        this.docTaskService = docTaskService;
        this.documentService = documentService;
        this.storedFileService = storedFileService;
        this.uploadRoot = Path.of(uploadPath).toAbsolutePath().normalize();
    }

    /** 解析一份已登记的文档。 */
    public ParseResult parse(Long docId) {
        long startedAt = System.currentTimeMillis();
        log.info("开始文档解析 docId={}", docId);

        KnowledgeDocument document = documentService.getById(docId);
        if (document == null) {
            log.warn("文档不存在，未建解析任务 docId={}", docId);
            return ParseResult.fail(docId, null, "文档不存在：" + docId);
        }
        String ext = document.getExt();
        DocumentParser parser = parsers.stream().filter(p -> p.supports(ext)).findFirst().orElse(null);
        if (parser == null) {
            log.warn("没有解析器支持该扩展名，未建解析任务 docId={} ext={}", docId, ext);
            return ParseResult.fail(docId, ext, "不支持的文档类型：" + ext);
        }

        byte[] content;
        try {
            content = readOriginalBytes(docId);
        } catch (IOException e) {
            log.warn("读取原件失败 docId={} err={}", docId, e.toString());
            return ParseResult.fail(docId, ext, "读取原件失败：" + e.getMessage());
        }
        if (content == null) {
            return ParseResult.fail(docId, ext, "没有找到可解析的原件记录");
        }

        DocTask task;
        try {
            task = createTask(docId);
        } catch (DuplicateKeyException e) {
            log.warn("同文档已有未完成任务，本次提交被拒绝 docId={} constraint=uk_task_running", docId);
            return ParseResult.fail(docId, ext, "该文档已有未完成的处理任务，请等待其结束");
        }

        markRunning(task, document);
        ParseResult result;
        try {
            result = parser.parse(docId, ext, content);
        } catch (RuntimeException e) {
            log.warn("解析器抛出未预期异常 docId={} taskId={} err={}", docId, task.getId(), e.toString());
            result = ParseResult.fail(docId, ext, "解析异常：" + e.getMessage());
        }
        if (result.isSuccess() && result.textIsEmpty()) {
            // 文件能打开但一个可提取的文字都没有（整本扫描件）：本轮产不出内容，按失败上报，
            // 但保留告警信息，让调用方看得见“是纯图片，不是文档本身是空的”。
            log.warn("未提取到任何文字，按解析失败处理 docId={} {}", docId, result.summary());
            result = ParseResult.builder()
                    .success(false)
                    .docId(docId)
                    .ext(ext)
                    .warnings(result.getWarnings())
                    .failureReason("未提取到任何文字（扫描件或纯图片内容，本版本不做 OCR），" + result.summary())
                    .build();
        }
        finish(task, document, result, System.currentTimeMillis() - startedAt);
        return result;
    }

    /** 入队一条 PARSE 任务；撞 {@code uk_task_running} 时抛 {@code DuplicateKeyException}，由调用方转成业务失败。 */
    private DocTask createTask(Long docId) {
        DocTask task = new DocTask();
        task.setDocId(docId);
        task.setTaskType(DocTaskType.PARSE.name());
        task.setTaskStatus(DocTaskStatus.PENDING.name());
        task.setRetryCount(0);
        task.setMaxRetry(3);
        docTaskService.save(task);
        log.info("解析任务已入队 docId={} taskId={} type={}", docId, task.getId(), DocTaskType.PARSE);
        return task;
    }

    /** 任务转 RUNNING、文档转 PARSING。 */
    private void markRunning(DocTask task, KnowledgeDocument document) {
        task.setTaskStatus(DocTaskStatus.RUNNING.name());
        task.setStartTime(LocalDateTime.now());
        docTaskService.updateById(task);

        KnowledgeDocument update = new KnowledgeDocument();
        update.setId(document.getId());
        update.setProcessStatus(DocumentProcessStatus.PARSING.name());
        documentService.updateById(update);

        log.info("解析任务开始 docId={} taskId={} ext={}", task.getDocId(), task.getId(), document.getExt());
    }

    /** 写终态：任务表与文档表各自提交，成功时清空历史 {@code error_msg}。 */
    private void finish(DocTask task, KnowledgeDocument document, ParseResult result, long elapsedMs) {
        boolean succeeded = result.isSuccess();
        task.setTaskStatus(succeeded ? DocTaskStatus.DONE.name() : DocTaskStatus.FAILED.name());
        task.setFinishTime(LocalDateTime.now());
        if (!succeeded) {
            task.setErrorMsg(reasonOf(result));
        }
        docTaskService.updateById(task);

        if (succeeded) {
            // updateById 不写 null 字段，清空上一次的失败原因必须显式 set
            documentService.lambdaUpdate()
                    .set(KnowledgeDocument::getProcessStatus, DocumentProcessStatus.PARSE_DONE.name())
                    .set(KnowledgeDocument::getErrorMsg, null)
                    .eq(KnowledgeDocument::getId, document.getId())
                    .update();
            log.info("文档解析成功 docId={} taskId={} pageCount={} warningCount={} 耗时={}ms",
                    document.getId(), task.getId(), result.getPages().size(), result.getWarnings().size(), elapsedMs);
            if (result.hasWarnings()) {
                log.warn("文档解析带告警 docId={} {}", document.getId(), result.summary());
            }
        } else {
            String reason = reasonOf(result);
            documentService.lambdaUpdate()
                    .set(KnowledgeDocument::getProcessStatus, DocumentProcessStatus.PARSE_FAILED.name())
                    .set(KnowledgeDocument::getErrorMsg, reason)
                    .eq(KnowledgeDocument::getId, document.getId())
                    .update();
            log.warn("文档解析失败 docId={} taskId={} reason={} 耗时={}ms",
                    document.getId(), task.getId(), reason, elapsedMs);
        }
    }

    /** 失败原因：取解析结果自带的说明，缺省时兜底一句。 */
    private String reasonOf(ParseResult result) {
        return result.getFailureReason() == null || result.getFailureReason().isBlank()
                ? "解析失败，原因未报告：" + result.summary()
                : result.getFailureReason();
    }

    /**
     * 从 {@code kg_stored_file} 取原件字节，只认 {@code LOCAL} 后端。
     * {@code object_key} 是上传时写进库的，不能假定它干净：先 normalize 再确认仍在 uploadRoot 内，堵住 {@code ../} 穿越。
     * 库里没有对应记录时返回 null。
     */
    private byte[] readOriginalBytes(Long docId) throws IOException {
        StoredFile storedFile = storedFileService.lambdaQuery()
                .eq(StoredFile::getBusinessType, "DOC")
                .eq(StoredFile::getBusinessId, docId)
                .orderByAsc(StoredFile::getSortNo)
                .last("limit 1")
                .one();
        if (storedFile == null) {
            log.warn("文档没有原件记录 docId={}", docId);
            return null;
        }
        if (!"LOCAL".equals(storedFile.getStorageBackend())) {
            log.warn("暂只支持 LOCAL 后端读取原件 docId={} backend={}", docId, storedFile.getStorageBackend());
            throw new IOException("暂不支持的存储后端：" + storedFile.getStorageBackend());
        }
        Path file = uploadRoot.resolve(storedFile.getObjectKey()).normalize();
        if (!file.startsWith(uploadRoot)) {
            log.warn("原件路径越出上传根目录，拒绝读取 docId={} objectKey={}", docId, storedFile.getObjectKey());
            throw new IOException("原件路径非法：" + storedFile.getObjectKey());
        }
        if (!Files.isRegularFile(file)) {
            throw new IOException("原件文件不存在：" + file);
        }
        byte[] content = Files.readAllBytes(file);
        log.info("原件读取完成 docId={} file={} bytes={}", docId, file, content.length);
        return content;
    }
}
