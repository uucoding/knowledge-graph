package com.uka.knowledge.service.impl;

import com.uka.knowledge.mapper.BaseMapper;
import com.uka.knowledge.service.BaseService;

/**
 * 本项目 Service 实现的统一基类，继承 {@code com.baomidou.mybatisplus.spring.service.impl.ServiceImpl}。
 * 泛型 {@code M} 约束成 {@code com.uka.knowledge.mapper.BaseMapper}（它继承 MP 的同名接口），
 * 因此这里既能用父类全部实现，也能直接拿到 {@code deleteByIdWithFill}，子服务不必向下转型。
 * 抽象类，不标 {@code @Service}，bean 是各表的 {@code XxxServiceImpl}。
 * 写方法上没有 {@code @Transactional}：需要“同一事务内完成”的跨表约定由具体业务方法自标。
 *
 * @param <M> Mapper 类型
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T>
        extends com.baomidou.mybatisplus.spring.service.impl.ServiceImpl<M, T> implements BaseService<T> {

    /** {@inheritDoc}（本类能直接拿到类型正确的 baseMapper） */
    @Override
    public boolean removeByIdWithFill(T entity) {
        if (entity == null) {
            return false;
        }
        // 0 行 = id 不存在或已软删，都不算错误
        return getBaseMapper().deleteByIdWithFill(entity) > 0;
    }
}
