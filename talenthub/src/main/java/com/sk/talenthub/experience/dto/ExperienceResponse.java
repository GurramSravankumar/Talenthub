package com.sk.talenthub.experience.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExperienceResponse {
	
	private Long experienceId;
	
	private String companyName;
	
	private String jobTitle;
	
	private String employmentType;
	
	private String location;
	
	private String startDate;
	
	private String endDate;
	
	private boolean current;
	
	private String description;

}
