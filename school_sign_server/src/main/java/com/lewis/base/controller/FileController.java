package com.lewis.base.controller;

import com.lewis.base.config.Contance;
import com.lewis.base.entity.ComResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
public class FileController {
    private static final Logger log = LoggerFactory.getLogger(FileController.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");

    @PostMapping(value = "/upload")
    public ComResult<String> upload(@RequestParam("file") MultipartFile file) {
        ComResult<String> comResult = new ComResult<>();

        if (file == null || file.isEmpty()) {
            comResult.setCode(1);
            comResult.setMsg("文件为空");
            return comResult;
        }

        String originalName = file.getOriginalFilename();
        String ext = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            comResult.setCode(1);
            comResult.setMsg("仅支持 jpg/jpeg/png/webp 图片");
            return comResult;
        }

        try {
            byte[] header = new byte[12];
            int read = file.getInputStream().read(header);
            if (!isValidImageMagic(header, read, ext)) {
                comResult.setCode(1);
                comResult.setMsg("文件内容与图片格式不匹配");
                return comResult;
            }

            String safeName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            File dest = Contance.resolveUploadFile(safeName);
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            file.transferTo(dest);
            log.info("文件上传成功: {}", dest.getName());
            comResult.setCode(0);
            comResult.setMsg("上传成功");
            comResult.setData(safeName);
            return comResult;
        } catch (IllegalStateException | IOException e) {
            log.error("文件上传失败", e);
        }

        comResult.setCode(1);
        comResult.setMsg("上传失败");
        return comResult;
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private boolean isValidImageMagic(byte[] h, int n, String ext) {
        if (n < 4) {
            return false;
        }
        if ("jpg".equals(ext) || "jpeg".equals(ext)) {
            return (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
        }
        if ("png".equals(ext)) {
            return (h[0] & 0xFF) == 0x89 && h[1] == 0x50 && h[2] == 0x4E && h[3] == 0x47;
        }
        if ("webp".equals(ext)) {
            return n >= 12
                    && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
        }
        return false;
    }
}
