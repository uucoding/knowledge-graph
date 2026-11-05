package com.uka.knowledge.parser;

import com.uka.knowledge.entity.DocTask;
import com.uka.knowledge.entity.Knowledge;
import com.uka.knowledge.entity.KnowledgeDocument;
import com.uka.knowledge.entity.StoredFile;
import com.uka.knowledge.parser.model.ParseResult;
import com.uka.knowledge.service.DocTaskService;
import com.uka.knowledge.service.KnowledgeDocumentService;
import com.uka.knowledge.service.KnowledgeService;
import com.uka.knowledge.service.StoredFileService;
import com.uka.knowledge.utils.Sha256Utils;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link DocumentParseService} 的集成测试：状态机、入队、以及两条“不该建任务”的前置校验。
 * <p>
 * 与 {@code BaseLayerSmokeTest} 同样是 {@code @Transactional} + 表齐全才跑：门面里每个状态写都是
 * <em>各自提交</em>的（解析不能包在一个大事务里），但测试事务会把它们全部回滚，
 * 所以库里不会留任务行——断言读到的都是本用例写入的数据。
 * </p>
 * <p>
 * 上传根目录用 {@code @TempDir} 手工传给被测对象，而不是改 {@code application.yml}：
 * 本轮不新增配置项，构造器注入足以覆盖测试需要。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@SpringBootTest
@Transactional
class DocumentParseServiceTest {

    @TempDir
    static Path uploadRoot;

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private KnowledgeDocumentService documentService;

    @Autowired
    private StoredFileService storedFileService;

    @Autowired
    private DocTaskService docTaskService;

    @Autowired
    private javax.sql.DataSource dataSource;

    private JdbcTemplate jdbc;

    private DocumentParseService service;

    @BeforeEach
    void setUp() {
        jdbc = new JdbcTemplate(dataSource);
        Assumptions.assumeTrue(tableCount() == 16,
                "跳过：knowledge_graph 库里没有 16 张 kg_ 表（实际 " + tableCount()
                        + "）。请先执行 docs/schema.sql");
        // 与 Spring 容器里那个 bean 同一套依赖，只把上传根目录换成临时目录
        service = new DocumentParseService(
                List.of(new PdfParser(), new WordParser(), new MarkdownParser(), new TextParser()),
                docTaskService, documentService, storedFileService, uploadRoot.toString());
    }

    @Test
    @DisplayName("解析成功：任务 PENDING→RUNNING→DONE，文档转 PARSE_DONE 并清空历史 error_msg")
    void 成功解析应走完状态机() throws IOException {
        Long docId = seedDocument("md", "# 部署手册\n\n前言段落。", "guide.md");
        // 历史失败原因必须被清掉，否则前端会看到“已完成但带着旧错误”
        documentService.lambdaUpdate()
                .set(KnowledgeDocument::getErrorMsg, "上一次失败的旧原因")
                .eq(KnowledgeDocument::getId, docId)
                .update();

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getPages()).hasSize(1);
        assertThat(result.getPages().getFirst().getSections()).hasSize(1);

        DocTask task = latestTask(docId);
        assertThat(task.getTaskType()).isEqualTo("PARSE");
        assertThat(task.getTaskStatus()).isEqualTo("DONE");
        assertThat(task.getStartTime()).isNotNull();
        assertThat(task.getFinishTime()).isNotNull();
        // PARSE 任务不建版本
        assertThat(task.getDocVersionId()).isNull();

