package com.sk.talenthub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.auth.dto.LoginRequest;
import com.sk.talenthub.auth.dto.LoginResponse;
import com.sk.talenthub.auth.dto.RegisterRequest;
import com.sk.talenthub.auth.service.AuthServiceImpl;
import com.sk.talenthub.auth.service.JwtService;
import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.company.dto.JobResponse;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.company.service.JobServiceImpl;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthAndJobServiceImplTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @InjectMocks private AuthServiceImpl authService;

    @Mock private JobRepositroy jobRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private AuditLogService auditLogService;
    @InjectMocks private JobServiceImpl jobService;

    @Test
    void registerShouldSaveCandidateAndRejectDuplicateOrAdminRole() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("new@talenthub.com");
        request.setPassword("Strong@123");

        when(userRepository.findByEmail("new@talenthub.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Strong@123")).thenReturn("hashed");

        String msg = authService.register(request);
        assertThat(msg).isEqualTo("User registered successfully");
        verify(userRepository).save(any(User.class));

        RegisterRequest adminRequest = new RegisterRequest();
        adminRequest.setEmail("admin2@talenthub.com");
        adminRequest.setPassword("Strong@123");
        adminRequest.setRole(Role.ADMIN);
        when(userRepository.findByEmail("admin2@talenthub.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> authService.register(adminRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Admin role");
    }

    @Test
    void loginShouldAuthenticateAndReturnJwt() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("user@talenthub.com");
        loginRequest.setPassword("Strong@123");

        User user = User.builder().id(1L).email("user@talenthub.com").password("hashed").role(Role.CANDIDATE).enabled(true).build();
        when(userRepository.findByEmail("user@talenthub.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(loginRequest);
        assertThat(response.getAccessToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getRole()).isEqualTo(Role.CANDIDATE);
    }

    @Test
    void jobCrudShouldWorkForApprovedRecruiterAndRejectPendingRecruiter() {
        User hrUser = User.builder().id(10L).email("hr@acme.com").role(Role.HR).enabled(true).build();
        Company company = new Company();
        company.setId(5L);
        company.setName("Acme");
        company.setStatus(CompanyStatus.ACTIVE);

        Recruiter recruiter = new Recruiter();
        recruiter.setId(20L);
        recruiter.setUser(hrUser);
        recruiter.setCompany(company);
        recruiter.setApproved(true);

        JobRequest jobReq = new JobRequest();
        jobReq.setTitle("Spring Boot Developer");
        jobReq.setDescription("Build REST APIs and Hibernate L2 caching");
        jobReq.setLocation("Bengaluru");
        jobReq.setEmploymentType("FULL_TIME");
        jobReq.setExperienceRequired("1-3 years");
        jobReq.setApplicationDeadline(LocalDate.now().plusDays(15));

        when(recruiterRepository.findByUserId(10L)).thenReturn(Optional.of(recruiter));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job j = inv.getArgument(0);
            j.setId(100L);
            return j;
        });

        JobResponse created = jobService.createJob(hrUser, jobReq);
        assertThat(created.getJobId()).isEqualTo(100L);
        assertThat(created.getTitle()).isEqualTo("Spring Boot Developer");
        verify(auditLogService).log(hrUser, AuditAction.JOB_CREATED, "Job", 100L, "Job created: Spring Boot Developer");

        // Search
        Job savedJob = new Job();
        savedJob.setId(100L);
        savedJob.setCompany(company);
        savedJob.setRecruiter(recruiter);
        savedJob.setTitle("Spring Boot Developer");
        savedJob.setDescription("Build REST APIs");
        savedJob.setLocation("Bengaluru");
        savedJob.setEmploymentType("FULL_TIME");
        savedJob.setExperienceRequired("1-3 years");
        savedJob.setApplicationDeadline(LocalDate.now().plusDays(15));
        savedJob.setActive(true);
        when(jobRepository.searchActiveJobs("Spring")).thenReturn(List.of(savedJob));
        assertThat(jobService.searchJobs("Spring")).hasSize(1);

        // Unapproved recruiter rejected
        recruiter.setApproved(false);
        assertThatThrownBy(() -> jobService.createJob(hrUser, jobReq))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("pending approval");
    }
}
