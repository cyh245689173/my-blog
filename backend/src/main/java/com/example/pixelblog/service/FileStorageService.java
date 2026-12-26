package com.example.pixelblog.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储抽象：当前为本地磁盘实现（LocalFileStorageService），后续可替换为 MinIO 等实现
 */
public interface FileStorageService {

    /**
     * 校验并存储文件
     *
     * @param file 上传的文件
     * @return 存储结果（存储文件名、可访问 URL、MIME 类型）
     */
    StoredFile store(MultipartFile file);

    /**
     * 删除已存储的文件（按访问 URL 定位；不存在 / 非本存储 URL 时静默忽略）
     */
    void delete(String url);

    /**
     * 存储结果
     *
     * @param fileName 存储文件名（服务端重命名后的名称）
     * @param url      可访问的相对 URL（如 /uploads/2026/12/xxx.png）
     * @param mimeType 服务端推导的 MIME 类型
     */
    record StoredFile(String fileName, String url, String mimeType) {
    }
}
