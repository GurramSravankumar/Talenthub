package com.sk.talenthub.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileRequest {
	
	@NotBlank(message = "First name is required")
	@Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
	private String firstName;
	
	@NotBlank(message = "Last name is required")
	@Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
	private String lastName;
	
	@NotBlank(message = "Phone number is required")
	@Size(min = 10, max = 15, message = "Phone number must be between 10 and 15 characters")
	private String phoneNumber;
	
	@NotBlank(message = "Headline is required")
	@Size(min = 5, max = 100, message = "Headline must be between 5 and 100 characters")
	private String headline;
	
	@NotBlank(message = "Summary is required")
	@Size(min = 10, max = 500, message = "Summary must be between 10 and 500 characters")
	private String summary;
	
	
	//private String profilePictureUrl;
	

}
