package com.easemybooking.placeservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ImageStorageService {

    private final Path uploadDirectory;

    public ImageStorageService(@Value("${app.upload.dir:uploads/places}") String uploadDirectory) {
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create image upload directory", e);
        }
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is empty");
        }

        String contentType = file.getContentType();
        if (!"image/png".equalsIgnoreCase(contentType)
                && !"image/jpeg".equalsIgnoreCase(contentType)
                && !"image/jpg".equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException("Only PNG and JPG/JPEG images are allowed");
        }

        String extension = extension(file.getOriginalFilename(), contentType);
        String filename = UUID.randomUUID() + extension;
        Path target = uploadDirectory.resolve(filename).normalize();

        if (!target.getParent().equals(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid image filename");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            return "/api/places/images/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Could not store image", e);
        }
    }

    public Resource load(String filename) {
        try {
            Path file = uploadDirectory.resolve(filename).normalize();
            if (!file.getParent().equals(uploadDirectory) || !Files.exists(file)) {
                return null;
            }
            Resource resource = new UrlResource(file.toUri());
            return resource.exists() && resource.isReadable() ? resource : null;
        } catch (IOException e) {
            return null;
        }
    }

    public String contentType(String filename) {
        try {
            String type = Files.probeContentType(uploadDirectory.resolve(filename));
            return type != null ? type : "application/octet-stream";
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }

    private String extension(String originalFilename, String contentType) {
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension != null && !extension.isBlank()) {
            return "." + extension.toLowerCase();
        }
        return "image/png".equalsIgnoreCase(contentType) ? ".png" : ".jpg";
    }
}
