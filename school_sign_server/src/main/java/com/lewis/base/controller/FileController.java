package com.lewis.base.controller;

import com.lewis.base.config.Contance;
import com.lewis.base.entity.ComResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
public class FileController {
    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @RequestMapping(value = "/upload")
    public ComResult<String> upload(@RequestParam("file") MultipartFile file) {
        ComResult<String> comResult = new ComResult<>();
        comResult.setCode(0);

        if (file == null || file.isEmpty()) {
            comResult.setMsg("文件为空");
            return comResult;
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.trim().isEmpty()) {
            comResult.setMsg("文件名无效");
            return comResult;
        }

        try {
            File dest = Contance.resolveUploadFile(originalName);
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            file.transferTo(dest);
            log.info("文件上传成功: {}", dest.getAbsolutePath());
            comResult.setMsg("上传成功");
            comResult.setData(dest.getName());
            return comResult;
        } catch (IllegalStateException | IOException e) {
            log.error("文件上传失败", e);
        }

        comResult.setMsg("上传失败");
        return comResult;
    }
}
