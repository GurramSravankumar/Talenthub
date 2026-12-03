package com.sk.talenthub.skill.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.repository.SkillRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

	private final SkillRepository skillRepository;
	private final CandidateRepository candidateRepository;
	@Override
	@Transactional
	public Skill ceateSkill(String name) {
		String normalizedSkillName =  name.trim();
		if(normalizedSkillName.isEmpty()) {
			throw new BusinessException("Skill name cannot be empty");
		}
		
		if(skillRepository.findByName(normalizedSkillName).isPresent()) {
			throw new BusinessException("Skill already exists:" + normalizedSkillName);
		}
		
		Skill skill = Skill.builder()
				.name(normalizedSkillName)
				.build();
		
		return skillRepository.save(skill);
	}

	@Override
	public Skill getSkillById(Long skillId) {
		
		return skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
	}

	@Override
	@Transactional(readOnly = true)
	public Set<Skill> getALlSkills() {
		
		return new HashSet<>(skillRepository.findAll());
	}

	@Override
	public Set<Skill> getMySkills(User user) {
		Candidate candidate = getCandidate(user);
		return new HashSet<>(candidate.getSkills());
	}

	@Override
	public void addSkillToMyProfile(User user, Long skillId) {
		
		Candidate candidate = getCandidate(user);
		
		Skill skill = skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
		if(candidate.getSkills().contains(skill)) {
			throw new BusinessException("Skill already added to your profile");
		}
		candidate.getSkills().add(skill);
		
	}

	@Override
	public void removeSkillFromMyProfile(User user, Long skillId) {
		Candidate candidate = getCandidate(user);
		
		Skill skill = skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
		if(!candidate.getSkills().contains(skill)) {
			throw new BusinessException("Skill not found in your profile");
		}
		
		candidate.getSkills().remove(skill);
		
	}
	
	private Candidate getCandidate(User user) {
		return candidateRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user: " + user.getEmail()));
	}

}
