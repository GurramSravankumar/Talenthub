package com.sk.talenthub.experience.serivce;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
	
	void upload(MultipartFile file, String fileKey);

	void uploadBytes(byte[] content, String fileKey);

	Resource loadAsResource(String fileKey);

	byte[] loadBytes(String fileKey);

	void delete(String fileKey);
}


