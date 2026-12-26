package com.example.pixelblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站点设置实体（键值表，对应 settings）
 * <p>setting_key 白名单见 SettingKeys</p>
 */
@Data
@TableName("settings")
public class Setting {

    /** 设置键（白名单 camelCase） */
    @TableId(value = "setting_key", type = IdType.INPUT)
    private String settingKey;

    /** 设置值 */
    private String settingValue;

    /** 说明（由种子数据维护，更新时不覆盖） */
    private String description;

    private LocalDateTime updatedAt;
}
