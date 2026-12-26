package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 后台站点设置（仅 ADMIN）
 */
@Tag(name = "后台-站点设置")
@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSettingController {

    private final SettingService settingService;

    @Operation(summary = "读取全部设置（白名单 7 个键）")
    @GetMapping
    public RestResult<Map<String, String>> get() {
        return RestResult.success(settingService.getSettings());
    }

    @Operation(summary = "批量更新设置（仅更新传入的键；未知键返回 40000）")
    @PutMapping
    public RestResult<Map<String, String>> update(@RequestBody final Map<String, String> values) {
        settingService.updateSettings(values);
        return RestResult.success(settingService.getSettings());
    }
}
