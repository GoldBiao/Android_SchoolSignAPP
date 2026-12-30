package com.lewis.base.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class Contance {

    private static String uploadPath = "./uploads";

    @Value("${web.upload-path:./uploads}")
    private String configuredUploadPath;

    @PostConstruct
    public void init() {
        Path normalized = Paths.get(configuredUploadPath).toAbsolutePath().normalize();
        File dir = normalized.toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
        uploadPath = normalized.toString();
    }

    public static String getUploadPath() {
        return uploadPath;
    }

    public static File resolveUploadFile(String fileName) {
        String safeName = Paths.get(fileName).getFileName().toString();
        return new File(uploadPath, safeName);
    }
}
