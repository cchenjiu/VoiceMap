package com.voicemap.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传服务（COS 未配置时使用本地存储）
 */
@Slf4j
@Service
public class CosService {

    @Value("${voicemap.cos.bucket-name:}")
    private String bucketName;

    @Value("${voicemap.cos.base-url:}")
    private String baseUrl;

    @Value("${server.port:8082}")
    private int serverPort;

    private boolean useLocal;

    @jakarta.annotation.PostConstruct
    public void init() {
        useLocal = bucketName == null || bucketName.isBlank() || bucketName.contains("your-");
        if (useLocal) {
            log.info("COS 未配置，使用本地存储");
        } else {
            log.info("COS 配置检测到，bucket={}", bucketName);
        }
    }

    public String upload(MultipartFile file, String dirPrefix) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = dirPrefix + UUID.randomUUID() + suffix;

        if (useLocal) {
            return saveLocal(file, filename);
        }
        return saveToCos(file, filename);
    }

    private String saveLocal(MultipartFile file, String filename) throws IOException {
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads").toAbsolutePath();
        Files.createDirectories(uploadDir);
        Path filePath = uploadDir.resolve(filename);
        Files.createDirectories(filePath.getParent());
        Files.copy(file.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        String url = "http://192.168.28.157:" + serverPort + "/uploads/" + filename;
        log.info("本地存储: {}", url);
        return url;
    }

    private String saveToCos(MultipartFile file, String filename) throws IOException {
        // COS 上传逻辑（配置好后启用）
        throw new IOException("COS 未配置，请配置 voicemap.cos 相关参数");
    }

    public void delete(String fileUrl) {
        if (useLocal && fileUrl != null && fileUrl.contains("/uploads/")) {
            try {
                String path = fileUrl.substring(fileUrl.indexOf("/uploads/") + 1);
                Files.deleteIfExists(Paths.get(path));
            } catch (Exception e) {
                log.warn("本地文件删除失败: {}", e.getMessage());
            }
        }
    }
}
