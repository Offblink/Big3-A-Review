package com.chaperMybatisPlus.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 *
 * 配合 @TableField(fill = FieldFill.INSERT / FieldFill.INSERT_UPDATE) 注解使用
 * 在执行 INSERT 或 UPDATE 时，自动给指定字段赋值
 *
 * 常见用途：
 *   · createTime / updateTime —— 审计字段自动维护
 *   · createBy / updateBy    —— 自动记录操作人
 *   · tenantId               —— 多租户场景自动注入租户编号
 *
 * 注意：需要在 MybatisPlusConfig 中注册，或在 Spring 容器中自动扫描
 */
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();

        /**
         * strictInsertFill —— 严格填充
         *   只有当字段为 null 时才填充（不会覆盖手动设置的值）
         *
         * setFieldValByName —— 强制填充
         *   不管字段是否已有值，都会覆盖
         *
         * 推荐用 strictInsertFill，更安全
         */
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        /**
         * INSERT_UPDATE 类型的字段，在 UPDATE 时也会走这里
         */
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}