        KnowledgeDocument document = documentService.getById(docId);
        assertThat(document.getProcessStatus()).isEqualTo("PARSE_DONE");
        assertThat(document.getErrorMsg()).isNull();
    }

    @Test
    @DisplayName("扩展名没有对应解析器：直接拒绝，不建任务、不改文档状态")
    void 不支持的类型不应建任务() throws IOException {
        Long docId = seedDocument("xlsx", "placeholder", "sheet.xlsx");

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("不支持的文档类型");
        assertThat(taskCount(docId)).isZero();
        assertThat(documentService.getById(docId).getProcessStatus()).isEqualTo("PENDING");
    }

    @Test
    @DisplayName("文档不存在：拒绝且不建任务")
    void 文档不存在不应建任务() {
        ParseResult result = service.parse(-1L);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("文档不存在");
        assertThat(taskCount(-1L)).isZero();
    }

    @Test
    @DisplayName("同文档已有未完成任务：入队撞 uk_task_running，转成业务失败且不改写别人的状态")
    void 未完成任务应拒绝重复提交() throws IOException {
        Long docId = seedDocument("txt", "正文", "note.txt");
        DocTask running = new DocTask();
        running.setDocId(docId);
        running.setTaskType("INDEX");
        running.setTaskStatus("RUNNING");
        running.setRetryCount(0);
        running.setMaxRetry(3);
        assertThat(docTaskService.save(running)).isTrue();

        // 门面里那条 INSERT 撞唯一索引后，PG 会把整个事务置成 aborted（后续语句一律报
        // current transaction is aborted）。生产里每条状态写各自提交，不存在这个问题；
        // 测试事务用 savepoint 把失败那次包住，回滚到标记点后事务恢复可用，才能继续读断言。
        jdbc.execute("savepoint parse_conflict");
        ParseResult result = service.parse(docId);
        jdbc.execute("rollback to savepoint parse_conflict");

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("未完成的处理任务");
        // 在跑的那个任务不许被改写：终态与时间都没动
        DocTask unchanged = docTaskService.getById(running.getId());
        assertThat(unchanged.getTaskStatus()).isEqualTo("RUNNING");
        assertThat(unchanged.getFinishTime()).isNull();
        assertThat(unchanged.getErrorMsg()).isNull();
        // 文档状态也不许被这次被拒的提交改写
        assertThat(documentService.getById(docId).getProcessStatus()).isEqualTo("PENDING");
        // 被拒的这次没有留下任何新任务行（只有预先插入的那一条）
        assertThat(taskCount(docId)).isEqualTo(1);
    }

    @Test
    @DisplayName("原件损坏：任务与文档双双 FAILED，原因落库")
    void 损坏原件应记失败原因() throws IOException {
        Long docId = seedDocument("pdf", "this is not a pdf at all", "broken.pdf");

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        DocTask task = latestTask(docId);
        assertThat(task.getTaskStatus()).isEqualTo("FAILED");
        assertThat(task.getErrorMsg()).isNotBlank();
        assertThat(task.getFinishTime()).isNotNull();

        KnowledgeDocument document = documentService.getById(docId);
        assertThat(document.getProcessStatus()).isEqualTo("PARSE_FAILED");
        assertThat(document.getErrorMsg()).isEqualTo(task.getErrorMsg());
    }

    @Test
    @DisplayName("整本都是图片：解析器报成功，但门面按业务判失败并保留纯图片告警")
    void 空文本应归一为业务失败() throws IOException {
        // 用 md 走“能打开但没字”这条路，避免为了这个断言去造一份全图片 PDF
        Long docId = seedDocument("md", "   \n\n  \t \n", "empty.md");

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("未提取到任何文字");
        assertThat(latestTask(docId).getTaskStatus()).isEqualTo("FAILED");
        assertThat(documentService.getById(docId).getProcessStatus()).isEqualTo("PARSE_FAILED");
    }

    @Test
    @DisplayName("objectKey 带 ../ 时拒绝读取，不建任务也不碰磁盘上的越界文件")
    void 路径穿越应被拒绝() {
        Long docId = seedDocumentWithoutFile("md");
        StoredFile escaping = new StoredFile();
        escaping.setBusinessType("DOC");
        escaping.setBusinessId(docId);
        escaping.setFileName("evil.md");
        escaping.setExt("md");
        escaping.setFileSize(1L);
        escaping.setSha256(Sha256Utils.hexUtf8("evil"));
        escaping.setStorageBackend("LOCAL");
        escaping.setObjectKey("../outside.md");
        storedFileService.save(escaping);

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("读取原件失败");
        assertThat(taskCount(docId)).isZero();
    }

    @Test
    @DisplayName("没有原件记录：失败且不建任务")
    void 缺原件应失败() {
        Long docId = seedDocumentWithoutFile("md");

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("没有找到可解析的原件");
        assertThat(taskCount(docId)).isZero();
    }

    @Test
    @DisplayName("非 LOCAL 后端：明确报不支持，而不是当作没有原件")
    void 非LOCAL后端应报不支持() {
        Long docId = seedDocumentWithoutFile("md");
        StoredFile remote = new StoredFile();
        remote.setBusinessType("DOC");
        remote.setBusinessId(docId);
        remote.setFileName("guide.md");
        remote.setExt("md");
        remote.setFileSize(1L);
        remote.setSha256(Sha256Utils.hexUtf8("guide"));
        remote.setStorageBackend("S3");
        remote.setBucketName("knowledge");
        remote.setObjectKey("docs/guide.md");
        storedFileService.save(remote);

        ParseResult result = service.parse(docId);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailureReason()).contains("暂不支持的存储后端");
    }

    /**
     * 造一份“库里有文档、磁盘上有原件”的完整数据。
     *
     * @return 文档 ID
     */
    private Long seedDocument(String ext, String content, String fileName) throws IOException {
        Long docId = seedDocumentWithoutFile(ext);
        Files.writeString(uploadRoot.resolve(fileName), content, StandardCharsets.UTF_8);
        StoredFile storedFile = new StoredFile();
        storedFile.setBusinessType("DOC");
        storedFile.setBusinessId(docId);
        storedFile.setFileName(fileName);
        storedFile.setExt(ext);
        storedFile.setFileSize((long) content.getBytes(StandardCharsets.UTF_8).length);
        storedFile.setSha256(Sha256Utils.hexUtf8(content));
        storedFile.setStorageBackend("LOCAL");
        storedFile.setObjectKey(fileName);
        storedFile.setSortNo(0);
        storedFileService.save(storedFile);
        return docId;
    }

    /**
     * 只造知识库与文档两行，不碰磁盘——给“缺原件/坏 objectKey”这类负向用例用。
     */
    private Long seedDocumentWithoutFile(String ext) {
        Knowledge knowledge = new Knowledge();
        knowledge.setName("解析测试-库-" + System.nanoTime());
        knowledge.setBusinessType("USER");
        knowledge.setBusinessId("1");
        knowledge.setIsPublic(false);
        knowledgeService.save(knowledge);

        KnowledgeDocument document = new KnowledgeDocument();
        document.setKnowledgeId(knowledge.getId());
        document.setFileName("sample." + ext);
        document.setExt(ext);
        document.setFileSize(128L);
        document.setProcessStatus("PENDING");
        documentService.save(document);
        return document.getId();
    }

    private DocTask latestTask(Long docId) {
        return docTaskService.lambdaQuery().eq(DocTask::getDocId, docId).orderByDesc(DocTask::getId).last("limit 1").one();
    }

    private int taskCount(Long docId) {
        Integer count = jdbc.queryForObject("select count(*) from kg_doc_task where doc_id = ?", Integer.class, docId);
        return count == null ? 0 : count;
    }

    private int tableCount() {
        try {
            Integer count = jdbc.queryForObject(
                    "select count(*) from pg_tables where schemaname = 'public' and tablename like 'kg\\_%'",
                    Integer.class);
            return count == null ? -1 : count;
        } catch (Exception e) {
            return -1;
        }
    }
}
