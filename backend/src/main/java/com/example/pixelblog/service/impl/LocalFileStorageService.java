package com.example.pixelblog.service.impl;

import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.config.AppProperties;
import com.example.pixelblog.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 本地磁盘文件存储实现
 * <ul>
 *   <li>校验：非空、≤ 5MB、扩展名白名单（png/jpg/jpeg/webp/gif）、内容可解码为图片</li>
 *   <li>重命名：UUID + 原扩展名（不信任原始文件名，防路径穿越）</li>
 *   <li>目录：{app.upload.dir}/yyyy/MM/</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    /** 单文件大小上限：5MB（与 spring.servlet.multipart.max-file-size 保持一致） */
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");

    /** 按扩展名推导 MIME（不信任客户端 Content-Type） */
    private static final Map<String, String> EXTENSION_MIME = Map.of(
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "webp", "image/webp",
            "gif", "image/gif");

    private static final DateTimeFormatter DIR_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");
    private static final String INVALID_IMAGE_MESSAGE = "文件内容不是有效的图片";
    private static final String UNSUPPORTED_TYPE_MESSAGE = "仅支持 png / jpg / jpeg / webp / gif 图片";

    private final AppProperties appProperties;

    @Override
    public StoredFile store(final MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择要上传的文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ResultCode.PAYLOAD_TOO_LARGE);
        }
        final String extension = resolveExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, UNSUPPORTED_TYPE_MESSAGE);
        }
        validateImageContent(file, extension);

        final String subDir = LocalDate.now().format(DIR_FORMATTER);
        final String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        final Path baseDir = Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
        final Path target = baseDir.resolve(subDir).resolve(storedName).normalize();
        // 双保险：目标路径必须位于上传根目录内
        if (!target.startsWith(baseDir)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的文件路径");
        }
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            log.error("保存上传文件失败: {}", target, e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "文件保存失败");
        }

        final String urlPrefix = StringUtils.trimTrailingCharacter(appProperties.getUpload().getUrlPrefix(), '/');
        final String url = urlPrefix + "/" + subDir + "/" + storedName;
        return new StoredFile(storedName, url, EXTENSION_MIME.get(extension));
    }

    @Override
    public void delete(final String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        final String urlPrefix = StringUtils.trimTrailingCharacter(appProperties.getUpload().getUrlPrefix(), '/');
        if (!url.startsWith(urlPrefix + "/")) {
            // 仅删除上传目录内的文件，外链 URL 等直接忽略
            return;
        }
        final String relative = url.substring(urlPrefix.length() + 1);
        final Path baseDir = Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
        final Path target = baseDir.resolve(relative).normalize();
        // 防路径穿越：目标必须位于上传根目录内且不是根目录本身
        if (!target.startsWith(baseDir) || target.equals(baseDir)) {
            log.warn("拒绝删除上传目录之外的文件: {}", url);
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.error("删除上传文件失败: {}", target, e);
        }
    }

    private String resolveExtension(final String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        final int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            return null;
        }
        return originalFilename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 图片内容校验：jpg/png/gif 用 ImageIO 解码验证；webp 校验 RIFF/WEBP 魔数（JDK 不支持 webp 解码）
     */
    private void validateImageContent(final MultipartFile file, final String extension) {
        try {
            if ("webp".equals(extension)) {
                if (!isWebp(file.getBytes())) {
                    throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, INVALID_IMAGE_MESSAGE);
                }
                return;
            }
            try (InputStream in = file.getInputStream()) {
                if (ImageIO.read(in) == null) {
                    throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, INVALID_IMAGE_MESSAGE);
                }
            }
        } catch (IOException e) {
            throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, INVALID_IMAGE_MESSAGE);
        }
    }

    private boolean isWebp(final byte[] bytes) {
        return bytes.length >= 12
                && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
    }
}
