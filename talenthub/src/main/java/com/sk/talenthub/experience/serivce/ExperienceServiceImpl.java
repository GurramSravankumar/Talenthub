package com.sk.talenthub.experience.serivce;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.experience.dto.ExperienceRequest;
import com.sk.talenthub.experience.entity.Experience;
import com.sk.talenthub.experience.repository.ExperienceRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl implements ExperienceService {
	
	private final CandidateRepository candidateRepository;
	private final ExperienceRepository experienceRepository;

	@Override
	@Transactional
	public Experience createExperience(ExperienceRequest request, User user) {
		Candidate candidate = getCandidate(user);
		ValidateDates(request);
		Experience experience = Experience.builder()
				.candidate(candidate)
				.companyName(request.getCompanyName())
				.jobTitle(request.getJobTitle())
				.employmentType(request.getEmploymentType())
				.startDate(request.getStartDate())
				.endDate(request.getEndDate())
				.isCurrent(request.isCurrent())
				.description(request.getDescription())
				.location(request.getLocation())
				.build();
		return experienceRepository.save(experience);
	}

	@Override
	@Transactional
	public Experience updateExperience(User user, Long experienceId, ExperienceRequest request) {
		Candidate candidate = getCandidate(user);
		
		ValidateDates(request);
		Experience experience = experienceRepository.findByIdAndCandidateId(experienceId, candidate.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Experience not found for id: " + experienceId));
		
		experience.setCompanyName(request.getCompanyName());
		experience.setJobTitle(request.getJobTitle());
		experience.setEmploymentType(request.getEmploymentType());
		experience.setStartDate(request.getStartDate());
		experience.setEndDate(request.getEndDate());
		experience.setCurrent(request.isCurrent());
		experience.setDescription(request.getDescription());
		experience.setLocation(request.getLocation());
		return experienceRepository.save(experience);
		
	}

	private void ValidateDates(ExperienceRequest request) {
		LocalDate startDate = request.getStartDate();
		LocalDate endDate = request.getEndDate();
		
		if(request.isCurrent() && endDate !=null) {
			throw new BusinessException("End date must be null if the experience is marked as current.");
		}
		if(!request.isCurrent() && endDate == null) {
			throw new BusinessException("End date must be provided if the experience is not marked as current.");
		}
		if(endDate != null && startDate.isAfter(endDate)) {
			throw new BusinessException("Start date cannot be after end date.");
		}
		
	}

	@Override
	public Experience getExperienceById(Long experienceId) {
		return experienceRepository.findById(experienceId)
				.orElseThrow(() -> new ResourceNotFoundException("Experience not found for id: " + experienceId));
	}

	@Override
	public List<Experience> getMyExperiences(User user) {
		Candidate candidate = getCandidate(user);
		return experienceRepository.findByCandidateId(candidate.getId());
	}

	@Override
	@Transactional
	public void deleteExperience(User user, Long experineceId) {
		Candidate candidate = getCandidate(user);
		Experience experience = experienceRepository.findByIdAndCandidateId(experineceId, candidate.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Experience not found for id: " + experineceId));
		experienceRepository.delete(experience);
	}
	
	private Candidate getCandidate(User user) {
        return candidateRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found for user: " + user.getEmail()
                        ));
    }

	

	
	
}
