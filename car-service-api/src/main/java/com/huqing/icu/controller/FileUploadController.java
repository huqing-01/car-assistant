package com.huqing.icu.controller;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传接口（当前仅支持头像图片上传，本地磁盘存储 + 静态资源访问）。
 * 生产环境可将存储实现替换为对象存储（OSS/MinIO），返回的 url 契约保持不变。
 *
 * @author huqing
 */
@Tag(name = "文件上传接口")
@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    /**
     * 头像图片大小上限：2MB
     */
    private static final long MAX_AVATAR_SIZE = 2L * 1024 * 1024;

    /**
     * 允许的图片扩展名（白名单）
     */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");

    /**
     * 允许的图片 Content-Type（白名单）
     */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/pjpeg", "image/png", "image/webp");

    /**
     * 头像访问相对路径前缀（静态资源映射到本地 avatar 目录）
     */
    public static final String AVATAR_URL_PREFIX = "/uploads/avatar/";

    /**
     * 头像本地存储目录，可通过 app.upload.avatar-dir 配置（相对路径按进程工作目录解析）
     */
    @Value("${app.upload.avatar-dir:./uploads/avatar}")
    private String avatarDir;

    @Operation(summary = "上传头像图片（需登录，multipart/form-data 字段名 file）")
    @PostMapping(value = "/upload/avatar", produces = MediaType.APPLICATION_JSON_VALUE)
    public R<Map<String, String>> uploadAvatar(@RequestParam(value = "file", required = false) MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "请选择要上传的头像图片");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(), "头像图片大小不能超过2MB");
        }

        String declaredExt = resolveExtension(file.getOriginalFilename());
        if (declaredExt == null || !ALLOWED_EXTENSIONS.contains(declaredExt)) {
            throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(),
                    "仅支持 jpg、jpeg、png、webp 格式的图片");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().trim().toLowerCase(Locale.ROOT);
        if (StringUtils.isNotBlank(contentType) && !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(),
                    "仅支持 jpg、jpeg、png、webp 格式的图片");
        }

        try {
            // 简单文件头（魔数）校验，避免把非图片文件改扩展名绕过
            String detectedExt = detectImageExt(readHeader(file.getInputStream()));
            if (detectedExt == null) {
                throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(),
                        "图片内容无法识别，请重新选择图片");
            }

            Path dir = Paths.get(avatarDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + detectedExt;
            Path target = dir.resolve(fileName).normalize();
            if (!target.startsWith(dir)) {
                throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(), "头像保存失败，请稍后重试");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            Map<String, String> data = new HashMap<>(2);
            data.put("url", AVATAR_URL_PREFIX + fileName);
            return R.ok(data);
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("头像图片保存失败, dir={}", avatarDir, e);
            throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL.getCode(), "头像上传失败，请稍后重试");
        }
    }

    /**
     * 解析文件扩展名（小写，不带点），没有扩展名返回 null
     *
     * @param originalFilename 原始文件名
     * @return
     */
    private String resolveExtension(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return null;
        }
        String name = originalFilename.trim();
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == name.length() - 1) {
            return null;
        }
        return name.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 读取文件头最多 12 字节用于魔数校验
     *
     * @param in 输入流
     * @return
     * @throws IOException
     */
    private byte[] readHeader(InputStream in) throws IOException {
        byte[] header = new byte[12];
        int read = 0;
        try (InputStream input = in) {
            while (read < 12) {
                int n = input.read(header, read, 12 - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
        }
        if (read == 12) {
            return header;
        }
        byte[] actual = new byte[read];
        System.arraycopy(header, 0, actual, 0, read);
        return actual;
    }

    /**
     * 通过文件头识别图片格式：jpg / png / webp，无法识别返回 null
     *
     * @param header 文件头字节
     * @return
     */
    private String detectImageExt(byte[] header) {
        if (header == null) {
            return null;
        }
        // JPEG: FF D8 FF
        if (header.length >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (header.length >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 0x50
                && header[2] == 0x4E
                && header[3] == 0x47
                && header[4] == 0x0D
                && header[5] == 0x0A
                && header[6] == 0x1A
                && header[7] == 0x0A) {
            return "png";
        }
        // WEBP: "RIFF" + 4 字节长度 + "WEBP"
        if (header.length >= 12
                && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
