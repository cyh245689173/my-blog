package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.PhotoSaveRequest;
import com.example.pixelblog.dto.response.PhotoVO;
import com.example.pixelblog.service.PhotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台照片管理（仅 ADMIN）
 */
@Tag(name = "后台-照片")
@RestController
@RequestMapping("/api/admin/photos")
@RequiredArgsConstructor
public class AdminPhotoController {

    private final PhotoService photoService;

    @Operation(summary = "照片列表（全部）")
    @GetMapping
    public RestResult<List<PhotoVO>> list() {
        return RestResult.success(photoService.listPhotos());
    }

    @Operation(summary = "新增照片")
    @PostMapping
    public RestResult<PhotoVO> create(@Valid @RequestBody final PhotoSaveRequest request) {
        return RestResult.success(photoService.createPhoto(request));
    }

    @Operation(summary = "更新照片")
    @PutMapping("/{id}")
    public RestResult<PhotoVO> update(@PathVariable final Long id,
                                      @Valid @RequestBody final PhotoSaveRequest request) {
        return RestResult.success(photoService.updatePhoto(id, request));
    }

    @Operation(summary = "删除照片")
    @DeleteMapping("/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        photoService.deletePhoto(id);
        return RestResult.success();
    }
}
