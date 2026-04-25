package com.cms.blog.controller;

import com.cms.blog.common.Result;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api")
public class FileUploadController {

    @Value("${file.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize;

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp"
    );

    @PostConstruct
    public void init() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("上传目录已创建: {}", uploadPath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("创建上传目录失败: {}", e.getMessage());
        }
    }

    @PostMapping("/admin/upload/image")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file,
                                       HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        if (file.getSize() > maxFileSize) {
            return Result.error("文件大小超过限制，最大支持10MB");
        }

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();

        if (contentType != null && !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            return Result.error("不支持的文件类型，请上传图片文件");
        }

        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            return Result.error("不支持的文件格式，请上传 JPG、PNG、GIF、WEBP 等图片格式");
        }

        try {
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path dateDir = Paths.get(uploadDir, datePath);
            if (!Files.exists(dateDir)) {
                Files.createDirectories(dateDir);
            }

            String newFilename = UUID.randomUUID().toString() + "." + extension.toLowerCase();
            Path filePath = dateDir.resolve(newFilename);
            Files.copy(file.getInputStream(), filePath);

            String baseUrl = getBaseUrl(request);
            String relativePath = "/api/uploads/" + datePath + "/" + newFilename;
            String fullUrl = baseUrl + relativePath;

            log.info("图片上传成功: {}", fullUrl);
            return Result.success(fullUrl);
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    private String getExtension(String filename) {
        if (!StringUtils.hasText(filename)) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1);
    }

    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();

        StringBuilder baseUrl = new StringBuilder();
        baseUrl.append(scheme).append("://").append(serverName);

        if ((scheme.equals("http") && serverPort != 80) ||
            (scheme.equals("https") && serverPort != 443)) {
            baseUrl.append(":").append(serverPort);
        }

        return baseUrl.toString();
    }
}
