package com.sk.talenthub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.candidate.service.CandidateServiceImpl;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.dto.CompanyRequestResponse;
import com.sk.talenthub.company.dto.CreateCompanyRequest;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.entity.CompanyRequest;
import com.sk.talenthub.company.enums.CompanyRequestStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.company.repository.CompanyRequestRepository;
import com.sk.talenthub.company.service.CompanyRequestServiceImpl;
import com.sk.talenthub.experience.dto.ExperienceRequest;
import com.sk.talenthub.experience.entity.Experience;
import com.sk.talenthub.experience.repository.ExperienceRepository;
import com.sk.talenthub.experience.serivce.ExperienceServiceImpl;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.profile.dto.ProfileRequest;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.repository.SkillRepository;
import com.sk.talenthub.skill.service.SkillServiceImpl;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CandidateProfileServicesTest {

    @Mock private CandidateRepository candidateRepository;
    @InjectMocks private CandidateServiceImpl candidateService;

    @Mock private ExperienceRepository experienceRepository;
    @InjectMocks private ExperienceServiceImpl experienceService;

    @Mock private SkillRepository skillRepository;
    @InjectMocks private SkillServiceImpl skillService;

    @Mock private CompanyRequestRepository companyRequestRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private NotificationService notificationService;
    @InjectMocks private CompanyRequestServiceImpl companyRequestService;

    @Test
    void saveMyCandidateShouldCreateCandidateAndProfile() {
        User user = User.builder().id(1L).email("sravan@gmail.com").role(Role.CANDIDATE).build();
        ProfileRequest request = new ProfileRequest();
        request.setFirstName("Sravan");
        request.setLastName("Kumar");
        request.setPhoneNumber("9398543230");
        request.setHeadline("Java Backend Developer");
        request.setSummary("B.Tech graduate skilled in Spring Boot");

        when(candidateRepository.findByUser(user)).thenReturn(Optional.empty());
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> {
            Candidate c = inv.getArgument(0);
            c.setId(5L);
            return c;
        });

        Candidate saved = candidateService.saveMyCandidate(user, request);
        assertThat(saved.getId()).isEqualTo(5L);
        assertThat(saved.getProfile().getFirstName()).isEqualTo("Sravan");
        assertThat(saved.getProfile().getHeadline()).isEqualTo("Java Backend Developer");
    }

    @Test
    void experienceShouldValidateDates() {
        User user = User.builder().id(1L).email("sravan@gmail.com").build();
        Candidate candidate = Candidate.builder().id(5L).user(user).build();
        when(candidateRepository.findByUser(user)).thenReturn(Optional.of(candidate));

        ExperienceRequest invalid = new ExperienceRequest();
        invalid.setCompanyName("Acme");
        invalid.setJobTitle("Intern");
        invalid.setEmploymentType("INTERNSHIP");
        invalid.setStartDate(LocalDate.of(2026, 1, 1));
        invalid.setCurrent(true);
        invalid.setEndDate(LocalDate.of(2026, 6, 1));

        assertThatThrownBy(() -> experienceService.createExperience(invalid, user))
                .isInstanceOf(BusinessException.class);

        ExperienceRequest valid = new ExperienceRequest();
        valid.setCompanyName("Zetheta");
        valid.setJobTitle("Backend Intern");
        valid.setEmploymentType("INTERNSHIP");
        valid.setStartDate(LocalDate.of(2025, 1, 1));
        valid.setEndDate(LocalDate.of(2025, 6, 1));
        valid.setCurrent(false);

        when(experienceRepository.save(any(Experience.class))).thenAnswer(inv -> inv.getArgument(0));
        Experience saved = experienceService.createExperience(valid, user);
        assertThat(saved.getCompanyName()).isEqualTo("Zetheta");
    }

    @Test
    void skillServiceShouldCreateAndAttachSkill() {
        User user = User.builder().id(1L).email("sravan@gmail.com").build();
        Candidate candidate = Candidate.builder().id(5L).user(user).build();
        Skill skill = Skill.builder().id(10L).name("Java").build();

        when(skillRepository.findByName("Java")).thenReturn(Optional.empty());
        when(skillRepository.save(any(Skill.class))).thenReturn(skill);
        Skill created = skillService.createSkill("  Java  ");
        assertThat(created.getName()).isEqualTo("Java");

        when(candidateRepository.findByUser(user)).thenReturn(Optional.of(candidate));
        when(skillRepository.findById(10L)).thenReturn(Optional.of(skill));
        skillService.addSkillToMyProfile(user, 10L);
        assertThat(candidate.getSkills()).contains(skill);
        verify(candidateRepository).save(candidate);
    }

    @Test
    void companyRequestApprovalShouldCreateCompanyAndPromoteOwnerToRecruiter() {
        User owner = User.builder().id(2L).email("founder@tech.com").role(Role.CANDIDATE).build();
        User admin = User.builder().id(99L).email("admin@talenthub.com").role(Role.ADMIN).build();

        CreateCompanyRequest createReq = new CreateCompanyRequest();
        createReq.setCompanyName("TechNova");
        createReq.setIndustry("Software");

        when(companyRepository.existsByNameIgnoreCase("TechNova")).thenReturn(false);
        when(companyRequestRepository.save(any(CompanyRequest.class))).thenAnswer(inv -> {
            CompanyRequest cr = inv.getArgument(0);
            if (cr.getId() == null) cr.setId(1L);
            return cr;
        });

        CompanyRequestResponse pending = companyRequestService.createRequest(owner, createReq);
        assertThat(pending.getStatus()).isEqualTo(CompanyRequestStatus.PENDING);

        CompanyRequest storedReq = new CompanyRequest();
        storedReq.setId(1L);
        storedReq.setOwner(owner);
        storedReq.setCompanyName("TechNova");
        storedReq.setStatus(CompanyRequestStatus.PENDING);

        when(companyRequestRepository.findById(1L)).thenReturn(Optional.of(storedReq));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company c = inv.getArgument(0);
            c.setId(50L);
            return c;
        });
        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.empty());

        CompanyRequestResponse approved = companyRequestService.approveRequest(admin, 1L);
        assertThat(approved.getStatus()).isEqualTo(CompanyRequestStatus.APPROVED);
        assertThat(owner.getRole()).isEqualTo(Role.HR);
        verify(recruiterRepository).save(any(Recruiter.class));
    }
}
