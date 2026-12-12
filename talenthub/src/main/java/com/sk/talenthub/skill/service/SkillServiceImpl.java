package com.sk.talenthub.skill.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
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
	@CacheEvict(value = "skills", allEntries = true)
	public Skill createSkill(String name) {
		String normalizedSkillName = name.trim();
		if (normalizedSkillName.isEmpty()) {
			throw new BusinessException("Skill name cannot be empty");
		}
		
		if (skillRepository.findByName(normalizedSkillName).isPresent()) {
			throw new BusinessException("Skill already exists: " + normalizedSkillName);
		}
		
		Skill skill = Skill.builder()
				.name(normalizedSkillName)
				.build();
		
		return skillRepository.save(skill);
	}

	@Override
	@Transactional(readOnly = true)
	@Cacheable(value = "skills", key = "#skillId")
	public Skill getSkillById(Long skillId) {
		return skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
	}

	@Override
	@Transactional(readOnly = true)
	@Cacheable(value = "skills", key = "'all'")
	public Set<Skill> getAllSkills() {
		return new HashSet<>(skillRepository.findAll());
	}

	@Override
	@Transactional(readOnly = true)
	public Set<Skill> getMySkills(User user) {
		Candidate candidate = getCandidate(user);
		return new HashSet<>(candidate.getSkills());
	}

	@Override
	@Transactional
	public void addSkillToMyProfile(User user, Long skillId) {
		Candidate candidate = getCandidate(user);
		
		Skill skill = skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
		if (candidate.getSkills().contains(skill)) {
			throw new BusinessException("Skill already added to your profile");
		}
		candidate.getSkills().add(skill);
		candidateRepository.save(candidate);
	}

	@Override
	@Transactional
	public void removeSkillFromMyProfile(User user, Long skillId) {
		Candidate candidate = getCandidate(user);
		
		Skill skill = skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
		if (!candidate.getSkills().contains(skill)) {
			throw new BusinessException("Skill not found in your profile");
		}
		
		candidate.getSkills().remove(skill);
		candidateRepository.save(candidate);
	}

	@Override
	@Transactional
	@Caching(evict = {
			@CacheEvict(value = "skills", key = "#skillId"),
			@CacheEvict(value = "skills", key = "'all'")
	})
	public void deleteSkill(Long skillId) {
		Skill skill = skillRepository.findById(skillId)
				.orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
		skillRepository.delete(skill);
	}
	
	private Candidate getCandidate(User user) {
		return candidateRepository.findByUser(user)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user: " + user.getEmail()));
	}

}
