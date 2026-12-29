package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public Map<String, String> store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择需要上传的文件");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename());
        if (original.contains("..")) {
            throw new BizException("文件名不合法");
        }
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            ext = original.substring(dot).toLowerCase();
        }
        String stored = UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            file.transferTo(root.resolve(stored));
        } catch (IOException e) {
            throw new BizException("文件保存失败：" + e.getMessage());
        }
        Map<String, String> result = new LinkedHashMap<>();
        result.put("fileName", original);
        result.put("fileUrl", "/uploads/" + stored);
        return result;
    }
}
