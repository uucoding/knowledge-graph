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
 * 表名约定（前缀 {@code kg_}）、雪花主键、逻辑删除取值在 {@code application.yml} 的
 * {@code mybatis-plus.global-config} 里，这里不重复设置。
 * <p>
 * 未配置：VectorStore 相关 bean（{@code initialize-schema=false}，向量检索走 {@code kg_doc_chunk} 的显式 SQL）、
 * 多租户插件、乐观锁插件（16 张表无 version 列）、全表更新删除拦截。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Configuration
// 声明 @MapperScan 后 starter 的自动扫描会退让，新 Mapper 必须落在 basePackages 里，接口上不需要标 @Mapper。
// excludeFilters 排除公共父接口 BaseMapper：它不对应任何表，注册进来只会多一个不可用的 bean。
@MapperScan(
        basePackages = "com.uka.knowledge.mapper",
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX,
                pattern = "com\\.uka\\.knowledge\\.mapper\\.BaseMapper"))
public class MybatisPlusConfig {

    /** 分页插件，方言显式 {@link DbType#POSTGRE_SQL}（生成 {@code limit ? offset ?}）。 */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.POSTGRE_SQL);
        // 单页上限 1000
        pagination.setMaxLimit(1000L);
        // 页码超过总页数时返回空列表，不回绕到最后一页
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);

        return interceptor;
    }

    /** 注入 {@code deleteByIdWithFill}，让逻辑删除也走审计填充，详见 {@link KgSqlInjector}。 */
    @Bean
    public ISqlInjector sqlInjector() {
        return new KgSqlInjector();
    }
}
