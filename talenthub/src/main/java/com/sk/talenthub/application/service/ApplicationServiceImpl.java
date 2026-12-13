package com.sk.talenthub.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.application.dto.ApplicationResponse;
import com.sk.talenthub.application.dto.ApplicationStageHistoryResponse;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.application.entity.Application;
import com.sk.talenthub.application.entity.ApplicationStageHistory;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.application.repository.ApplicationStageHistoryRepository;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStageHistoryRepository stageHistoryRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepositroy jobRepository;
    private final ResumeRepository resumeRepository;
    private final RecruiterRepository recruiterRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ApplicationResponse applyToJob(User candidateUser, ApplyJobRequest request) {
        Candidate candidate = getCandidate(candidateUser);

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.getJobId()));

        if (!job.isActive()) {
            throw new BusinessException("Cannot apply to an inactive job");
        }
        if (job.getCompany() != null && job.getCompany().getStatus() == CompanyStatus.BLOCKED) {
            throw new BusinessException("Cannot apply to a job from an inactive or blocked company");
        }
        if (job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new BusinessException("Application deadline has passed for this job");
        }
        if (applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), job.getId())) {
            throw new BusinessException("You have already applied to this job");
        }

        Resume resume = resolveResume(candidate, request.getResumeId());

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus(ApplicationStatus.APPLIED);

        Application saved = applicationRepository.save(application);

        ApplicationStageHistory initialStage = new ApplicationStageHistory();
        initialStage.setApplication(saved);
        initialStage.setStage(ApplicationStatus.APPLIED);
        initialStage.setComment("Application submitted by candidate");
        stageHistoryRepository.save(initialStage);

        auditLogService.log(
                candidateUser,
                AuditAction.APPLICATION_SUBMITTED,
                "Application",
                saved.getId(),
                "Applied to job: " + job.getTitle()
        );

        if (job.getRecruiter() != null) {
            notificationService.create(
                    job.getRecruiter().getUser(),
                    "New Job Application",
                    candidate.getProfile().getFirstName() + " applied for " + job.getTitle(),
                    NotificationType.APPLICATION_RECEIVED
            );
        }

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(User candidateUser) {
        Candidate candidate = getCandidate(candidateUser);
        return applicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidate.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(User user, Long applicationId) {
        Application application = findApplicationWithAccessCheck(user, applicationId);
        return toResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForJob(User recruiterUser, Long jobId) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (!job.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new BusinessException("You are not authorized to view applications for this job");
        }

        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ApplicationResponse updateApplicationStage(
            User recruiterUser,
            Long applicationId,
            UpdateApplicationStageRequest request) {

        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (!application.getJob().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new BusinessException("You are not authorized to update this application");
        }

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BusinessException("Cannot update a withdrawn application");
        }

        stageHistoryRepository
                .findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(applicationId)
                .ifPresent(openStage -> {
                    openStage.setCompletedAt(LocalDateTime.now());
                    stageHistoryRepository.save(openStage);
                });

        application.setStatus(request.getStatus());
        Application updated = applicationRepository.save(application);

        ApplicationStageHistory newStage = new ApplicationStageHistory();
        newStage.setApplication(updated);
        newStage.setStage(request.getStatus());
        newStage.setRecruiter(recruiter);
        newStage.setComment(request.getComment());
        stageHistoryRepository.save(newStage);

        auditLogService.log(
                recruiterUser,
                AuditAction.APPLICATION_STATUS_CHANGED,
                "Application",
                updated.getId(),
                "Application moved to stage: " + request.getStatus()
        );

        notificationService.create(
                updated.getCandidate().getUser(),
                "Application Stage Updated",
                "Your application for " + updated.getJob().getTitle() + " moved to " + request.getStatus(),
                NotificationType.APPLICATION_STATUS_CHANGED
        );

        return toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationStageHistoryResponse> getStageHistory(User user, Long applicationId) {
        findApplicationWithAccessCheck(user, applicationId);
        return stageHistoryRepository.findByApplicationIdOrderByStartedAtAsc(applicationId)
                .stream()
                .map(this::toStageResponse)
                .toList();
    }

    @Override
    @Transactional
    public ApplicationResponse withdrawApplication(User candidateUser, Long applicationId) {
        Candidate candidate = getCandidate(candidateUser);
        Application application = applicationRepository.findByIdAndCandidateId(applicationId, candidate.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BusinessException("Application is already withdrawn");
        }
        if (application.getStatus() == ApplicationStatus.HIRED) {
            throw new BusinessException("Cannot withdraw a hired application");
        }

        stageHistoryRepository
                .findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(applicationId)
                .ifPresent(openStage -> {
                    openStage.setCompletedAt(LocalDateTime.now());
                    stageHistoryRepository.save(openStage);
                });

        application.setStatus(ApplicationStatus.WITHDRAWN);
        Application updated = applicationRepository.save(application);

        ApplicationStageHistory withdrawnStage = new ApplicationStageHistory();
        withdrawnStage.setApplication(updated);
        withdrawnStage.setStage(ApplicationStatus.WITHDRAWN);
        withdrawnStage.setComment("Withdrawn by candidate");
        withdrawnStage.setCompletedAt(LocalDateTime.now());
        stageHistoryRepository.save(withdrawnStage);

        auditLogService.log(
                candidateUser,
                AuditAction.APPLICATION_STATUS_CHANGED,
                "Application",
                updated.getId(),
                "Application withdrawn by candidate"
        );

        if (updated.getJob().getRecruiter() != null) {
            notificationService.create(
                    updated.getJob().getRecruiter().getUser(),
                    "Application Withdrawn",
                    candidate.getProfile().getFirstName() + " withdrew application for " + updated.getJob().getTitle(),
                    NotificationType.APPLICATION_WITHDRAWN
            );
        }

        return toResponse(updated);
    }

    private Resume resolveResume(Candidate candidate, Long resumeId) {
        if (resumeId != null) {
            return resumeRepository.findByIdAndCandidateId(resumeId, candidate.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));
        }
        return resumeRepository.findByCandidateIdAndPrimaryResumeTrue(candidate.getId())
                .orElseThrow(() -> new BusinessException("Please upload a primary resume or specify resumeId"));
    }

    private Application findApplicationWithAccessCheck(User user, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (user.getRole() == Role.ADMIN) {
            return application;
        }
        if (application.getCandidate().getUser().getId().equals(user.getId())) {
            return application;
        }
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId()).orElse(null);
        if (recruiter != null && recruiter.isApproved()
                && recruiter.getCompany().getId().equals(application.getJob().getCompany().getId())) {
            return application;
        }
        throw new BusinessException("You are not authorized to view this application");
    }

    private Candidate getCandidate(User user) {
        return candidateRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user: " + user.getEmail()));
    }

    private Recruiter getApprovedRecruiter(User user) {
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user: " + user.getEmail()));
        if (!recruiter.isApproved()) {
            throw new BusinessException("Recruiter account is pending approval");
        }
        return recruiter;
    }

    private ApplicationResponse toResponse(Application application) {
        String candidateName = application.getCandidate().getProfile().getFirstName()
                + " " + application.getCandidate().getProfile().getLastName();
        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany().getName(),
                application.getCandidate().getId(),
                candidateName,
                application.getCandidate().getUser().getEmail(),
                application.getResume().getId(),
                application.getResume().getTitle(),
                application.getStatus(),
                application.getCoverLetter(),
                application.getAppliedAt(),
                application.getUpdatedAt()
        );
    }

    private ApplicationStageHistoryResponse toStageResponse(ApplicationStageHistory history) {
        return new ApplicationStageHistoryResponse(
                history.getId(),
                history.getStage(),
                history.getRecruiter() != null ? history.getRecruiter().getId() : null,
                history.getRecruiter() != null ? history.getRecruiter().getUser().getEmail() : null,
                history.getStartedAt(),
                history.getCompletedAt(),
                history.getComment()
        );
    }
}
