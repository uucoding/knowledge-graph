# AGENTS.md

本文件为在此仓库工作的 AI 代理提供指引。

## 当前状态（务必先读）

本仓库正处于 `refactor/pgvector-boot4` 分支的重构中途：技术栈已切换为 Spring Boot 4.1.1 + Spring AI 2.0.1 + JDK 21，用 PostgreSQL/pgvector + Redis 取代 MySQL + Neo4j + Milvus。对外接口仍只有 `GET /api/health`；`docs/schema.sql` 的 16 张 `kg_*` 表已落成数据访问骨架（`entity`/`mapper`/`service`/`service.impl`/`vo`/`dto`/`handler`/`config`/`utils`，一表一实体一 Mapper 一 Service）。业务代码目前只有文档解析：`rag.etl.extract` 包（`DocumentParseService` 统一入口 + PDF/docx/md/txt 四个策略实现，即原顶层 `parser` 包）与 `enums` 包（任务类型/任务状态/解析状态）；**没有 controller，也没有切块、向量化与任务消费者**——`DocumentParseService` 只入队 PARSE 任务并流转状态，解析结果作为内存对象返回调用方。

`README.md`、`docs/DEPLOY.md`、`docs/README_BACKUP.md`、`docs/sql/init.sql` 仍描述**已废弃**的旧栈。当前事实与约束以 `PRODUCT.md` 为准；在采信任何接口清单、表名、依赖说明之前，先核对它。

## 目录结构

仓库根目录即 Maven 工程（包名 `com.uka.knowledge`），前端在 `knowledge-ui/`（独立的 pnpm 包，不是 Maven 模块）。

RAG 相关代码一律聚合在 `rag` 包下，按 ETL 阶段与运行路径分目录，对应关系与 schema 的两段状态机一致（`kg_document.process_status` = 解析段，`kg_doc_version.index_status` = 索引段）：

- `rag/etl/extract` — 原件字节 → 结构化文本（`DocumentParseService` 门面 + PDF/docx/md/txt 四个 `DocumentParser` 策略）。即重命名前的顶层 `parser` 包。
- `rag/etl/model` — 阶段间共享的中间表示（`ParseResult`/`ParsedPage`/`PageSection`/`ParseWarning`），只依赖 Lombok，不 import 任何阶段包。
- `rag/etl/transform` — 清洗与分块，产出 `kg_doc_chunk` 正文。
- `rag/etl/load` — 向量化（`bge-m3`，1024 维）与写入。
- `rag/retrieval` — 召回、重排、引用生成。
- `rag/evaluation` — 检索与答案质量评估。

后四个（`transform`/`load`/`retrieval`/`evaluation`）是**约定好的落位，目前还没有代码**：新代码写进对应阶段，不要在 `rag` 或 `rag/etl` 根下平铺业务类，也不要为尚未落地的阶段提前建空目录。阶段之间传数据一律走 `rag/etl/model`，不要从一个阶段包引另一个阶段的类。

## 命令

后端必须用 JDK 21，而 PATH 上的 `java` 是 17：

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) mvn test          # 或 ... mvn spring-boot:run
cd knowledge-ui && pnpm install && pnpm dev                  # 只用 pnpm，不要用 npm/yarn 锁文件
```

- `KnowledgeApplicationTests` 是 `@SpringBootTest`，因此 `mvn test` 需要 PostgreSQL（`knowledge_graph` 库）和 Redis 可用——它失败通常是连不上服务，而不是代码问题。
- PostgreSQL/Redis 跑在 Docker 容器里（`pgvector_postgres`、`redis-stack`），**宿主机没有 psql**：库操作一律走 `docker exec pgvector_postgres psql -U root -d knowledge_graph [-Atc "..."]`，喂文件用 `docker exec -i ... < docs/schema.sql`。改表结构必须同步改 `docs/schema.sql` 并重跑（第 14 节自检会拦住实库与文件的漂移）。
- Vite 开发服务器端口是 **3000**（README 写的 5173 已过时），`/api` 代理到 `http://localhost:8080`，可用 `VITE_API_TARGET` 覆盖。

## 后端约定

