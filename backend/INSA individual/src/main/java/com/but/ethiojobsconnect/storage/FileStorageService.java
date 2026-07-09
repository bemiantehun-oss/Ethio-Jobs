package com.but.ethiojobsconnect.storage;

import com.but.ethiojobsconnect.common.error.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L;
    private static final Set<String> IMAGE_TYPES = Set.of("image/png", "image/jpeg", "image/webp");

    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String storeCv(MultipartFile file) {
        validateFile(file);
        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CV must be a PDF file");
        }
        return store(file, "cvs", ".pdf");
    }

    public String storeLogo(MultipartFile file) {
        validateFile(file);
        if (!IMAGE_TYPES.contains(file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Logo must be PNG, JPG, or WebP");
        }
        String extension = extensionFrom(file.getOriginalFilename(), ".png");
        return store(file, "logos", extension);
    }

    private String store(MultipartFile file, String folder, String extension) {
        try {
            Path targetDir = uploadDir.resolve(folder).normalize();
            Files.createDirectories(targetDir);
            String filename = UUID.randomUUID() + extension;
            Path targetFile = targetDir.resolve(filename).normalize();
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + folder + "/" + filename;
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store file");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File must be 5MB or smaller");
        }
    }

    private String extensionFrom(String originalFilename, String fallback) {
        String cleaned = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int index = cleaned.lastIndexOf('.');
        if (index < 0) {
            return fallback;
        }
        return cleaned.substring(index).toLowerCase();
    }
}
