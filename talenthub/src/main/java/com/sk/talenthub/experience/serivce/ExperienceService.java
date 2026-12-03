package com.sk.talenthub.experience.serivce;

import java.util.List;

import com.sk.talenthub.experience.dto.ExperienceRequest;
import com.sk.talenthub.experience.entity.Experience;
import com.sk.talenthub.user.entity.User;

public interface ExperienceService {
	
	Experience createExperience(ExperienceRequest request , User user);
	
	Experience updateExperience(User user, Long experienceId, ExperienceRequest request);
	
	Experience getExperienceById(Long experienceId);
	
	List<Experience> getMyExperiences(User user);
	
	void deleteExperience(User user,Long experineceId);

}
