package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.entity.Setting;

import java.util.Map;

/**
 * 站点设置服务
 */
public interface SettingService extends IService<Setting> {

    /**
     * 读取全部白名单设置（key -> value；未存储的键返回空串）
     */
    Map<String, String> getSettings();

    /**
     * 批量更新设置（仅白名单键；未知键抛 40000；只更新传入的键）
     */
    void updateSettings(Map<String, String> values);
}
