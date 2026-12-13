package com.sk.talenthub.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.application.dto.InterviewResponse;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateInterviewRequest;
import com.sk.talenthub.application.entity.Application;
import com.sk.talenthub.application.entity.ApplicationStageHistory;
import com.sk.talenthub.application.entity.Interview;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.enums.InterviewStatus;
import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.application.repository.ApplicationStageHistoryRepository;
import com.sk.talenthub.application.repository.InterviewRepository;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationStageHistoryRepository stageHistoryRepository;
    private final RecruiterRepository recruiterRepository;
    private final CandidateRepository candidateRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public InterviewResponse scheduleInterview(User recruiterUser, ScheduleInterviewRequest request) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + request.getApplicationId()));

        if (!application.getJob().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new BusinessException("You are not authorized to schedule an interview for this application");
        }
        if (application.getStatus() == ApplicationStatus.WITHDRAWN
                || application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessException("Cannot schedule interview for a closed application");
        }

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setRecruiter(recruiter);
        interview.setType(request.getType());
        interview.setStatus(InterviewStatus.SCHEDULED);
        interview.setScheduledAt(request.getScheduledAt());
        interview.setMeetingLink(request.getMeetingLink());
        interview.setFeedback(request.getFeedback());

        Interview saved = interviewRepository.save(interview);

        // Move application to INTERVIEW stage if it's in an earlier stage
        if (application.getStatus() == ApplicationStatus.APPLIED
                || application.getStatus() == ApplicationStatus.SCREENING
                || application.getStatus() == ApplicationStatus.RECRUITER_REVIEW) {
            stageHistoryRepository
                    .findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(application.getId())
                    .ifPresent(openStage -> {
                        openStage.setCompletedAt(LocalDateTime.now());
                        stageHistoryRepository.save(openStage);
                    });

            application.setStatus(ApplicationStatus.INTERVIEW);
            applicationRepository.save(application);

            ApplicationStageHistory stage = new ApplicationStageHistory();
            stage.setApplication(application);
            stage.setStage(ApplicationStatus.INTERVIEW);
            stage.setRecruiter(recruiter);
            stage.setComment("Interview scheduled (" + request.getType() + ")");
            stageHistoryRepository.save(stage);
        }

        auditLogService.log(
                recruiterUser,
                AuditAction.INTERVIEW_CREATED,
                "Interview",
                saved.getId(),
                "Scheduled " + saved.getType() + " interview for application " + application.getId()
        );

        notificationService.create(
                application.getCandidate().getUser(),
                "Interview Scheduled",
                "Your " + saved.getType() + " interview for " + application.getJob().getTitle()
                        + " is scheduled at " + saved.getScheduledAt(),
                NotificationType.INTERVIEW_SCHEDULED
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public InterviewResponse rescheduleInterview(User recruiterUser, Long interviewId, UpdateInterviewRequest request) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (interview.getStatus() == InterviewStatus.CANCELLED
                || interview.getStatus() == InterviewStatus.COMPLETED) {
            throw new BusinessException("Cannot reschedule a completed or cancelled interview");
        }

        if (request.getType() != null) {
            interview.setType(request.getType());
        }
        if (request.getScheduledAt() != null) {
            interview.setScheduledAt(request.getScheduledAt());
        }
        if (request.getMeetingLink() != null) {
            interview.setMeetingLink(request.getMeetingLink());
        }
        if (request.getFeedback() != null) {
            interview.setFeedback(request.getFeedback());
        }
        interview.setStatus(InterviewStatus.RESCHEDULED);

        Interview updated = interviewRepository.save(interview);

        auditLogService.log(
                recruiterUser,
                AuditAction.INTERVIEW_UPDATED,
                "Interview",
                updated.getId(),
                "Rescheduled interview to " + updated.getScheduledAt()
        );

        notificationService.create(
                updated.getApplication().getCandidate().getUser(),
                "Interview Rescheduled",
                "Your interview for " + updated.getApplication().getJob().getTitle()
                        + " was rescheduled to " + updated.getScheduledAt(),
                NotificationType.INTERVIEW_RESCHEDULED
        );

        return toResponse(updated);
    }

    @Override
    @Transactional
    public InterviewResponse completeInterview(User recruiterUser, Long interviewId, String feedback) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (interview.getStatus() == InterviewStatus.CANCELLED) {
            throw new BusinessException("Cannot complete a cancelled interview");
        }

        interview.setStatus(InterviewStatus.COMPLETED);
        if (feedback != null && !feedback.isBlank()) {
            interview.setFeedback(feedback);
        }

        Interview updated = interviewRepository.save(interview);

        auditLogService.log(
                recruiterUser,
                AuditAction.INTERVIEW_UPDATED,
                "Interview",
                updated.getId(),
                "Interview marked as completed"
        );

        return toResponse(updated);
    }

    @Override
    @Transactional
    public InterviewResponse cancelInterview(User recruiterUser, Long interviewId, String reason) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (interview.getStatus() == InterviewStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed interview");
        }

        interview.setStatus(InterviewStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            interview.setFeedback("Cancelled: " + reason);
        }

        Interview updated = interviewRepository.save(interview);

        auditLogService.log(
                recruiterUser,
                AuditAction.INTERVIEW_UPDATED,
                "Interview",
                updated.getId(),
                "Interview cancelled: " + reason
        );

        notificationService.create(
                updated.getApplication().getCandidate().getUser(),
                "Interview Cancelled",
                "Your interview for " + updated.getApplication().getJob().getTitle() + " was cancelled.",
                NotificationType.INTERVIEW_CANCELLED
        );

        return toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewResponse getInterviewById(User user, Long interviewId) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + interviewId));
        validateInterviewAccess(user, interview);
        return toResponse(interview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByApplication(User user, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        boolean isCandidate = application.getCandidate().getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isCandidate && !isAdmin) {
            Recruiter recruiter = getApprovedRecruiter(user);
            if (!recruiter.getCompany().getId().equals(application.getJob().getCompany().getId())) {
                throw new BusinessException("You are not authorized to view interviews for this application");
            }
        }

        return interviewRepository.findByApplicationIdOrderByScheduledAtAsc(applicationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getRecruiterInterviews(User recruiterUser) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        if (recruiterUser.getRole() == Role.MANAGER
                || recruiterUser.getRole() == Role.CEO
                || recruiterUser.getRole() == Role.ADMIN) {
            return interviewRepository.findByApplicationJobCompanyIdOrderByScheduledAtAsc(recruiter.getCompany().getId())
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }
        return interviewRepository.findByRecruiterIdOrderByScheduledAtAsc(recruiter.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getCandidateInterviews(User candidateUser) {
        Candidate candidate = candidateRepository.findByUser(candidateUser)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user: " + candidateUser.getEmail()));
        return interviewRepository.findByApplicationCandidateIdOrderByScheduledAtAsc(candidate.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateInterviewAccess(User user, Interview interview) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (interview.getApplication().getCandidate().getUser().getId().equals(user.getId())) {
            return;
        }
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId()).orElse(null);
        if (recruiter != null && recruiter.isApproved()
                && recruiter.getCompany().getId().equals(interview.getApplication().getJob().getCompany().getId())) {
            return;
        }
        throw new BusinessException("You are not authorized to access this interview");
    }

    private Interview findOwnedInterview(Long interviewId, Recruiter recruiter) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + interviewId));
        if (!interview.getApplication().getJob().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new BusinessException("You are not authorized to manage this interview");
        }
        return interview;
    }

    private Recruiter getApprovedRecruiter(User user) {
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user: " + user.getEmail()));
        if (!recruiter.isApproved()) {
            throw new BusinessException("Recruiter account is pending approval");
        }
        return recruiter;
    }

    private InterviewResponse toResponse(Interview interview) {
        String candidateName = interview.getApplication().getCandidate().getProfile().getFirstName()
                + " " + interview.getApplication().getCandidate().getProfile().getLastName();
        return new InterviewResponse(
                interview.getId(),
                interview.getApplication().getId(),
                interview.getApplication().getJob().getTitle(),
                candidateName,
                interview.getRecruiter().getId(),
                interview.getRecruiter().getUser().getEmail(),
                interview.getType(),
                interview.getStatus(),
                interview.getScheduledAt(),
                interview.getMeetingLink(),
                interview.getFeedback(),
                interview.getCreatedAt(),
                interview.getUpdatedAt()
        );
    }
}
