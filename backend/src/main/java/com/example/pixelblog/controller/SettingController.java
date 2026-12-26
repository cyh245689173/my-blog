package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 站点设置公开接口
 */
@Tag(name = "站点设置")
@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingController {

    private final SettingService settingService;

    @Operation(summary = "公开站点设置（白名单 7 个键）")
    @GetMapping
    public RestResult<Map<String, String>> get() {
        return RestResult.success(settingService.getSettings());
    }
}
