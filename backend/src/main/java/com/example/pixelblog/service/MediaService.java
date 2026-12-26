package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.dto.request.PageQueryDTO;
import com.example.pixelblog.dto.response.MediaVO;
import com.example.pixelblog.dto.response.UploadVO;
import com.example.pixelblog.entity.Media;
import org.springframework.web.multipart.MultipartFile;

/**
 * 媒体文件服务
 */
public interface MediaService extends IService<Media> {

    /**
     * 上传图片：存储文件并记录 media 表
     */
    UploadVO upload(MultipartFile file);

    /**
     * 已上传文件分页列表（按上传时间倒序）
     */
    PageResult<MediaVO> pageMedia(PageQueryDTO query);

    /**
     * 删除媒体文件：同时删除磁盘文件与 media 记录
     */
    void deleteMedia(Long id);
}
