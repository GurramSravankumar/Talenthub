package com.sk.talenthub.experience.serivce;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path storageLocation;

    public FileStorageServiceImpl(
            @Value("${app.storage.location:D:/talent hub resources/resumes}") String storageDir) {
        this.storageLocation = Paths.get(storageDir).toAbsolutePath().normalize();
    }

    @Override
    public void upload(MultipartFile file, String fileKey) {
        Path targetPath = storageLocation.resolve(fileKey).normalize();
        try {
            Files.createDirectories(targetPath.getParent());
            file.transferTo(targetPath);
        } catch (IOException e) {
            throw new BusinessException("Failed to store resume file");
        }
    }

    @Override
    public void uploadBytes(byte[] content, String fileKey) {
        Path targetPath = storageLocation.resolve(fileKey).normalize();
        try {
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, content);
        } catch (IOException e) {
            throw new BusinessException("Failed to store resume file");
        }
    }

    @Override
    public Resource loadAsResource(String fileKey) {
        try {
            Path filePath = storageLocation.resolve(fileKey).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file not found: " + fileKey);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException("Invalid resume file path");
        }
    }

    @Override
    public byte[] loadBytes(String fileKey) {
        try {
            Path filePath = storageLocation.resolve(fileKey).normalize();
            if (!Files.exists(filePath)) {
                throw new ResourceNotFoundException("Resume file not found: " + fileKey);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new BusinessException("Failed to read resume file");
        }
    }

    @Override
    public void delete(String fileKey) {
        try {
            Path targetPath = storageLocation.resolve(fileKey).normalize();
            Files.deleteIfExists(targetPath);
        } catch (IOException e) {
            throw new BusinessException("Failed to delete resume file");
        }
    }
}