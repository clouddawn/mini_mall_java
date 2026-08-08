package com.minimall;

import com.minimall.common.BizException;
import com.minimall.service.UploadService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UploadServiceTest {

    private MinioClient minioClient;
    private UploadService uploadService;

    @BeforeEach
    void setUp() {
        minioClient = mock(MinioClient.class);
        uploadService = new UploadService(minioClient, "mini-mall");
    }

    @Test
    void 合法图片上传到MinIO并返回uploads路径() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "商品图.JPG", "image/jpeg", new byte[]{1, 2, 3});
        when(minioClient.putObject(any(PutObjectArgs.class))).thenReturn(null);

        String url = uploadService.save(file);

        assertThat(url).startsWith("/uploads/").endsWith(".jpg");
        ArgumentCaptor<PutObjectArgs> captor = ArgumentCaptor.forClass(PutObjectArgs.class);
        verify(minioClient).putObject(captor.capture());
        PutObjectArgs args = captor.getValue();
        assertThat(args.bucket()).isEqualTo("mini-mall");
        assertThat(args.object()).isEqualTo(url.substring("/uploads/".length()));
        assertThat(args.contentType()).isEqualTo("image/jpeg");
    }

    @Test
    void 非白名单扩展名被拒绝且不调用MinIO() {
        for (String name : new String[]{"a.svg", "a.html", "a.txt", "a.exe", "noext"}) {
            MockMultipartFile file = new MockMultipartFile("file", name, "application/octet-stream", new byte[]{1});
            assertThatThrownBy(() -> uploadService.save(file))
                    .isInstanceOf(BizException.class)
                    .hasMessageContaining("仅支持");
        }
        verifyNoInteractions(minioClient);
    }

    @Test
    void 空文件被拒绝() {
        MockMultipartFile file = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[0]);
        assertThatThrownBy(() -> uploadService.save(file))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("请选择");
        verifyNoInteractions(minioClient);
    }

    @Test
    void 超过5MB被拒绝() {
        byte[] bytes = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "a.jpg", "image/jpeg", bytes);
        assertThatThrownBy(() -> uploadService.save(file))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("5MB");
        verifyNoInteractions(minioClient);
    }

    @Test
    void 启动时自动创建缺失的桶() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(false);

        uploadService.init();

        verify(minioClient).makeBucket(any(MakeBucketArgs.class));
    }
}
