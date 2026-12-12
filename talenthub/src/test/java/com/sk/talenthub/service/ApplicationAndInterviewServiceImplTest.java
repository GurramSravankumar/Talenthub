package com.sk.talenthub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sk.talenthub.application.dto.ApplicationResponse;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.InterviewResponse;
import com.sk.talenthub.application.dto.ScheduleInterviewRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.application.dto.UpdateInterviewRequest;
import com.sk.talenthub.application.entity.Application;
import com.sk.talenthub.application.entity.ApplicationStageHistory;
import com.sk.talenthub.application.entity.Interview;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.enums.InterviewStatus;
import com.sk.talenthub.application.enums.InterviewType;
import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.application.repository.ApplicationStageHistoryRepository;
import com.sk.talenthub.application.repository.InterviewRepository;
import com.sk.talenthub.application.service.ApplicationServiceImpl;
import com.sk.talenthub.application.service.InterviewServiceImpl;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;

@ExtendWith(MockitoExtension.class)
class ApplicationAndInterviewServiceImplTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationStageHistoryRepository stageHistoryRepository;
    @Mock private CandidateRepository candidateRepository;
    @Mock private JobRepositroy jobRepository;
    @Mock private ResumeRepository resumeRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private InterviewRepository interviewRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private NotificationService notificationService;

    @InjectMocks private ApplicationServiceImpl applicationService;
    @InjectMocks private InterviewServiceImpl interviewService;

    private User candidateUser;
    private User hrUser;
    private Candidate candidate;
    private Company company;
    private Recruiter recruiter;
    private Job job;
    private Resume resume;

    @BeforeEach
    void setUp() {
        candidateUser = User.builder().id(1L).email("sravan@gmail.com").role(Role.CANDIDATE).build();
        hrUser = User.builder().id(2L).email("hr@acme.com").role(Role.HR).build();

        Profile profile = Profile.builder().id(1L).firstName("Sravan").lastName("Kumar").build();
        candidate = Candidate.builder().id(10L).user(candidateUser).profile(profile).build();

        company = new Company();
        company.setId(20L);
        company.setName("Acme Corp");

        recruiter = new Recruiter();
        recruiter.setId(30L);
        recruiter.setUser(hrUser);
        recruiter.setCompany(company);
        recruiter.setApproved(true);

        job = new Job();
        job.setId(40L);
        job.setCompany(company);
        job.setRecruiter(recruiter);
        job.setTitle("Backend Java Engineer");
        job.setActive(true);
        job.setApplicationDeadline(LocalDate.now().plusDays(10));

        resume = new Resume();
        resume.setId(50L);
        resume.setCandidate(candidate);
        resume.setTitle("Backend Resume");
        resume.setPrimaryResume(true);
    }

    @Test
    void applyToJobShouldCreateApplicationAndInitialStageHistory() {
        ApplyJobRequest request = new ApplyJobRequest();
        request.setJobId(40L);
        request.setResumeId(50L);
        request.setCoverLetter("Passionate Java developer");

        when(candidateRepository.findByUser(candidateUser)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(40L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByCandidateIdAndJobId(10L, 40L)).thenReturn(false);
        when(resumeRepository.findByIdAndCandidateId(50L, 10L)).thenReturn(Optional.of(resume));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application a = inv.getArgument(0);
            a.setId(60L);
            return a;
        });

        ApplicationResponse response = applicationService.applyToJob(candidateUser, request);
        assertThat(response.getApplicationId()).isEqualTo(60L);
        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPLIED);

        verify(stageHistoryRepository).save(any(ApplicationStageHistory.class));
        verify(notificationService).create(eq(hrUser), eq("New Job Application"), any(), eq(NotificationType.APPLICATION_RECEIVED));
    }

    @Test
    void applyToJobTwiceShouldThrowBusinessException() {
        ApplyJobRequest request = new ApplyJobRequest();
        request.setJobId(40L);

        when(candidateRepository.findByUser(candidateUser)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(40L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByCandidateIdAndJobId(10L, 40L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.applyToJob(candidateUser, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already applied");
    }

    @Test
    void updateStageShouldClosePreviousStageAndRecordNewStage() {
        Application application = new Application();
        application.setId(60L);
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);
        application.setStatus(ApplicationStatus.APPLIED);

        ApplicationStageHistory openStage = new ApplicationStageHistory();
        openStage.setId(1L);
        openStage.setApplication(application);
        openStage.setStage(ApplicationStatus.APPLIED);

        UpdateApplicationStageRequest stageReq = new UpdateApplicationStageRequest();
        stageReq.setStatus(ApplicationStatus.SCREENING);
        stageReq.setComment("Strong Spring Boot skills");

        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(60L)).thenReturn(Optional.of(application));
        when(stageHistoryRepository.findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(60L))
                .thenReturn(Optional.of(openStage));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse response = applicationService.updateApplicationStage(hrUser, 60L, stageReq);

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.SCREENING);
        assertThat(openStage.getCompletedAt()).isNotNull();
        verify(auditLogService).log(eq(hrUser), eq(AuditAction.APPLICATION_STATUS_CHANGED), eq("Application"), eq(60L), any());
    }

    @Test
    void scheduleRescheduleAndCompleteInterviewShouldTransitionStageAndNotify() {
        Application application = new Application();
        application.setId(60L);
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);
        application.setStatus(ApplicationStatus.SCREENING);

        ScheduleInterviewRequest scheduleReq = new ScheduleInterviewRequest();
        scheduleReq.setApplicationId(60L);
        scheduleReq.setType(InterviewType.TECHNICAL);
        scheduleReq.setScheduledAt(LocalDateTime.now().plusDays(3));
        scheduleReq.setMeetingLink("https://meet.google.com/tech-round");

        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(60L)).thenReturn(Optional.of(application));
        when(interviewRepository.save(any(Interview.class))).thenAnswer(inv -> {
            Interview i = inv.getArgument(0);
            i.setId(70L);
            return i;
        });

        InterviewResponse scheduled = interviewService.scheduleInterview(hrUser, scheduleReq);
        assertThat(scheduled.getInterviewId()).isEqualTo(70L);
        assertThat(scheduled.getStatus()).isEqualTo(InterviewStatus.SCHEDULED);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.INTERVIEW);

        // Reschedule
        Interview existing = new Interview();
        existing.setId(70L);
        existing.setApplication(application);
        existing.setRecruiter(recruiter);
        existing.setType(InterviewType.TECHNICAL);
        existing.setStatus(InterviewStatus.SCHEDULED);
        existing.setScheduledAt(LocalDateTime.now().plusDays(3));

        when(interviewRepository.findById(70L)).thenReturn(Optional.of(existing));

        UpdateInterviewRequest updateReq = new UpdateInterviewRequest();
        updateReq.setScheduledAt(LocalDateTime.now().plusDays(5));
        InterviewResponse rescheduled = interviewService.rescheduleInterview(hrUser, 70L, updateReq);
        assertThat(rescheduled.getStatus()).isEqualTo(InterviewStatus.RESCHEDULED);

        // Complete
        InterviewResponse completed = interviewService.completeInterview(hrUser, 70L, "Great Java & caching answers");
        assertThat(completed.getStatus()).isEqualTo(InterviewStatus.COMPLETED);
        assertThat(completed.getFeedback()).isEqualTo("Great Java & caching answers");

        when(interviewRepository.findByApplicationIdOrderByScheduledAtAsc(60L)).thenReturn(List.of(existing));
        assertThat(interviewService.getInterviewsByApplication(candidateUser, 60L)).hasSize(1);
    }
}
