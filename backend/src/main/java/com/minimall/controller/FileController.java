package com.minimall.controller;

import com.minimall.common.BizException;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/uploads")
public class FileController {

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "gif", "image/gif"
    );

    private final MinioClient minioClient;
    private final String bucket;

    public FileController(MinioClient minioClient, @Value("${app.minio.bucket}") String bucket) {
        this.minioClient = minioClient;
        this.bucket = bucket;
    }

    @GetMapping("/{filename:.+}")
    public void get(@PathVariable String filename, HttpServletResponse response) throws IOException {
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            throw BizException.notFound("图片不存在");
        }
        String ext = "";
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            ext = filename.substring(dot + 1).toLowerCase(Locale.ROOT);
        }
        String contentType = CONTENT_TYPES.getOrDefault(ext, "application/octet-stream");

        try (GetObjectResponse object = minioClient.getObject(
                GetObjectArgs.builder().bucket(bucket).object(filename).build())) {
            response.setContentType(contentType);
            response.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=3600");
            object.transferTo(response.getOutputStream());
        } catch (ErrorResponseException ex) {
            if ("NoSuchKey".equals(ex.errorResponse().code())) {
                throw BizException.notFound("图片不存在");
            }
            throw new RuntimeException("图片读取失败", ex);
        } catch (Exception ex) {
            throw new RuntimeException("图片读取失败", ex);
        }
    }
}
