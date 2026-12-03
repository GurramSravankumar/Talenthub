package com.sk.talenthub.experience.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeRequest {
	
	@NotBlank(message = "Resume title is mandatory")
	@Size(max=20,message ="Resume title must not exceed 200 characters")
	private String title;
	
	@NotNull(message = "Resume title must not exceed 200 characters")
	private MultipartFile file;
	
	private boolean primaryResume;

}
