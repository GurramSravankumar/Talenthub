package com.sk.talenthub.experience.serivce;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
	
	void upload(MultipartFile file , String fileKey);

	void delete(String fileKey);
}


