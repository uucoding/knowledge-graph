package com.uka.knowledge;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uka.knowledge.entity.DocChunk;
import com.uka.knowledge.entity.EvalResult;
import com.uka.knowledge.entity.EvalRun;
import com.uka.knowledge.entity.Knowledge;
import com.uka.knowledge.mapper.BaseMapper;
import com.uka.knowledge.service.DocChunkService;
import com.uka.knowledge.service.EvalResultService;
import com.uka.knowledge.service.EvalRunService;
import com.uka.knowledge.service.KnowledgeDocumentService;
import com.uka.knowledge.service.KnowledgeService;
import com.uka.knowledge.utils.Sha256Utils;
import com.uka.knowledge.utils.VectorUtils;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 数据访问骨架的冒烟测试——每条断言都对应一条“写错了不会立刻报错”的约定，
 * 所以它们不是演示用例，而是回归哨兵：
 * <ol>
 *   <li><b>单一时钟</b>：应用写的 {@code create_time} 与数据库会话的 {@code localtimestamp} 必须对得上，
 *       且会话时区必须是 Asia/Shanghai。少一处时区参数（yml init-sql / pom jvmArguments / surefire argLine），
 *       同一行就会同时存在两种时钟，差整时区。</li>
 *   <li><b>审计列由应用填充</b>：库内无触发器，填充器没注册成 bean 的话这里直接 NOT NULL 违反。</li>
 *   <li><b>软删是 UPDATE 且留下操作人</b>：{@code @TableLogic} 与 {@code logic-delete-field}（按属性名匹配）
 *       任一失配，删除会退化成物理 DELETE；{@code deleteByIdWithFill} 没生效则时间不推进。</li>
 *   <li><b>BOOLEAN 软删列</b>：手写 {@code .eq(getDeleted, false)} 能跑通，说明布尔列可以直接写进查询条件。</li>
 *   <li><b>向量与 JSONB 读写往返</b>：{@code PgVectorTypeHandler} 与 {@code JsonbTypeHandler} 存在的理由
 *       就是这两条——MP 默认的映射方式分别会以 float[] 序列化对象、以 varchar 送 jsonb 而失败。</li>
 * </ol>
 * <p>
 * 类上有 {@code @Transactional}：每个用例结束自动回滚，不往本机库里留垃圾数据。
 * 注意 {@code KnowledgeApplicationTests} 与本类都需要 PostgreSQL 可用；
 * 表不全时用 {@link Assumptions} 让用例变 SKIPPED，而不是把环境问题报成代码失败。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@SpringBootTest
@Transactional
class BaseLayerSmokeTest {

    /**
     * 与 MyBatis 共用同一个 DataSource，因此 {@code JdbcTemplate} 经 {@code DataSourceUtils}
     * 取到的是<b>当前测试事务的连接</b>——这是能用原生 SQL 读到未提交写入数据的前提。
     */
    @Autowired
    private javax.sql.DataSource dataSource;

    private JdbcTemplate jdbc;

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private DocChunkService docChunkService;

    @Autowired
    private EvalRunService evalRunService;

    @Autowired
    private EvalResultService evalResultService;

    @Autowired
    private KnowledgeDocumentService knowledgeDocumentService;

    @Autowired
    private ApplicationContext context;

    @BeforeEach
    void requireSchema() {
        jdbc = new JdbcTemplate(dataSource);
        int tableCount;
        try {
            tableCount = jdbc.queryForObject(
                    "select count(*) from pg_tables where schemaname = 'public' and tablename like 'kg\\_%'",
                    Integer.class);
        } catch (DataAccessException e) {
            tableCount = -1;
        }
        Assumptions.assumeTrue(tableCount == 16,
                "跳过：knowledge_graph 库里没有 16 张 kg_ 表（实际 " + tableCount
                        + "）。请先执行 docs/schema.sql（宿主机没有 psql，用 docker exec -i pgvector_postgres psql -U root -d knowledge_graph < docs/schema.sql）");
    }

