package com.example.pixelblog.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充：createdAt / updatedAt
 * <p>实体字段需标注 @TableField(fill = FieldFill.INSERT) 或 FieldFill.INSERT_UPDATE</p>
 */
@Component
public class MybatisMetaObjectHandler implements MetaObjectHandler {

    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_UPDATED_AT = "updatedAt";

    @Override
    public void insertFill(final MetaObject metaObject) {
        final LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, FIELD_CREATED_AT, LocalDateTime.class, now);
        this.strictInsertFill(metaObject, FIELD_UPDATED_AT, LocalDateTime.class, now);
    }

    @Override
    public void updateFill(final MetaObject metaObject) {
        this.strictUpdateFill(metaObject, FIELD_UPDATED_AT, LocalDateTime.class, LocalDateTime.now());
    }
}
