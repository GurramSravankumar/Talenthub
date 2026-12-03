package com.sk.talenthub.skill.service;

import java.util.Set;

import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.user.entity.User;

public interface SkillService {
	
	Skill ceateSkill(String name);
	
	Skill getSkillById(Long skillId);
	
	Set<Skill> getALlSkills();
	
	Set<Skill> getMySkills(User ueser);
	
	void addSkillToMyProfile(User user, Long skillId);
	
	void removeSkillFromMyProfile(User user, Long skillId);
	

}
