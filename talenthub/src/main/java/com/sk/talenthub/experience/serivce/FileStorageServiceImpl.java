package com.sk.talenthub.experience.serivce;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.sk.talenthub.common.exception.BusinessException;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path storageLocation =
            Paths.get("D:/talenthub-storage");

    @Override
    public void upload(MultipartFile file, String fileKey) {

    	 Path targetPath = storageLocation.resolve(fileKey);
        try {

            Files.createDirectories(targetPath.getParent());

            file.transferTo(targetPath);

        } catch (IOException e) {
            throw new BusinessException("Failed to store resume file");
        }
    }

    @Override
    public void delete(String fileKey) {

        try {
            Path targetPath = storageLocation.resolve(fileKey);

            Files.deleteIfExists(targetPath);

        } catch (IOException e) {
            throw new BusinessException("Failed to delete resume file");
        }
    }
}