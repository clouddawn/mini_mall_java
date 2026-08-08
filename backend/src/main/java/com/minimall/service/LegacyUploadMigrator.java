package com.minimall.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class LegacyUploadMigrator implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LegacyUploadMigrator.class);

    private final MinioClient minioClient;
    private final String bucket;
    private final Path legacyDir;
    private final boolean enabled;

    public LegacyUploadMigrator(MinioClient minioClient,
                                @Value("${app.minio.bucket}") String bucket,
                                @Value("${app.minio.legacy-dir:./uploads}") String legacyDir,
                                @Value("${app.minio.migrate-legacy:true}") boolean enabled) {
        this.minioClient = minioClient;
        this.bucket = bucket;
        this.legacyDir = Paths.get(legacyDir).toAbsolutePath().normalize();
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || !Files.isDirectory(legacyDir)) {
            return;
        }
        try (Stream<Path> files = Files.list(legacyDir)) {
            long count = 0;
            for (Path file : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(file.getFileName().toString())
                        .stream(Files.newInputStream(file), Files.size(file), -1)
                        .build());
                count++;
            }
            if (count > 0) {
                log.info("旧本地图片已迁移 {} 个文件到 MinIO 桶 {}", count, bucket);
            }
        } catch (Exception ex) {
            log.error("旧本地图片迁移失败：{}", ex.getMessage());
        }
    }
}
