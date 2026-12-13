package com.sk.talenthub.experience.serivce;

import java.util.List;

import java.util.Optional;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.experience.dto.ResumeRequest;
import com.sk.talenthub.experience.dto.ResumeResponse;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {
	
	private final CandidateRepository candidateRepository;
	
	private final ResumeRepository resumeRepository;
	
	private final FileStorageService fileStorageService;
	
	private final ApplicationRepository applicationRepository;
	
	
	public ResumeResponse uploadResume(User user, ResumeRequest request) {
		
		Candidate candidate = getCandidate(user);
		if(request.getFile() == null || request.getFile().isEmpty()) {
			throw new BusinessException("Resume file is required");
		}
		
		String contentType = request.getFile().getContentType();
		
		if(!"application/pdf".equalsIgnoreCase(contentType)) {
			throw new BusinessException("Only pdf resumes are allowed");
		}
		
		String OriginalFileName = request.getFile().getOriginalFilename();
		
		String extension = ".pdf";
		
		String fileKey = "resumes/"+candidate.getId()+"/"+UUID.randomUUID()+extension;
		
		// File storage will be added here.
		fileStorageService.upload(request.getFile(), fileKey);
		
		// The filekey identifies where the pdf will be stored.
		
		Optional<Resume> existingPrimary = resumeRepository.findByCandidateIdAndPrimaryResumeTrue(candidate.getId());
		boolean makePrimary = request.isPrimaryResume();
		if(existingPrimary.isEmpty()) {
			makePrimary = true;
		}
		if(makePrimary && existingPrimary.isPresent()) {
			Resume oldPrimary = existingPrimary.get();
			oldPrimary.setPrimaryResume(false);
			resumeRepository.save(oldPrimary);
		}
		Resume resume = new Resume();
		
		resume.setCandidate(candidate);
		resume.setTitle(request.getTitle());
		resume.setFileKey(fileKey);
		resume.setOriginalFileName(OriginalFileName);
		resume.setFileSize(request.getFile().getSize());
		resume.setContentType(contentType);
		resume.setPrimaryResume(makePrimary);
		
		Resume savedResume = resumeRepository.save(resume);
	    return new ResumeResponse(
	            savedResume.getId(),
	            savedResume.getTitle(),
	            savedResume.getOriginalFileName(),
	            savedResume.getContentType(),
	            savedResume.getFileSize(),
	            savedResume.isPrimaryResume(),
	            "/api/v1/resumes/" + savedResume.getId() + "/file",
	            savedResume.getCreatedAt(),
	            savedResume.getUpdatedAt()
	    );
		
	}
	
	private Candidate getCandidate(User user) {
		
		return candidateRepository.findByUser(user).orElseThrow(()-> new ResourceNotFoundException("Candidate not found for user:"+user.getEmail()));
	}

	@Override
	public ResumeResponse getResumeById(Long resumeId) {
		
		Resume resume = resumeRepository.findById(resumeId)
				.orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));
		
		return new ResumeResponse(
	            resume.getId(),
	            resume.getTitle(),
	            resume.getOriginalFileName(),
	            resume.getContentType(),
	            resume.getFileSize(),
	            resume.isPrimaryResume(),
	            "/api/v1/resumes/" + resume.getId() + "/file",
	            resume.getCreatedAt(),
	            resume.getUpdatedAt()
	    );
	}

	@Override
	public Resource downloadResumeFile(Long resumeId) {
		Resume resume = resumeRepository.findById(resumeId)
				.orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));
		return fileStorageService.loadAsResource(resume.getFileKey());
	}

	@Override
	public List<ResumeResponse> getMyResumes(User user) {
		Candidate candidate = getCandidate(user);
		
		return resumeRepository.findByCandidateId(candidate.getId())
				.stream()
				.map(resume -> new ResumeResponse(
						resume.getId(),
						resume.getTitle(),
						resume.getOriginalFileName(),
						resume.getContentType(),
						resume.getFileSize(),
						resume.isPrimaryResume(),
						"/api/v1/resumes/" + resume.getId() + "/file",
						resume.getCreatedAt(),
						resume.getUpdatedAt()
				))
				.toList();
	}

	@Override
	@Transactional
	public ResumeResponse setPrimaryResume(User user, Long resumeId) {

	    Candidate candidate = getCandidate(user);

	    Resume resume = resumeRepository
	            .findByIdAndCandidateId(resumeId, candidate.getId())
	            .orElseThrow(() ->
	                    new ResourceNotFoundException(
	                            "Resume not found with id: " + resumeId
	                    ));

	    Resume currentPrimary = resumeRepository
	            .findByCandidateIdAndPrimaryResumeTrue(candidate.getId())
	            .orElse(null);

	    if (currentPrimary != null && !currentPrimary.getId().equals(resumeId)) {
	        currentPrimary.setPrimaryResume(false);
	    }

	    resume.setPrimaryResume(true);

	    return new ResumeResponse(
	            resume.getId(),
	            resume.getTitle(),
	            resume.getOriginalFileName(),
	            resume.getContentType(),
	            resume.getFileSize(),
	            resume.isPrimaryResume(),
	            "/api/v1/resumes/" + resume.getId() + "/file",
	            resume.getCreatedAt(),
	            resume.getUpdatedAt()
	    );
	}

	@Override
	@Transactional
	public void deleteResume(User user, Long resumeId) {

	    Candidate candidate = getCandidate(user);

	    Resume resume = resumeRepository
	            .findByIdAndCandidateId(resumeId, candidate.getId())
	            .orElseThrow(() ->
	                    new ResourceNotFoundException(
	                            "Resume not found with id: " + resumeId
	                    ));

	    if (applicationRepository.existsByResumeId(resumeId)) {
	        throw new BusinessException("Cannot delete a resume that is attached to existing job applications");
	    }

	    String fileKey = resume.getFileKey();
	    resumeRepository.delete(resume);
	    fileStorageService.delete(fileKey);
	}
}
