package com.uka.knowledge.mapper;

/**
 * 本项目 Mapper 的统一父接口，继承 {@code com.baomidou.mybatisplus.core.mapper.BaseMapper}
 * （必须写全限定名：本接口同名，{@code extends BaseMapper<T>} 会指向自己）。
 * 只新增 {@link #deleteByIdWithFill}；单表 CRUD 用继承来的
 * （{@code insert}/{@code deleteById}/{@code updateById}/{@code selectById}/{@code selectList}/
 * {@code selectPage}/{@code selectCount}/{@code selectMaps} 等）。
 *
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public interface BaseMapper<T> extends com.baomidou.mybatisplus.core.mapper.BaseMapper<T> {

    /**
 * 逻辑删除并触发审计填充（{@code update_by}/{@code update_time}），
 * 由 {@code config.KgSqlInjector} 注入的 {@code deleteByIdWithFill} 语句实现。
 * 与继承来的 {@code deleteById(id)} 的区别是本方法<b>传实体</b>，{@code updateFill} 才拿得到填充上下文。
 * <p>
 * 参数不加 {@code @Param}：注入的 SQL 按“参数对象就是实体”做属性反射（{@code #{updateBy}}、{@code #{id}}），
 * 加了 {@code @Param("et")} 会变成 Map 键并抛 {@code BindingException}。
 * 传入的实体建议只填 id：strict 填充不覆盖非 null 字段，整行回传会把旧的 {@code updateTime} 原样写回。
 * </p>
 *
 * @param entity 待删除实体，至少要有 id
 * @return 受影响行数；0 表示 id 不存在或已是软删状态
 */
    int deleteByIdWithFill(T entity);
}
