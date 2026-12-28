package com.example.pixelblog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.pixelblog.common.constant.SettingKeys;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.entity.Setting;
import com.example.pixelblog.mapper.SettingMapper;
import com.example.pixelblog.service.SettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 站点设置服务实现
 */
@Service
public class SettingServiceImpl extends ServiceImpl<SettingMapper, Setting> implements SettingService {

    /** 各设置项最大长度 */
    private static final Map<String, Integer> MAX_LENGTHS = Map.ofEntries(
            Map.entry(SettingKeys.SITE_NAME, 100),
            Map.entry(SettingKeys.SITE_SUBTITLE, 200),
            Map.entry(SettingKeys.SITE_URL, 300),
            Map.entry(SettingKeys.BACKGROUND_IMAGE, 500),
            Map.entry(SettingKeys.LOGIN_BACKGROUND, 500),
            Map.entry(SettingKeys.ADMIN_BACKGROUND, 500),
            Map.entry(SettingKeys.ADMIN_BACKGROUND_OPACITY, 10),
            Map.entry(SettingKeys.SITE_BACKGROUND, 500),
            Map.entry(SettingKeys.SITE_BACKGROUND_OPACITY, 10),
            Map.entry(SettingKeys.DEFAULT_ARTICLE_COVER, 500),
            Map.entry(SettingKeys.AVATAR, 500),
            Map.entry(SettingKeys.SITE_DESCRIPTION, 300),
            Map.entry(SettingKeys.SITE_KEYWORDS, 300),
            Map.entry(SettingKeys.ICP, 100),
            Map.entry(SettingKeys.FOOTER_TEXT, 300),
            Map.entry(SettingKeys.ABOUT_MD, 50000));

    @Override
    public Map<String, String> getSettings() {
        final List<Setting> rows = list();
        final Map<String, String> stored = rows.stream()
                .filter(setting -> SettingKeys.isAllowed(setting.getSettingKey()))
                .collect(Collectors.toMap(
                        Setting::getSettingKey,
                        setting -> setting.getSettingValue() == null ? "" : setting.getSettingValue()));
        final Map<String, String> result = new LinkedHashMap<>();
        for (final String key : SettingKeys.ALL_KEYS) {
            result.put(key, stored.getOrDefault(key, ""));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSettings(final Map<String, String> values) {
        if (values == null || values.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "设置内容不能为空");
        }
        // 先整体校验：未知键 / 超长值一律拒绝，避免部分写入
        for (final Map.Entry<String, String> entry : values.entrySet()) {
            final String key = entry.getKey();
            if (!SettingKeys.isAllowed(key)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "不支持的设置项: " + key);
            }
            final String value = entry.getValue() == null ? "" : entry.getValue();
            final Integer maxLength = MAX_LENGTHS.get(key);
            if (maxLength != null && value.length() > maxLength) {
                throw new BusinessException(ResultCode.BAD_REQUEST, key + " 长度不能超过 " + maxLength);
            }
        }

        final LocalDateTime now = LocalDateTime.now();
        for (final Map.Entry<String, String> entry : values.entrySet()) {
            final Setting setting = new Setting();
            setting.setSettingKey(entry.getKey());
            setting.setSettingValue(entry.getValue() == null ? "" : entry.getValue());
            setting.setUpdatedAt(now);
            // description 不赋值（null 字段不参与 UPDATE），保留种子数据中的说明
            if (getById(entry.getKey()) != null) {
                updateById(setting);
            } else {
                save(setting);
            }
        }
    }
}
