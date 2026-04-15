package com.catering.service;

import com.catering.common.BusinessException;
import com.catering.common.ErrorCode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    @Value("${app.upload-dir}")
    private String uploadDir;

    public String storeAvatar(MultipartFile file) {
        return storeFile(file, "", "请上传头像", "头像上传失败");
    }

    public String storeReviewImage(MultipartFile file) {
        return storeFile(file, "reviews", "请上传评价图片", "评价图片上传失败");
    }

    private String storeFile(MultipartFile file, String subDir, String emptyMessage, String failMessage) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, emptyMessage);
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            Path dir = Paths.get(uploadDir);
            if (subDir != null && !subDir.isBlank()) {
                dir = dir.resolve(subDir);
            }
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            file.transferTo(target.toFile());
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, failMessage);
        }
        if (subDir != null && !subDir.isBlank()) {
            return "/uploads/" + subDir + "/" + filename;
        }
        return "/uploads/" + filename;
    }
}
