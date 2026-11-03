package com.uka.knowledge.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uka.knowledge.dto.PageQuery;

/**
 * 本项目 Service 的统一父接口。
 * <p>
 * 继承 {@code com.baomidou.mybatisplus.spring.service.IService}（注意 3.5.17 已经把这个类
 * 从 {@code extension.service} 挪到了 {@code spring.service} 包下，老包名在本项目里<b>不存在</b>）。
 * 单表能力一律用继承来的，<b>不要在这里重复声明</b> {@code save/getById/list/update/remove/count/page}：
 * 重复声明会把 default 方法变成抽象方法，逼着每个 ServiceImpl 各写一遍一样的实现。
 * </p>
 * <p>
 * 这一层只加两类东西：分页入参的统一口径（{@link #pageQuery}）和带审计的删除（{@link #removeByIdWithFill}）。
 * 业务方法留在各表的 {@code XxxService} 里，不要往这里塞。
 * </p>
 *
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public interface BaseService<T> extends com.baomidou.mybatisplus.spring.service.IService<T> {

    /**
     * 不带条件的分页查询。
     * <p>
     * 入参用本项目的 {@link PageQuery}（{@code pageNum}/{@code pageSize}，与前端发的参数名一致），
     * 而不是 MyBatis-Plus 的 {@code Page}——否则每个调用点都要自己翻译一次参数名，
     * 而翻译错了不会报错，只是永远返回第一页。
     * </p>
     *
     * @param query 分页参数，内部会做非法值归一
     * @return 当前页数据与总数
     */
    default Page<T> pageQuery(PageQuery query) {
        return page(new Page<>(query.normalizedPageNum(), query.normalizedPageSize()));
    }

    /**
     * 带条件的分页查询。
     * <p>
     * 条件请用 {@code Wrappers.lambdaQuery(Xxx.class)} 构造，别拼字符串列名：
     * 逻辑删除的 {@code is_deleted = false} 由框架自动追加，手写条件里再带一份
     * {@code is_deleted} 判断是冗余且容易与 {@code @TableLogic} 的取值口径打架。
     * </p>
     *
     * @param query 分页参数
     * @param wrapper 查询条件，可为 null（等价于无条件分页）
     * @return 当前页数据与总数
     */
    default Page<T> pageQuery(PageQuery query, Wrapper<T> wrapper) {
        return page(new Page<>(query.normalizedPageNum(), query.normalizedPageSize()), wrapper);
    }

    /**
     * 逻辑删除一条记录，并把 {@code update_by}/{@code update_time} 一并改写。
     * <p>
     * 与各表直接继承的 {@code removeById(id)} 的差别只在“有没有留下操作人与操作时间”。
     * 本库所有表的 {@code update_by} 列注释都写着“删除动作也会改写，即最后操作人”，
     * 所以<b>业务代码删除一律用这个方法</b>；{@code removeById(id)} 留给回填/迁移脚本。
     * </p>
     * <p>
     * 实现在 {@code BaseServiceImpl}（只有那里能拿到 baseMapper），返回 false 表示
     * 行不存在或已经是已删状态，不抛异常。
     * </p>
     *
     * @param entity 待删除实体，至少要有 id
     * @return 是否真的删掉了一行
     */
    boolean removeByIdWithFill(T entity);
}
