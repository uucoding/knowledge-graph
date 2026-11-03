package com.uka.knowledge.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.uka.knowledge.entity.BaseEntity;
import com.uka.knowledge.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 审计列与软删列的自动填充。
 * <p>
 * 库内不放任何触发器/函数，派生值必须由应用在<b>同一笔写入</b>里算好，
 * 所以 {@code create_by/create_time/update_by/update_time} 和软删初值全部在这里落地。
 * </p>
 * <p>
 * 只有标了 {@code @TableField(fill = ...)} 的字段会被填充，即 {@link BaseEntity} 的那几个；
 * 业务代码不要手工 setUpdateTime/setUpdateBy——手工传值会让“最后一次修改”失去可信度。
 * </p>
 * <p>
 * 用 {@code strictInsertFill}/{@code strictUpdateFill} 而不是 {@code setFieldValByName}：
 * strict 版本只在“该字段声明了对应 fill 策略且当前值为 null”时写入，
 * 于是①不会覆盖调用方显式赋的值，②不会误伤同名的别的字段。
 * </p>
 *
 * @author uka
 * @version 1.0
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 新增时填充：创建人/创建时间/更新人/更新时间/未删除。
     * <p>
     * {@code updateBy/updateTime} 在插入时也填一遍（{@code FieldFill.INSERT_UPDATE}），
     * 语义是“最后操作人 = 第一个人”，这样列表按更新时间排序时新建行不会落在 NULL 上。
     * </p>
     *
     * @param metaObject 待写入实体
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        // 时区前提：LocalDateTime.now() 取的是 JVM 默认时区的墙上时钟。
        // 库侧 DEFAULT now() 走的是会话时区（application.yml 的 hikari.connection-init-sql 钉成 Asia/Shanghai）。
        // 两者不一致时，同一行里 create_time（DB 默认值）与 update_time（这里写的）会差整时区——
        // pom.xml 的 jvmArguments 与 surefire 的 argLine 就是为这件事存在的，java -jar / IDEA 运行配置不继承它们。
        Long operator = SecurityUtils.getUserId();
        this.strictInsertFill(metaObject, "createBy", Long.class, operator)
                .strictInsertFill(metaObject, "createTime", LocalDateTime.class, now)
                .strictInsertFill(metaObject, "updateBy", Long.class, operator)
                .strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        // 软删初值。is_deleted 是 PG BOOLEAN，Boolean.FALSE 经 JDBC 直接写 boolean 列，
        // 参数类型对得上；这也是当初把列从 SMALLINT 改成 BOOLEAN 的动因之一。
        // 不覆盖调用方显式传入的值：若有人 insert 时就标了 deleted=true（例如带墓碑的数据回灌），尊重其意图。
        this.strictInsertFill(metaObject, "deleted", Boolean.class, Boolean.FALSE);
    }

    /**
     * 修改时填充：更新人/更新时间。
     * <p>
     * 逻辑删除同样走这里——前提是调用 {@code removeByIdWithFill(entity)}（由
     * {@code KgSqlInjector} 注入的 {@code deleteByIdWithFill} 语句）。
     * MyBatis-Plus 默认的 {@code removeById(id)} 只有一条 {@code UPDATE ... SET is_deleted = true}，
     * 参数里只有主键、没有实体，因此不会触发本方法，
     * 于是 {@code update_by} 停留在删除前的值，与 schema 里“删除动作也会改写最后操作人”的约定不符。
     * </p>
     *
     * @param metaObject 待更新实体
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateBy", Long.class, SecurityUtils.getUserId())
                .strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
