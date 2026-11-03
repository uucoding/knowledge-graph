package com.uka.knowledge.mapper;

/**
 * 本项目 Mapper 的统一父接口。
 * <p>
 * <b>为什么要在 MyBatis-Plus 的 {@code BaseMapper} 之外再套一层</b>：
 * 16 个 Mapper 将来一定会需要“所有表都要”的能力（统一批量写入口、统一软删语义、
 * 统一带审计的删除），那些只能加在这里。没有这一层时，每个表各写一份的做法会在 16 处重复，
 * 而且改不动。现在它只有一个方法，是刻意的克制：单表 CRUD 一律用继承来的，不要在这里重新声明。
 * </p>
 * <p>
 * 继承 MyBatis-Plus 的同名接口必须写<b>全限定名</b>（{@code com.baomidou.mybatisplus.core.mapper.BaseMapper}）：
 * 本接口自己的简单名也是 BaseMapper，写成 {@code extends BaseMapper<T>} 是在引用自己，编译不过。
 * </p>
 * <p>
 * 继承而来、<b>不要在子接口或 Service 里重复声明</b>的能力（3.5.17 实测签名）：
 * {@code insert}/{@code insert(Collection)}/{@code deleteById}/{@code deleteByIds}/{@code delete(Wrapper)}/
 * {@code updateById}/{@code update}/{@code selectById}/{@code selectByIds}/{@code selectList}/
 * {@code selectPage}/{@code selectCount}/{@code exists}/{@code selectMaps} 等。
 * </p>
 *
 * @param <T> 实体类型
 * @author uka
 * @version 1.0
 */
public interface BaseMapper<T> extends com.baomidou.mybatisplus.core.mapper.BaseMapper<T> {

    /**
     * 逻辑删除并触发审计填充（{@code update_by}/{@code update_time}）。
     * <p>
     * 由 {@code config.KgSqlInjector} 注入的 {@code deleteByIdWithFill} 语句实现，
     * 是本接口<b>唯一</b>新增的方法。它与继承来的 {@code deleteById} 的区别：
     * <ul>
     *   <li>{@code deleteById(id)}：只传主键，生成的 SQL 是
     *       {@code UPDATE ... SET is_deleted = true WHERE id = ? AND is_deleted = false}，
     *       没有实体对象，因此 {@code MyMetaObjectHandler#updateFill} 不会被调用；</li>
     *   <li>本方法：传<b>实体</b>，删除的同时把 {@code update_by}/{@code update_time} 填进去，
     *       兑现 schema 里“删除动作也会改写最后操作人”的约定。</li>
     * </ul>
     * </p>
     * <p>
     * 参数<b>不加</b> {@code @Param}（与 MyBatis-Plus 自己的 {@code deleteById(T)} 同一写法，
     * 实测该方法的参数上没有注解）：注入的 SQL 里 SET 段用的是裸属性名
     * （{@code update_by=#{updateBy}}、{@code update_time=#{updateTime}}），WHERE 段用 {@code #{id}}，
     * 这些都按“参数对象就是实体、靠属性反射解析”来生成。一旦加上 {@code @Param("et")}
     * 参数就变成了只有 {@code et}/{@code param1} 两个键的 Map，实测会抛
     * {@code BindingException: Parameter 'updateBy' not found}。
     * </p>
     * <p>
     * 传进来的实体<b>建议只填 id</b>：填充策略（strict）只对当前为 null 的字段生效，
     * 若把刚从库里读出的整行传进来，它的 {@code updateTime} 非 null，
     * 于是被原样写回，审计上就看不出“是什么时候删的”。
     * </p>
     *
     * @param entity 待删除的实体，至少要有 id；返回 0 表示 id 不存在或已是已删状态
     * @return 受影响行数
     */
    int deleteByIdWithFill(T entity);
}
