package com.sk.talenthub.education.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.education.Repository.EducationRepository;
import com.sk.talenthub.education.dto.EducationRequest;
import com.sk.talenthub.education.entity.Education;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EducationServiceImpl implements EducationService {
	
	private final EducationRepository educationRepository;
	
	private final CandidateRepository candidateRepository;

	@Override
	@Transactional
	public Education createEducation(EducationRequest request, User user) {
		Candidate candidate = getCandicate(user);
		validateDates(request);
		
		Education education =  Education.builder()
				.candidate(candidate)
				.schoolName(request.getSchoolName())
				.degree(request.getDegree())
				.fieldOfStudy(request.getFieldOfStudy())
				.location(request.getLocation())
				.startDate(request.getStartDate())
				.endDate(request.getEndDate())
				.current(request.isCurrent())
				.description(request.getDescription())
				.build();
		return educationRepository.save(education);
	}

	@Override
	@Transactional
	public Education updateEducation(User user, Long educationId, EducationRequest request) {
		
		return educationRepository.findById(educationId)
				.map(education -> {
					if(!education.getCandidate().getUser().getId().equals(user.getId())) {
						throw new BusinessException("You are not authorized to update this education");
					}
					validateDates(request);
					education.setSchoolName(request.getSchoolName());
					education.setDegree(request.getDegree());
					education.setFieldOfStudy(request.getFieldOfStudy());
					education.setLocation(request.getLocation());
					education.setStartDate(request.getStartDate());
					education.setEndDate(request.getEndDate());
					education.setCurrent(request.isCurrent());
					education.setDescription(request.getDescription());
					
					return educationRepository.save(education);
				})
				.orElseThrow(() -> new ResourceNotFoundException("Education not found with id: " + educationId));
	}

	@Override
	@Transactional(readOnly = true)
	public Education getEducationById(Long educationId) {
		return educationRepository.findById(educationId)
				.orElseThrow(() -> new ResourceNotFoundException("Education not found with id: " + educationId));
		
	}

	@Override
	@Transactional(readOnly=true)
	public List<Education> getMyEducations(User user) {
		
		Candidate candidate = getCandicate(user);
		return educationRepository.findByCandidateId(candidate.getId());
	}

	@Override
	@Transactional
	public void deleteEducation(User user, Long educationId) {
		Candidate candidate = getCandicate(user);
		
		Education education = educationRepository.findByIdAndCandidateId(educationId,candidate.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Education not found with id: " + educationId));
		educationRepository.delete(education);
		
	}
	
	private Candidate getCandicate(User user) {
		return candidateRepository.findByUser(user)
				.orElseThrow(() -> new ResourceNotFoundException("Candidate not found for user: " + user.getEmail()));
	}
	
	private void validateDates(EducationRequest request) {
		
		LocalDate startDate = request.getStartDate();
		LocalDate endDate = request.getEndDate();
		
		if(request.isCurrent() && endDate != null) {
			throw new BusinessException("End date should be empty for current education");
		}
		
		if(!request.isCurrent() && endDate == null) {
			throw new BusinessException("End date is required for non-current education");
		}
		
		if(startDate != null && endDate != null && startDate.isAfter(endDate)) {
			throw new BusinessException("Start date cannot be after end date");
		}
		
		if(endDate != null && endDate.isAfter(LocalDate.now())) {
			throw new BusinessException("End date cannot be in the future");
		}
	}
	
	


}
