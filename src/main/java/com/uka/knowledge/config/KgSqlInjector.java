package com.uka.knowledge.config;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.LogicDeleteByIdWithFill;
import org.apache.ibatis.session.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 在 MyBatis-Plus 默认方法集之上追加逻辑删除语句 {@code deleteByIdWithFill}（3.5.17 的语句 id），
 * 它带实体参数，因此会触发 {@code MyMetaObjectHandler#updateFill} 改写 {@code update_by/update_time}；
 * 默认的 {@code deleteById} 只带主键，不触发填充。与 {@code deleteById} 不同 id，属于纯追加。
 * <p>
 * 调用方要用 {@code BaseService#removeByIdWithFill(entity)} 才有填充效果，{@code removeById(id)} 只置软删标志。
 * 只在 {@code tableInfo.isWithLogicDelete()} 时追加：没有 {@code @TableLogic} 的实体生成不了这条语句。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
public class KgSqlInjector extends DefaultSqlInjector {

    /** 返回要注入的方法列表：默认集合 + {@code deleteByIdWithFill}。 */
    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        List<AbstractMethod> methodList = new ArrayList<>(super.getMethodList(configuration, mapperClass, tableInfo));
        if (tableInfo.isWithLogicDelete()) {
            methodList.add(new LogicDeleteByIdWithFill());
        }
        return methodList;
    }
}
