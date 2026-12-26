package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.dto.request.PhotoSaveRequest;
import com.example.pixelblog.dto.response.PhotoVO;
import com.example.pixelblog.entity.Photo;

import java.util.List;

/**
 * 照片墙服务
 */
public interface PhotoService extends IService<Photo> {

    /**
     * 全部照片（sort 升序，其次拍摄日期倒序、id 倒序）
     */
    List<PhotoVO> listPhotos();

    PhotoVO createPhoto(PhotoSaveRequest request);

    PhotoVO updatePhoto(Long id, PhotoSaveRequest request);

    void deletePhoto(Long id);
}
