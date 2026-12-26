package com.example.pixelblog.service;

import com.example.pixelblog.common.exception.BusinessException;
import com.example.pixelblog.common.result.ResultCode;
import com.example.pixelblog.config.AppProperties;
import com.example.pixelblog.service.impl.LocalFileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalFileStorageServiceTest {

    @TempDir
    Path tempDir;

    private LocalFileStorageService storageService;

    @BeforeEach
    void setUp() {
        final AppProperties properties = new AppProperties();
        properties.getUpload().setDir(tempDir.toString());
        properties.getUpload().setUrlPrefix("/uploads");
        storageService = new LocalFileStorageService(properties);
    }

    @Test
    void store_whenValidPng_shouldSaveWithUuidNameAndReturnUrl() throws Exception {
        final MockMultipartFile file = new MockMultipartFile("file", "photo.PNG", "image/png", pngBytes());

        final FileStorageService.StoredFile stored = storageService.store(file);

        assertThat(stored.fileName()).matches("[0-9a-f]{32}\\.png");
        assertThat(stored.mimeType()).isEqualTo("image/png");
        final String expectedPrefix =
                "/uploads/" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM")) + "/";
        assertThat(stored.url()).startsWith(expectedPrefix).endsWith(stored.fileName());
        final Path savedFile = tempDir.resolve(stored.url().substring("/uploads/".length()));
        assertThat(Files.exists(savedFile)).isTrue();
        assertThat(Files.size(savedFile)).isGreaterThan(0);
    }

    @Test
    void store_whenExeExtension_shouldThrowUnsupportedMediaType() {
        final MockMultipartFile file = new MockMultipartFile("file", "evil.exe", "application/octet-stream",
                "MZ-binary".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.UNSUPPORTED_MEDIA_TYPE.getCode()));
    }

    @Test
    void store_whenHtmlExtension_shouldThrowUnsupportedMediaType() {
        final MockMultipartFile file = new MockMultipartFile("file", "x.html", "text/html",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.UNSUPPORTED_MEDIA_TYPE.getCode()));
    }

    @Test
    void store_whenJspExtension_shouldThrowUnsupportedMediaType() {
        final MockMultipartFile file = new MockMultipartFile("file", "shell.jsp", "text/plain",
                "x".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.UNSUPPORTED_MEDIA_TYPE.getCode()));
    }

    @Test
    void store_whenExtensionMissing_shouldThrowUnsupportedMediaType() throws Exception {
        final MockMultipartFile file = new MockMultipartFile("file", "noext", "image/png", pngBytes());

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.UNSUPPORTED_MEDIA_TYPE.getCode()));
    }

    @Test
    void store_whenPngExtensionButTextContent_shouldThrowUnsupportedMediaType() {
        final MockMultipartFile file = new MockMultipartFile("file", "fake.png", "image/png",
                "not an image".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.UNSUPPORTED_MEDIA_TYPE.getCode()));
    }

    @Test
    void store_whenFileTooLarge_shouldThrowPayloadTooLarge() {
        final byte[] huge = new byte[5 * 1024 * 1024 + 1];
        final MockMultipartFile file = new MockMultipartFile("file", "big.png", "image/png", huge);

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(ResultCode.PAYLOAD_TOO_LARGE.getCode());
                    assertThat(e.getCode()).isEqualTo(41300);
                });
    }

    @Test
    void store_whenEmptyFile_shouldThrowBadRequest() {
        final MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> storageService.store(file))
                .isInstanceOfSatisfying(BusinessException.class, e ->
                        assertThat(e.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode()));
    }

    @Test
    void store_whenValidWebpMagic_shouldSave() {
        final byte[] webp = new byte[16];
        webp[0] = 'R';
        webp[1] = 'I';
        webp[2] = 'F';
        webp[3] = 'F';
        webp[8] = 'W';
        webp[9] = 'E';
        webp[10] = 'B';
        webp[11] = 'P';
        final MockMultipartFile file = new MockMultipartFile("file", "pic.webp", "image/webp", webp);

        final FileStorageService.StoredFile stored = storageService.store(file);

        assertThat(stored.fileName()).endsWith(".webp");
        assertThat(stored.mimeType()).isEqualTo("image/webp");
    }

    @Test
    void store_whenOriginalNameHasTraversal_shouldIgnoreOriginalName() throws Exception {
        final MockMultipartFile file = new MockMultipartFile("file", "../../evil.png", "image/png", pngBytes());

        final FileStorageService.StoredFile stored = storageService.store(file);

        assertThat(stored.url()).doesNotContain("..");
        final Path savedFile = tempDir.resolve(stored.url().substring("/uploads/".length())).normalize();
        assertThat(savedFile.startsWith(tempDir)).isTrue();
        assertThat(Files.exists(savedFile)).isTrue();
    }

    @Test
    void delete_whenStoredFileExists_shouldRemoveFile() throws Exception {
        final MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", pngBytes());
        final FileStorageService.StoredFile stored = storageService.store(file);
        final Path savedFile = tempDir.resolve(stored.url().substring("/uploads/".length()));
        assertThat(Files.exists(savedFile)).isTrue();

        storageService.delete(stored.url());

        assertThat(Files.exists(savedFile)).isFalse();
    }

    @Test
    void delete_whenUrlTraversesOutsideUploadDir_shouldNotDeleteOutsideFile() throws Exception {
        final Path outside = tempDir.getParent().resolve("outside-" + System.nanoTime() + ".txt");
        Files.writeString(outside, "keep");
        try {
            storageService.delete("/uploads/../" + outside.getFileName());

            assertThat(Files.exists(outside)).isTrue();
        } finally {
            Files.deleteIfExists(outside);
        }
    }

    @Test
    void delete_whenExternalOrBlankUrl_shouldIgnoreSilently() {
        storageService.delete("https://example.com/a.png");
        storageService.delete("");
        storageService.delete(null);
    }

    private byte[] pngBytes() throws Exception {
        final BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }
}
