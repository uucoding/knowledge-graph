package com.uka.knowledge.config;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.LogicDeleteByIdWithFill;
import org.apache.ibatis.session.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 在 MyBatis-Plus 默认方法集之上，追加一条“会触发审计填充的逻辑删除”语句。
 * <p>
 * 加它的唯一理由：多张表的 {@code update_by} 语义是“最后操作人”，删除动作也必须改写它。
 * 而 MP 默认的
 * {@code deleteById} 生成的 SQL 形如 {@code UPDATE ... SET is_deleted = true WHERE id = ? AND is_deleted = false}，
 * 参数里只有主键、没有实体对象，因此 {@code MyMetaObjectHandler#updateFill} 不会被调用，
 * {@code update_by/update_time} 会停在删除之前的值，约定就落空了。
 * </p>
 * <p>
 * {@link LogicDeleteByIdWithFill} 注入的语句 id 是 {@code deleteByIdWithFill}（3.5.17 反编译确认），
 * 与默认的 {@code deleteById} 不是同一个 id，所以这里是<b>纯追加</b>：
 * 既不会覆盖 {@code deleteById}，也不会出现“同名语句重复注册”的启动错误。
 * 代价是调用方必须走 {@code BaseService#removeByIdWithFill(entity)}（传实体）才能拿到填充效果，
 * 传 id 的 {@code removeById(id)} 仍然只置软删标志。
 * </p>
 * <p>
 * 只在实体确实配了逻辑删除时才追加——没有 {@code @TableLogic} 的实体上这条语句无法生成，
 * 注册阶段就会报错。本仓库所有实体都继承 {@code BaseEntity}，条件恒成立，但仍按 MP 的语义判一下。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public class KgSqlInjector extends DefaultSqlInjector {

    /**
     * @param configuration MyBatis 配置
     * @param mapperClass 正在注册的 Mapper 接口
     * @param tableInfo 该 Mapper 实体的表信息
     * @return 要注入的方法列表（默认集合 + deleteByIdWithFill）
     */
    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        // super 返回的虽然是 ArrayList，仍复制一份再改：不把可变性依赖留给上游实现细节。
        List<AbstractMethod> methodList = new ArrayList<>(super.getMethodList(configuration, mapperClass, tableInfo));
        if (tableInfo.isWithLogicDelete()) {
            methodList.add(new LogicDeleteByIdWithFill());
        }
        return methodList;
    }
}
