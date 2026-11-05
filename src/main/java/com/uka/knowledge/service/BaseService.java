package com.uka.knowledge.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uka.knowledge.dto.PageQuery;

/**
 * 本项目 Service 的统一父接口，继承 {@code com.baomidou.mybatisplus.spring.service.IService}
 * （3.5.17 该类在 {@code spring.service} 包下，{@code extension.service} 里没有）。
 * 单表能力用继承来的方法；本层只加两项：统一分页入参 {@link #pageQuery} 与带审计的删除
 * {@link #removeByIdWithFill}。业务方法写在各表的 {@code XxxService} 里。
 *
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public interface BaseService<T> extends com.baomidou.mybatisplus.spring.service.IService<T> {

    /**
     * 不带条件的分页查询，入参是 {@link PageQuery}（{@code pageNum}/{@code pageSize} 与前端参数同名），
     * 非法值在内部归一。
     *
     * @param query 分页参数，内部会做非法值归一
     * @return 当前页数据与总数
     */
    default Page<T> pageQuery(PageQuery query) {
        return page(new Page<>(query.normalizedPageNum(), query.normalizedPageSize()));
    }

    /**
     * 带条件的分页查询，条件用 {@code Wrappers.lambdaQuery(Xxx.class)} 构造。
     * {@code is_deleted = false} 由框架自动追加，手写条件里不必再带一份。
     *
     * @param query 分页参数
     * @param wrapper 查询条件，可为 null（等价于无条件分页）
     * @return 当前页数据与总数
     */
    default Page<T> pageQuery(PageQuery query, Wrapper<T> wrapper) {
        return page(new Page<>(query.normalizedPageNum(), query.normalizedPageSize()), wrapper);
    }

    /**
     * 逻辑删除一条记录，并改写 {@code update_by}/{@code update_time}；
     * 与继承来的 {@code removeById(id)} 的差别就在是否留下操作人与操作时间。
     * 业务删除一律用本方法，{@code removeById(id)} 只给回填与迁移脚本。实现在 {@code BaseServiceImpl}。
     *
     * @param entity 待删除实体，至少要有 id
     * @return 是否真的删掉了一行；行不存在或已是软删状态时返回 false
     */
    boolean removeByIdWithFill(T entity);
}