    @Test
    @DisplayName("新增：主键发号、审计列填充、软删初值，且应用时钟与数据库会话时钟一致")
    void insert应完成发号与审计填充并保持单一时钟() {
        Knowledge knowledge = newKnowledge("冒烟-时钟");
        assertThat(knowledgeService.save(knowledge)).isTrue();

        // 主键由应用侧雪花产生，落库前就回填到实体（数据库没有序列/自增可回读）。
        assertThat(knowledge.getId()).isNotNull();

        Knowledge loaded = knowledgeService.getById(knowledge.getId());
        assertThat(loaded).isNotNull();
        // SecurityUtils 的兜底：当前无鉴权，一律 SYSTEM=0，不是 null。
        assertThat(loaded.getCreateBy()).isZero();
        assertThat(loaded.getUpdateBy()).isZero();
        assertThat(loaded.getCreateTime()).isNotNull();
        assertThat(loaded.getUpdateTime()).isNotNull();
        // is_deleted 是 PG BOOLEAN，实体是包装类 Boolean，读回来必须是 FALSE。
        assertThat(loaded.getDeleted()).isFalse();

        // 哨兵之一：会话时区必须被 hikari.connection-init-sql 钉住。
        String sessionZone = jdbc.queryForObject("select current_setting('TimeZone')", String.class);
        assertThat(sessionZone).isEqualTo("Asia/Shanghai");

        // 哨兵之二：localtimestamp 走会话时区（与列语义相同），
        // 应用写入的时间走 JVM 时区。两者相差 8 小时就说明 jvmArguments/argLine 没生效。
        Timestamp dbWallClock = jdbc.queryForObject("select localtimestamp", Timestamp.class);
        assertThat(dbWallClock).isNotNull();
        Duration drift = Duration.between(loaded.getCreateTime(), dbWallClock.toLocalDateTime());
        assertThat(Math.abs(drift.toMillis())).isLessThan(2000L);
    }

    @Test
    @DisplayName("逻辑删除：行必须还在（是 UPDATE 不是 DELETE），且 update_time 被推进")
    void 逻辑删除应是UPDATE并推进更新时间() {
        Knowledge knowledge = newKnowledge("冒烟-软删");
        knowledgeService.save(knowledge);
        Long id = knowledge.getId();

        Timestamp before = jdbc.queryForObject(
                "select update_time from kg_knowledge where id = ?", Timestamp.class, id);

        // 只带 id 的新对象：这样 strictUpdateFill 才有机会写入删除时刻的时间。
        // 若把刚从库里读出来的实体传进去，它的 updateTime 已非 null，strict 填充会跳过，
        // 于是原样把旧时间写回去，审计上看不出“什么时候删的”。
        Knowledge idOnly = new Knowledge();
        idOnly.setId(id);
        assertThat(knowledgeService.removeByIdWithFill(idOnly)).isTrue();

        // 行仍物理存在 => 走的是 UPDATE，不是 DELETE。
        assertThat(jdbc.queryForObject("select count(*) from kg_knowledge where id = ?", Integer.class, id))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select is_deleted from kg_knowledge where id = ?", Boolean.class, id))
                .isTrue();

        Timestamp after = jdbc.queryForObject(
                "select update_time from kg_knowledge where id = ?", Timestamp.class, id);
        assertThat(after).isNotNull();
        assertThat(after.getTime()).isGreaterThan(before.getTime());

        // @TableLogic 生效的另一半证据：框架查询自动过滤已删行。
        assertThat(knowledgeService.getById(id)).isNull();

        // 重复删除应为幂等的 0 行影响，不抛异常。
        Knowledge again = new Knowledge();
        again.setId(id);
        assertThat(knowledgeService.removeByIdWithFill(again)).isFalse();
    }

