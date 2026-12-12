package com.sk.talenthub.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.sk.talenthub.application.entity.Application;
import com.sk.talenthub.application.entity.ApplicationStageHistory;
import com.sk.talenthub.application.entity.Interview;
import com.sk.talenthub.application.enums.ApplicationStatus;
import com.sk.talenthub.application.enums.InterviewStatus;
import com.sk.talenthub.application.enums.InterviewType;
import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.application.repository.ApplicationStageHistoryRepository;
import com.sk.talenthub.application.repository.InterviewRepository;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

@DataJpaTest
class JobAndApplicationRepositoryTest {

    @Autowired private UserRepository userRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private RecruiterRepository recruiterRepository;
    @Autowired private JobRepositroy jobRepository;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private ApplicationStageHistoryRepository stageHistoryRepository;
    @Autowired private InterviewRepository interviewRepository;

    @Test
    void shouldQueryJobsApplicationsStageHistoryAndInterviews() {
        User hrUser = userRepository.save(User.builder()
                .email("hr@acme.com").password("Pass@123").role(Role.HR).enabled(true).build());
        User candidateUser = userRepository.save(User.builder()
                .email("dev@gmail.com").password("Pass@123").role(Role.CANDIDATE).enabled(true).build());

        Company company = new Company();
        company.setName("Acme Tech");
        company.setStatus(CompanyStatus.ACTIVE);
        company = companyRepository.save(company);

        Recruiter recruiter = new Recruiter();
        recruiter.setUser(hrUser);
        recruiter.setCompany(company);
        recruiter.setApproved(true);
        recruiter = recruiterRepository.save(recruiter);

        Job job = new Job();
        job.setCompany(company);
        job.setRecruiter(recruiter);
        job.setTitle("Java Backend Engineer");
        job.setDescription("Spring Boot, Hibernate, MySQL, REST APIs");
        job.setLocation("Bengaluru");
        job.setEmploymentType("FULL_TIME");
        job.setExperienceRequired("0-2 Years");
        job.setApplicationDeadline(LocalDate.now().plusDays(30));
        job.setActive(true);
        job = jobRepository.save(job);

        Profile profile = Profile.builder()
                .firstName("Sravan").lastName("Kumar").phoneNumber("9398543230")
                .headline("Java Developer").summary("Spring Boot developer").build();
        Candidate candidate = candidateRepository.save(Candidate.builder()
                .user(candidateUser).profile(profile).build());

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setTitle("Primary Resume");
        resume.setFileKey("resumes/1/resume.pdf");
        resume.setOriginalFileName("sravan.pdf");
        resume.setContentType("application/pdf");
        resume.setFileSize(2048L);
        resume.setPrimaryResume(true);
        resume = resumeRepository.save(resume);

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setResume(resume);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setCoverLetter("Excited to apply");
        application = applicationRepository.save(application);

        ApplicationStageHistory stage = new ApplicationStageHistory();
        stage.setApplication(application);
        stage.setStage(ApplicationStatus.APPLIED);
        stage.setRecruiter(recruiter);
        stage.setComment("Initial application");
        stageHistoryRepository.save(stage);

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setRecruiter(recruiter);
        interview.setType(InterviewType.TECHNICAL);
        interview.setStatus(InterviewStatus.SCHEDULED);
        interview.setScheduledAt(LocalDateTime.now().plusDays(2));
        interview.setMeetingLink("https://meet.google.com/abc-defg-hij");
        interviewRepository.save(interview);

        assertThat(companyRepository.existsByNameIgnoreCase("acme tech")).isTrue();
        assertThat(jobRepository.searchActiveJobs("Spring Boot")).hasSize(1);
        assertThat(applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), job.getId())).isTrue();
        assertThat(applicationRepository.findByJobIdOrderByAppliedAtDesc(job.getId())).hasSize(1);

        List<ApplicationStageHistory> history =
                stageHistoryRepository.findByApplicationIdOrderByStartedAtAsc(application.getId());
        assertThat(history).hasSize(1);
        assertThat(stageHistoryRepository
                .findFirstByApplicationIdAndCompletedAtIsNullOrderByStartedAtDesc(application.getId()))
                .isPresent();

        assertThat(interviewRepository.findByRecruiterIdOrderByScheduledAtAsc(recruiter.getId())).hasSize(1);
        assertThat(interviewRepository.findByApplicationCandidateIdOrderByScheduledAtAsc(candidate.getId())).hasSize(1);
    }
}
