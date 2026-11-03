package com.uka.knowledge.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.injector.ISqlInjector;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

/**
 * MyBatis-Plus 装配：Mapper 扫描、分页方言、逻辑删除的补充语句。
 * <p>
 * 这里只放<b>框架级</b>配置；表结构约定（表名前缀、雪花主键、逻辑删除取值）在
 * {@code application.yml} 的 {@code mybatis-plus.global-config} 里，两边不要重复设，
 * 尤其不要在实体上再写 {@code @TableName(keepGlobalPrefix = true)} 之类的东西去凑。
 * </p>
 * <p>
 * 刻意<b>没有</b>的东西，加之前先确认是不是必要的：
 * <ul>
 *   <li>{@code VectorStore} 相关 bean：{@code spring.ai.vectorstore.pgvector.initialize-schema} 保持 false，
 *       自动建的 {@code vector_store} 表不存在，注入并使用它必炸；向量检索一律走
 *       {@code kg_doc_chunk} 的显式 SQL。</li>
 *   <li>多租户插件：租户模型未定（PRODUCT.md 待决事实），本库当前是单租户。</li>
 *   <li>乐观锁插件：16 张表都没有 version 列，加了也没字段可用。</li>
 *   <li>块攻击防护/全表更新删除拦截：本库没有物理 DELETE 的业务路径（软删由 @TableLogic 接管）。</li>
 * </ul>
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Configuration
// 扫描本项目的 Mapper 包。MP 的 starter 在缺 @MapperScan 时只自动扫描带 @Mapper 注解的接口，
// 与其在 16 个接口上各写一遍 @Mapper，不如在这里统一声明一次。
// 注意：一旦声明 @MapperScan，starter 的自动扫描会退让（ConditionalOnMissingBean(MapperScannerConfigurer)），
// 所以新加的 Mapper 必须落在下面这个包里，否则不会被注册。
// excludeFilters 是为了把公共父接口 com.uka.knowledge.mapper.BaseMapper 自己排除掉：
// 扫描器会把包内<b>每个接口</b>都注册成 MapperFactoryBean，而父接口不对应任何表，
// 留下它只会多一个没法使用、还会让 getBeanNamesForType(BaseMapper.class) 多出 1 个的 bean。
@MapperScan(
        basePackages = "com.uka.knowledge.mapper",
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX,
                pattern = "com\\.uka\\.knowledge\\.mapper\\.BaseMapper"))
public class MybatisPlusConfig {

    /**
     * 分页插件。
     * <p>
     * 方言必须显式写 {@link DbType#POSTGRE_SQL}：不写时插件要从连接元数据猜数据库类型，
     * 猜错会生成 MySQL 风格的 {@code limit a,b}，而 PostgreSQL 只接受 {@code limit ? offset ?}。
     * </p>
     *
     * @return 已装配分页内部拦截器的 MyBatis-Plus 插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.POSTGRE_SQL);
        // 单页上限 1000：kg_doc_chunk 每行带着 1024 维向量（文本形式约 4KB），
        // 一次不带 count 的全量列表足以把连接和内存拖垮，宁可在这里截断。
        pagination.setMaxLimit(1000L);
        // 请求页码超过总页数时返回空列表，而不是回绕到最后一页。
        // 回绕会让前端“翻页到底再翻一次”看到重复数据，且 total 与 records 对不上。
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);

        return interceptor;
    }

    /**
     * 注入 {@code deleteByIdWithFill}：默认的 {@code deleteById} 不带实体参数，
     * 逻辑删除时不会触发 {@code MyMetaObjectHandler#updateFill}，于是 schema 里
     * “删除动作也改写最后操作人/最后操作时间”的约定落空。详见 {@link KgSqlInjector}。
     *
     * @return 在默认方法集之上追加逻辑删除填充语句的 SQL 注入器
     */
    @Bean
    public ISqlInjector sqlInjector() {
        return new KgSqlInjector();
    }
}
