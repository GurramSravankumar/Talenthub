package com.sk.talenthub.education.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.education.Repository.CertificationRepository;
import com.sk.talenthub.education.dto.CertificationRequest;
import com.sk.talenthub.education.entity.Certification;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.repository.UserRepository;
import com.sk.talenthub.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CertificationServiceImpl implements CertificationService {
	
	private final CertificationRepository certificationRepository;
	private final CandidateRepository candidateRepository;

	
	@Override
	@Transactional
	public Certification createCertification(CertificationRequest certificationRequest, User user) {
		Candidate candidate = getCandidate(user);
		
		validateDates(certificationRequest);
		Certification certification = Certification.builder()
				.candidate(candidate)
				.name(certificationRequest.getName())
				.issuingOrganization(certificationRequest.getIssuingOrganization())
				.issueDate(certificationRequest.getIssueDate())
				.expirationDate(certificationRequest.getExpirationDate())
				.doesNotExpire(certificationRequest.isDoesNotExpire())
				.credentialId(certificationRequest.getCredentialId())
				.credentialUrl(certificationRequest.getCredentialUrl())
				.certificateImageUrl(certificationRequest.getCertificateImageUrl())
				.description(certificationRequest.getDescription())
				.build();
		return certificationRepository.save(certification);
		
	}

	@Override
	@Transactional
	public Certification updateCertification(Long certificationId, CertificationRequest certificationRequest,
			User user) {
		Candidate candidate = getCandidate(user);
		
		validateDates(certificationRequest);
		
		Certification certification = certificationRepository.findByIdAndCandidateId(certificationId,candidate.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Certification not found with id: " + certificationId));
		certification.setName(certificationRequest.getName());
		certification.setIssuingOrganization(certificationRequest.getIssuingOrganization());
		certification.setIssueDate(certificationRequest.getIssueDate());
		certification.setExpirationDate(certificationRequest.getExpirationDate());
		certification.setDoesNotExpire(certificationRequest.isDoesNotExpire());
		certification.setCredentialId(certificationRequest.getCredentialId());
		certification.setCredentialUrl(certificationRequest.getCredentialUrl());
		certification.setCertificateImageUrl(certificationRequest.getCertificateImageUrl());
		certification.setDescription(certificationRequest.getDescription());
		
		return certificationRepository.save(certification);
	}

	@Override
	@Transactional(readOnly = true)
	public Certification getCertificationById(Long certificationId, User user) {
		return certificationRepository.findByIdAndCandidateId(certificationId, getCandidate(user).getId())
				.orElseThrow(() -> new ResourceNotFoundException("Certification not found with id: " + certificationId));
		
	}

	@Override
	@Transactional(readOnly = true)
	public List<Certification> getAllCertifications(User user) {
		Candidate candidate = getCandidate(user);
		return certificationRepository.findByCandidateId(candidate.getId());	
	}

	@Override
	@Transactional
	public void deleteCertification(Long certificationId, User user) {
		Candidate candidate = getCandidate(user);
		Certification certification = certificationRepository.findByIdAndCandidateId(certificationId, candidate.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Certification not found with id: " + certificationId));
		certificationRepository.delete(certification);
		
	}
	private Candidate getCandidate(User user) {
		  return candidateRepository.findByUser(user)
	                .orElseThrow(() -> new ResourceNotFoundException(
	                        "Candidate not found for user: " + user.getEmail()));
	}
	
	 private void validateDates(CertificationRequest request) {

	        LocalDate issueDate = request.getIssueDate();
	        LocalDate expirationDate = request.getExpirationDate();

	        if (request.isDoesNotExpire() && expirationDate != null) {
	            throw new BusinessException(
	                    "Expiration date must be empty for a non-expiring certification");
	        }

	        if (!request.isDoesNotExpire() && expirationDate == null) {
	            throw new BusinessException(
	                    "Expiration date is required for an expiring certification");
	        }

	        if (expirationDate != null && expirationDate.isBefore(issueDate)) {
	            throw new BusinessException(
	                    "Expiration date cannot be before issue date");
	        }
	    }

}