- 新增控制器统一返回 `{code, message, data}` 包装体，成功时 `code: 200`：`knowledge-ui/src/api/request.js` 会把其他 code 判为失败，并对非 GET 请求用 `ElMessage` 弹出 `message`。
- MyBatis-Plus 已全局配置：表名前缀 `kg_`、逻辑删除属性 `deleted`（列名 `is_deleted`，PG `BOOLEAN`）、雪花主键 `assign_id`、下划线转驼峰。表结构唯一来源是 `docs/schema.sql`（该目录被 gitignore），库内不放触发器与函数，派生值由应用写。
- 数据访问层硬约定（改实体前先读）：
  - `application.yml` 的 `logic-delete-field` 配的是**实体属性名** `deleted`，不是列名——MP 3.5.17 的 `TableFieldInfo` 用 `property.equals(logicDeleteField)` 判定，配成 `is_deleted` 永远不命中任何驼峰属性。同时 `BaseEntity.deleted` 必须显式标 `@TableLogic(value="false", delval="true")`，两者缺一就退化成物理 DELETE（无软删过滤）。
  - 布尔列 Java 侧一律包装类 `Boolean`，属性名去掉 `is` 前缀，真实列名靠 `@TableField("is_deleted")` 钉住。`is_deleted` 自 schema v6 起是 PG `BOOLEAN`（曾是 `SMALLINT` 0/1，但 Boolean 参数写不进 smallint 列）；`yml` 里的 `logic-delete-value` 必须是 `true/false` 字面量，留 `1/0` 会让每条查询报 `operator does not exist: boolean = integer`。
  - 每个实体显式写 `@TableName("kg_xxx")`：注解带 value 时不叠加全局 `kg_` 前缀（已反编译确认），于是类名与表名解耦（`StoredFile`/`KnowledgeDocument` 规避 `java.io.File`/`org.w3c.dom.Document`）。删掉注解表名会随类名漂移。
  - 特殊列走自定义处理器：`kg_doc_chunk.embedding` 用 `PgVectorTypeHandler`（`float[]` + `select=false` + `autoResultMap`）；JSONB 必须用 `JsonbTypeHandler`，因为 MP 自带的 `AbstractJsonTypeHandler` 无条件 `setString` 且忽略 `jdbcType`，PG 拒绝 varchar→jsonb。
  - `create_by`/`update_by` 无 DB 默认值是刻意的（漏填要响亮报错），由 `MyMetaObjectHandler` 填；无请求上下文时取 `SecurityUtils` 的 `SYSTEM=0`。
- 注释只写事实，不写理由：字段/方法注释说明"是什么"（列名、PG 类型、`ck_*`/`uk_*`/`idx_*` 约束名、取值范围、可否为 null、返回形状），类级 Javadoc 说明"这个类管哪张表/哪种格式、依赖哪些列与配置"，最多附一句结论性约束。不写设计推演、"不这么写就会炸"的后果链、实测与反编译过程——这类内容写进本文件或 `docs/`，不写进代码注释。
  代码注释里不要引用 `docs/schema.sql` 的章节号或 R1~R8 规则号（该文件被 gitignore，编号会漂成对不上的指针）。
- 日志：类上加 Lombok `@Slf4j`（跟 `GlobalExceptionHandler` 现有写法一致，不要手写 `LoggerFactory.getLogger`）。每个**业务方法**（controller/service.impl）进出都要留日志，用于排查请求：入口 `log.info` 打关键入参（ID、分页、类型等，不要打整个大对象、全量列表、密码或文件内容）；出口打结果摘要（主键 id、影响行数、任务状态）；失败或异常路径用 `log.warn` 带上下文再抛。占位符 `{}` 拼参，别用 `+` 串接；避免在循环里逐条打印。`application.yml` 已把 `com.uka.knowledge` 设为 `DEBUG`，调试性的 `log.debug` 在本项目免加开关即可见。
- 分层骨架的正确性由 `BaseLayerSmokeTest` 兜住：软删走 UPDATE 且推进 `update_time`、审计列填充、向量与 JSONB 读写往返、`create_time` 与会话 `localtimestamp` 对齐（单一时钟哨兵）。改这些约定时同步改它。
- 时间列是 `TIMESTAMP`（不带时区），时区被刻意钉成 `Asia/Shanghai` 三处：`application.yml` 的 `hikari.connection-init-sql`、`pom.xml` 里 spring-boot 插件的 `jvmArguments` 与 surefire 的 `argLine`。三者缺一，同一行的 `create_time`（DB 默认值）和 `update_time`（应用写入）就会差整时区；不要把列改成 `TIMESTAMPTZ`，也不要删这些参数。
- `mvn test` 与 `mvn spring-boot:run` 走的是 pom 里的时区参数；`java -jar` 和 IDEA 的 Application 运行配置不继承，需自行加 `-Duser.timezone=Asia/Shanghai` 或设置容器 `TZ`。
- pgvector 维度固定为 1024 以匹配 `bge-m3` 向量模型；更换模型必须同步修改 `application.yml` 的 `spring.ai.vectorstore.pgvector.dimensions` 及已有向量表。

## 前端

`knowledge-ui/` 是**旧版**界面，仅作为能力与交互参考；后续重做会替换它，而不是在旧视觉体系上继续叠加。界面文案中文优先。

涉及设计的工作遵循 `impeccable` 技能：改 UI 前先跑它的 context 启动器，并阅读 `PRODUCT.md`、`DESIGN.md`（设计令牌在其 front matter 中）以及对应的 `.impeccable/surfaces/*.md` 简报。

## 提交与仓库习惯

- 只有 `docs/`、`/.qoder/`、`/uploads/` 被 gitignore（`docs/` 下的内容未纳入版本控制，别假设改动会被提交）。`.agents/`（技能定义）与 `.impeccable/`（PRODUCT/DESIGN 令牌、surfaces 简报、critique）**已被 git 跟踪**，改完要一起提交，不要当成临时目录。
- 提交信息用 Conventional Commits，标题用中文：`refactor(core): 清空业务代码，重置为可启动最小骨架`。
