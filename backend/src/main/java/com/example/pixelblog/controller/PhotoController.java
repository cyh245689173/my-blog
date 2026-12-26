package com.example.pixelblog.controller;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.response.PhotoVO;
import com.example.pixelblog.service.PhotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 照片墙公开接口
 */
@Tag(name = "照片墙")
@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    @Operation(summary = "照片列表（按排序值升序、拍摄日期倒序）")
    @GetMapping
    public RestResult<List<PhotoVO>> list() {
        return RestResult.success(photoService.listPhotos());
    }
}
