package com.example.pixelblog.service;

import com.example.pixelblog.common.constant.SettingKeys;
import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.entity.Setting;
import com.example.pixelblog.mapper.SettingMapper;
import com.example.pixelblog.service.impl.SettingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettingServiceTest {

    @Mock
    private SettingMapper settingMapper;

    private SettingServiceImpl settingService;

    @BeforeEach
    void setUp() {
        settingService = new SettingServiceImpl();
        ReflectionTestUtils.setField(settingService, "baseMapper", settingMapper);
    }

    @Test
    void getSettings_shouldReturnWhitelistKeysInOrderAndIgnoreUnknown() {
        when(settingMapper.selectList(any())).thenReturn(List.of(
                row(SettingKeys.SITE_NAME, "我的博客"),
                row("hackKey", "evil")));

        final Map<String, String> result = settingService.getSettings();

        assertThat(result.keySet()).containsExactlyElementsOf(SettingKeys.ALL_KEYS);
        assertThat(result.get(SettingKeys.SITE_NAME)).isEqualTo("我的博客");
        assertThat(result.get(SettingKeys.ICP)).isEmpty();
        assertThat(result).doesNotContainKey("hackKey");
    }

    @Test
    void updateSettings_whenUnknownKey_shouldThrowBadRequest() {
        assertThatThrownBy(() -> settingService.updateSettings(Map.of("hackKey", "1")))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
                    assertThat(e.getMessage()).contains("hackKey");
                });
        verify(settingMapper, never()).insert(any(Setting.class));
        verify(settingMapper, never()).updateById(any(Setting.class));
    }

    @Test
    void updateSettings_whenValueTooLong_shouldThrowBadRequest() {
        assertThatThrownBy(() -> settingService.updateSettings(Map.of(SettingKeys.SITE_NAME, "a".repeat(101))))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
                    assertThat(e.getMessage()).contains("siteName");
                });
    }

    @Test
    void updateSettings_whenEmpty_shouldThrowBadRequest() {
        assertThatThrownBy(() -> settingService.updateSettings(Map.of()))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode()));
    }

    @Test
    void updateSettings_whenKeyExists_shouldUpdateValue() {
        when(settingMapper.selectById(SettingKeys.SITE_NAME)).thenReturn(row(SettingKeys.SITE_NAME, "旧名"));
        when(settingMapper.updateById(any(Setting.class))).thenReturn(1);

        settingService.updateSettings(Map.of(SettingKeys.SITE_NAME, "新名"));

        final ArgumentCaptor<Setting> captor = ArgumentCaptor.forClass(Setting.class);
        verify(settingMapper).updateById(captor.capture());
        assertThat(captor.getValue().getSettingKey()).isEqualTo(SettingKeys.SITE_NAME);
        assertThat(captor.getValue().getSettingValue()).isEqualTo("新名");
        assertThat(captor.getValue().getUpdatedAt()).isNotNull();
        verify(settingMapper, never()).insert(any(Setting.class));
    }

    @Test
    void updateSettings_whenKeyMissing_shouldInsert() {
        when(settingMapper.selectById(SettingKeys.ICP)).thenReturn(null);
        when(settingMapper.insert(any(Setting.class))).thenReturn(1);

        settingService.updateSettings(Map.of(SettingKeys.ICP, "京ICP备12345678号"));

        final ArgumentCaptor<Setting> captor = ArgumentCaptor.forClass(Setting.class);
        verify(settingMapper).insert(captor.capture());
        assertThat(captor.getValue().getSettingKey()).isEqualTo(SettingKeys.ICP);
        assertThat(captor.getValue().getSettingValue()).isEqualTo("京ICP备12345678号");
        assertThat(captor.getValue().getUpdatedAt()).isNotNull();
        verify(settingMapper, never()).updateById(any(Setting.class));
    }

    @Test
    void updateSettings_whenNullValue_shouldStoreEmptyString() {
        when(settingMapper.selectById(SettingKeys.FOOTER_TEXT)).thenReturn(row(SettingKeys.FOOTER_TEXT, "旧页脚"));
        when(settingMapper.updateById(any(Setting.class))).thenReturn(1);
        final Map<String, String> values = new HashMap<>();
        values.put(SettingKeys.FOOTER_TEXT, null);

        settingService.updateSettings(values);

        final ArgumentCaptor<Setting> captor = ArgumentCaptor.forClass(Setting.class);
        verify(settingMapper).updateById(captor.capture());
        assertThat(captor.getValue().getSettingValue()).isEmpty();
    }

    private Setting row(final String key, final String value) {
        final Setting setting = new Setting();
        setting.setSettingKey(key);
        setting.setSettingValue(value);
        return setting;
    }
}
