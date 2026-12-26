package com.example.pixelblog.controller.admin;

import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.common.result.RestResult;
import com.example.pixelblog.dto.request.PageQueryDTO;
import com.example.pixelblog.dto.response.MediaVO;
import com.example.pixelblog.dto.response.UploadVO;
import com.example.pixelblog.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 后台媒体上传（仅 ADMIN）
 */
@Tag(name = "后台-媒体")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminMediaController {

    private final MediaService mediaService;

    @Operation(summary = "上传图片（png / jpg / jpeg / webp / gif，≤ 5MB；超限 41300，非法类型 41500）")
    @PostMapping("/upload")
    public RestResult<UploadVO> upload(@RequestParam("file") final MultipartFile file) {
        return RestResult.success(mediaService.upload(file));
    }

    @Operation(summary = "已上传图片列表（分页，按上传时间倒序）")
    @GetMapping("/media")
    public RestResult<PageResult<MediaVO>> list(@Valid final PageQueryDTO query) {
        return RestResult.success(mediaService.pageMedia(query));
    }

    @Operation(summary = "删除媒体文件（同时删除磁盘文件）")
    @DeleteMapping("/media/{id}")
    public RestResult<Void> delete(@PathVariable final Long id) {
        mediaService.deleteMedia(id);
        return RestResult.success();
    }
}
