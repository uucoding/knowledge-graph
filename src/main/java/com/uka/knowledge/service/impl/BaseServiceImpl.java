package com.uka.knowledge.service.impl;

import com.uka.knowledge.mapper.BaseMapper;
import com.uka.knowledge.service.BaseService;

/**
 * 本项目 Service 实现的统一基类。
 * <p>
 * 父类 {@code com.baomidou.mybatisplus.spring.service.impl.ServiceImpl} 的泛型约束是
 * MyBatis-Plus 自己的 {@code core.mapper.BaseMapper}；我们把它约束成
 * {@code com.uka.knowledge.mapper.BaseMapper}（后者继承前者），于是既能用父类的全部实现，
 * 又能直接拿到 {@code deleteByIdWithFill}，不必在子服务里向下转型。
 * </p>
 * <p>
 * 抽象类，不标 {@code @Service}：真正的 bean 是各表的 {@code XxxServiceImpl}。
 * 基类上标了会让 Spring 把它当候选 bean，注入 {@code XxxService} 时反而增加歧义。
 * </p>
 * <p>
 * 继承而来、<b>不要重复实现</b>的方法：{@code save}/{@code saveBatch}/{@code saveOrUpdate}/
 * {@code updateById}/{@code updateBatchById}/{@code removeById}/{@code removeByIds}/
 * {@code getById}/{@code list}/{@code page}/{@code count}/{@code exists} 以及
 * {@code lambdaQuery()}/{@code lambdaUpdate()} 链式入口。
 * </p>
 * <p>
 * 事务边界提醒：ServiceImpl 的写方法<b>没有</b> {@code @Transactional}。
 * 本库多处约定“同一事务内完成”（版本切换与旧分块清理、插消息与 {@code message_count +1}、
 * 会话软删与消息级联），这些必须由业务方法自己标 {@code @Transactional}，
 * 写在基类上只会让单表 CRUD 白白进事务。
 * </p>
 *
 * @param <M> Mapper 类型
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T>
        extends com.baomidou.mybatisplus.spring.service.impl.ServiceImpl<M, T> implements BaseService<T> {

    /**
     * {@inheritDoc}
     * <p>
     * 实现放在这里而不是 {@code BaseService} 的 default 方法里，因为只有本类这一侧
     * 能从 {@code CrudRepository} 拿到类型正确的 baseMapper；接口 default 方法要拿它就得先强转。
     * </p>
     */
    @Override
    public boolean removeByIdWithFill(T entity) {
        if (entity == null) {
            return false;
        }
        // 0 行有两种情况：id 不存在，或这行早就是 is_deleted = true。
        // 两者都不算错误（软删幂等），所以返回 false 让调用方自己决定要不要提示，不抛异常。
        return getBaseMapper().deleteByIdWithFill(entity) > 0;
    }
}