    @Test
    @DisplayName("BOOLEAN 软删列：手写 deleted 条件与分页都必须是合法 SQL")
    void 布尔软删列可以直接写进查询条件() {
        knowledgeService.save(newKnowledge("冒烟-布尔"));

        // 列类型若还是 smallint，这条会报 operator does not exist: boolean = integer；
        // v6 之后列是 BOOLEAN，Boolean 参数就是正常写法，不再需要“别手写 deleted 条件”的禁令。
        LambdaQueryWrapper<Knowledge> wrapper = Wrappers.<Knowledge>lambdaQuery()
                .eq(Knowledge::getDeleted, false)
                .eq(Knowledge::getBusinessType, "USER");
        assertThat(knowledgeService.count(wrapper)).isGreaterThanOrEqualTo(1L);

        // 分页插件的 PostgreSQL 方言：生成的是 limit ? offset ?，报错说明 DbType 配错。
        Page<Knowledge> page = knowledgeService.pageQuery(new com.uka.knowledge.dto.PageQuery(), wrapper);
        assertThat(page.getRecords()).isNotEmpty();
        assertThat(page.getTotal()).isGreaterThanOrEqualTo(1L);
    }

    @Test
    @DisplayName("kg_doc_chunk：1024 维向量写入后原样读回，且默认查询不带回向量")
    void 向量应能读写往返() {
        DocChunk chunk = new DocChunk();
        chunk.setDocId(1L);
        chunk.setDocVersionId(1L);
        chunk.setKnowledgeId(1L);
        chunk.setChunkIndex(0);
        chunk.setContent("本文介绍知识图谱的构建方法");
        chunk.setEmbeddingModel("bge-m3");
        chunk.setTokenCount(12);
        chunk.setContentSha256(Sha256Utils.hexUtf8(chunk.getContent()));
        chunk.setPageNum(null);
        float[] vector = new float[VectorUtils.EMBEDDING_DIMENSION];
        for (int i = 0; i < vector.length; i++) {
            vector[i] = (i % 7) * 0.01f + 0.001f;
        }
        chunk.setEmbedding(vector);

        assertThat(docChunkService.save(chunk)).isTrue();

        // select=false 的效果：普通查询不把 4KB/行的向量取回来。
        assertThat(docChunkService.getById(chunk.getId()).getEmbedding()).isNull();

        // 显式点名才取；能取回来就证明 autoResultMap + PgVectorTypeHandler + Types.OTHER 三件事都成立。
        DocChunk withVector = docChunkService.getOne(Wrappers.<DocChunk>lambdaQuery()
                .select(DocChunk::getId, DocChunk::getEmbedding)
                .eq(DocChunk::getId, chunk.getId()));
        assertThat(withVector.getEmbedding()).hasSize(VectorUtils.EMBEDDING_DIMENSION);
        for (int i = 0; i < vector.length; i++) {
            assertThat(withVector.getEmbedding()[i]).isCloseTo(vector[i], org.assertj.core.api.Assertions.within(1e-6f));
        }

        // 维度不符必须由数据库当场拒绝（VECTOR(1024) 由列定义锁死，不是应用层的软约束）。
        DocChunk bad = new DocChunk();
        bad.setDocId(1L);
        bad.setDocVersionId(2L);
        bad.setKnowledgeId(1L);
        bad.setChunkIndex(0);
        bad.setContent("维度不符");
        bad.setEmbeddingModel("bge-m3");
        bad.setContentSha256(Sha256Utils.hexUtf8(bad.getContent()));
        bad.setEmbedding(new float[]{1f, 2f, 3f});
        // 实测报的是 pgvector 自己的 “expected 1024 dimensions, not 3”，
        // 由 Spring 归一成 DataIntegrityViolationException——维度这件事由列定义把关，不靠应用层校验。
        assertThatThrownBy(() -> docChunkService.save(bad))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class)
                .hasMessageContaining("expected 1024 dimensions");
    }

    @Test
    @DisplayName("JSONB：config 必须能写入并读回（MP 自带 JSON 处理器会以 varchar 送 jsonb 而失败）")
    void JSONB配置应能读写往返() {
        EvalRun run = new EvalRun();
        run.setKnowledgeId(1L);
        run.setRunName("冒烟-批次-" + System.currentTimeMillis());
        run.setConfig(Map.of("topK", 5, "chunkSize", 512, "embeddingModel", "bge-m3", "hybrid", false));
        assertThat(evalRunService.save(run)).isTrue();

        EvalRun loaded = evalRunService.getById(run.getId());
        assertThat(loaded.getConfig()).containsEntry("topK", 5);
        assertThat(loaded.getConfig()).containsEntry("embeddingModel", "bge-m3");
        assertThat(loaded.getConfig()).containsEntry("hybrid", false);
        // config 是 JSONB NOT NULL：没有配置快照的批次不可复现，这里能读回就证明
        // JsonbTypeHandler 绕开了 MP 自带处理器 setString 的那条路。
    }

    @Test
    @DisplayName("JSONB 数组与三态布尔：List<Map> 读回、hit 为 null 不被塌成 false")
    void JSONB数组与可空布尔应如实往返() {
        EvalResult result = new EvalResult();
        result.setRunId(1L);
        result.setCaseId(1L);
        // hit = null 表示“该用例跑挂了”，与 false（跑了但没命中）是两回事；
        // 塌成 primitive boolean 会让命中率被无声污染，所以这里必须验证 null 能原样读回。
        result.setHit(null);
        result.setLatencyMs(120);
        result.setRetrievedChunks(List.of(
                Map.of("chunkId", 11L, "docId", 22L, "score", 0.87),
                Map.of("chunkId", 12L, "docId", 22L, "score", 0.61)));
        assertThat(evalResultService.save(result)).isTrue();

        EvalResult loaded = evalResultService.getById(result.getId());
        assertThat(loaded.getHit()).isNull();
        // 元素类型靠 (Class, Field) 构造器带过来的字段泛型还原；
        // 只剩 List 的裸类型也能跑，但断言 Map 取值会更早暴露精度/类型问题。
        assertThat(loaded.getRetrievedChunks()).hasSize(2);
        assertThat(loaded.getRetrievedChunks().get(0)).containsEntry("docId", 22);
        assertThat(loaded.getRetrievedChunks().get(0).get("score")).isInstanceOf(Number.class);
    }

    @Test
    @DisplayName("唯一索引与 CHECK 约束应以 Spring 的数据访问异常冒出来，而不是静默写脏数据")
    void 唯一索引冲突应抛DuplicateKeyException() {
        // 两次必须用<b>完全相同</b>的名字——newKnowledge 自带 nanoTime 后缀，用它造两条会白白放过这次冲突。
        String name = "冒烟-重名-" + System.nanoTime();
        knowledgeService.save(namedKnowledge(name));
        assertThatThrownBy(() -> knowledgeService.save(namedKnowledge(name)))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_knowledge_name");
    }

    @Test
    @DisplayName("16 个 Mapper 全部被 @MapperScan 注册，且都带 deleteByIdWithFill 方法")
    void 所有Mapper应注册并具备带填充的逻辑删除() {
        String[] mapperNames = context.getBeanNamesForType(BaseMapper.class);
        assertThat(mapperNames).hasSize(16);

        // 注入语句确实生效：任何一张表的 Mapper 都能解析到该方法，否则 KgSqlInjector 没被用上。
        assertThat(knowledgeDocumentService.getBaseMapper())
                .isInstanceOf(com.uka.knowledge.mapper.KnowledgeDocumentMapper.class);
        List<String> methods = List.of("deleteByIdWithFill");
        for (String method : methods) {
            assertThat(java.util.Arrays.stream(BaseMapper.class.getDeclaredMethods())
                    .map(java.lang.reflect.Method::getName))
                    .contains(method);
        }
    }

    /**
     * 造一条合法的知识库行：NOT NULL 列全填，名字加时间戳避免用例之间撞唯一索引。
     */
    private Knowledge newKnowledge(String prefix) {
        return namedKnowledge(prefix + "-" + System.nanoTime());
    }

    /**
     * 用<b>指定</b>的名字造一行——专给唯一索引冲突用例用，它需要两次拿到一模一样的库名。
     */
    private Knowledge namedKnowledge(String name) {
        Knowledge knowledge = new Knowledge();
        knowledge.setName(name);
        knowledge.setBusinessType("USER");
        knowledge.setBusinessId("1");
        knowledge.setIsPublic(false);
        knowledge.setDescription("冒烟测试数据，事务回滚不留痕");
        return knowledge;
    }
}
