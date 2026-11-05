package com.uka.knowledge.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.uka.knowledge.entity.BaseEntity;
import com.uka.knowledge.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 审计列与软删列的自动填充：库内不放触发器/函数，派生值由应用在写入时算好。
 * 填的是 {@link BaseEntity} 上标了 {@code @TableField(fill = ...)} 的字段；
 * 用 {@code strictInsertFill}/{@code strictUpdateFill}，只在字段声明了对应 fill 策略且当前值为 null 时写入，
 * 因此不覆盖调用方显式赋的值。
 *
 * @author uka
 * @version 1.0
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 新增时填充 createBy/createTime/updateBy/updateTime 与 deleted=false。
     * {@code updateBy/updateTime} 是 {@code FieldFill.INSERT_UPDATE}，插入时也填。
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        // 这里取 JVM 默认时区的墙上时钟；列的 DEFAULT now() 取会话时区（hikari.connection-init-sql 钉成 Asia/Shanghai）。
        // 两者必须一致，pom.xml 的 jvmArguments 与 surefire 的 argLine 负责 JVM 侧，java -jar 与 IDEA 运行配置不继承它们。
        Long operator = SecurityUtils.getUserId();
        this.strictInsertFill(metaObject, "createBy", Long.class, operator)
                .strictInsertFill(metaObject, "createTime", LocalDateTime.class, now)
                .strictInsertFill(metaObject, "updateBy", Long.class, operator)
                .strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        // is_deleted 是 PG BOOLEAN；调用方 insert 时显式传值则不覆盖
        this.strictInsertFill(metaObject, "deleted", Boolean.class, Boolean.FALSE);
    }

    /**
     * 修改时填充 updateBy/updateTime。
     * 逻辑删除要走 {@code removeByIdWithFill(entity)}（{@code deleteByIdWithFill} 语句）才会进这里；
     * 默认的 {@code removeById(id)} 参数里没有实体，不触发填充。
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateBy", Long.class, SecurityUtils.getUserId())
                .strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
