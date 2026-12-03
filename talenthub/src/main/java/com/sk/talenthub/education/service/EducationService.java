package com.sk.talenthub.education.service;

import java.util.List;

import com.sk.talenthub.education.dto.EducationRequest;
import com.sk.talenthub.education.entity.Education;
import com.sk.talenthub.user.entity.User;

public interface EducationService {
	
	Education createEducation(EducationRequest education, User user);
	
	Education updateEducation(User user, Long educationId, EducationRequest request);
	
	Education getEducationById(Long educationId);
	
	List<Education> getMyEducations(User user);
	
	void deleteEducation(User user, Long educationId);

}
