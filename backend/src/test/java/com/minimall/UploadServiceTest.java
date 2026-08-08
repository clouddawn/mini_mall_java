package com.minimall;

import com.minimall.common.BizException;
import com.minimall.service.UploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UploadServiceTest {

    @TempDir
    Path tempDir;

    private UploadService uploadService;

    @BeforeEach
    void setUp() {
        uploadService = new UploadService(tempDir.toString());
    }

    @Test
    void 合法图片保存成功并返回uploads路径() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "商品图.JPG", "image/jpeg", new byte[]{1, 2, 3});
        String url = uploadService.save(file);

        assertThat(url).startsWith("/uploads/").endsWith(".jpg");
        String filename = url.substring("/uploads/".length());
        assertThat(Files.exists(tempDir.resolve(filename))).isTrue();
        assertThat(Files.size(tempDir.resolve(filename))).isEqualTo(3);
    }

    @Test
    void 非白名单扩展名被拒绝() {
        for (String name : new String[]{"a.svg", "a.html", "a.txt", "a.exe", "noext"}) {
            MockMultipartFile file = new MockMultipartFile("file", name, "application/octet-stream", new byte[]{1});
            assertThatThrownBy(() -> uploadService.save(file))
                    .isInstanceOf(BizException.class)
                    .hasMessageContaining("仅支持");
        }
    }

    @Test
    void 空文件被拒绝() {
        MockMultipartFile file = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[0]);
        assertThatThrownBy(() -> uploadService.save(file))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("请选择");
    }

    @Test
    void 超过5MB被拒绝() {
        byte[] bytes = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "a.jpg", "image/jpeg", bytes);
        assertThatThrownBy(() -> uploadService.save(file))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("5MB");
    }

    @Test
    void 路径穿越文件名不会影响落盘位置() {
        MockMultipartFile file = new MockMultipartFile("file", "../../evil.png", "image/png", new byte[]{1});
        String url = uploadService.save(file);
        String filename = url.substring("/uploads/".length());
        assertThat(filename).doesNotContain("/").doesNotContain("\\");
        assertThat(Files.exists(tempDir.resolve(filename))).isTrue();
    }
}
