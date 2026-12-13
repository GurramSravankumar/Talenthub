package com.sk.talenthub.common.config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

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
import com.sk.talenthub.company.entity.CompanyRequest;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.enums.CompanyRequestStatus;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.company.repository.CompanyRequestRepository;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.education.Repository.CertificationRepository;
import com.sk.talenthub.education.Repository.EducationRepository;
import com.sk.talenthub.education.entity.Certification;
import com.sk.talenthub.education.entity.Education;
import com.sk.talenthub.experience.entity.Experience;
import com.sk.talenthub.experience.entity.Resume;
import com.sk.talenthub.experience.repository.ExperienceRepository;
import com.sk.talenthub.experience.repository.ResumeRepository;
import com.sk.talenthub.experience.serivce.FileStorageService;
import com.sk.talenthub.notification.entity.Notification;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.repository.NotificationRepository;
import com.sk.talenthub.profile.entity.Address;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.profile.enums.AddressType;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.skill.entity.Project;
import com.sk.talenthub.skill.entity.Skill;
import com.sk.talenthub.skill.repository.ProjectRepository;
import com.sk.talenthub.skill.repository.SkillRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Application startup data seeder that provisions:
 * 1. Admin Owner: Gurram Sravan Kumar (gurramsravankr@gmail.com)
 * 2. Company: Trisul Pvt. Ltd.
 * 3. Manager: Sahida (sahida@gmail.com) controlling HR & company operations
 * 4. HR: Pavan Kalyan (pavankalyan@gmail.com) with 3 jobs (Java Developer, MERN Stack Developer, Data Analyst)
 * 5. Dummy Candidates with full profiles, PDF resumes, applications, stage history, interviews & alerts
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private static final String OWNER_NAME = "Gurram Sravan Kumar";
    private static final String ADMIN_EMAIL = "gurramsravankr@gmail.com";
    private static final String ADMIN_PASSWORD = "Sravan@9398";

    private static final String COMPANY_NAME = "Trisul Pvt. Ltd.";
    private static final String MANAGER_EMAIL = "sahida@gmail.com";
    private static final String MANAGER_PASSWORD = "sahida@9398";
    private static final String HR_EMAIL = "pavankalyan@gmail.com";
    private static final String HR_PASSWORD = "pavan@9398";

    private final PlatformTransactionManager transactionManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompanyRepository companyRepository;
    private final CompanyRequestRepository companyRequestRepository;
    private final RecruiterRepository recruiterRepository;
    private final JobRepositroy jobRepository;
    private final SkillRepository skillRepository;
    private final CandidateRepository candidateRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final CertificationRepository certificationRepository;
    private final ProjectRepository projectRepository;
    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;
    private final ApplicationRepository applicationRepository;
    private final ApplicationStageHistoryRepository stageHistoryRepository;
    private final InterviewRepository interviewRepository;
    private final NotificationRepository notificationRepository;

    @Override
    public void run(String... args) {
        TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
        txTemplate.executeWithoutResult(status -> seedAll());
    }

    private void seedAll() {
        User admin = ensureUser(ADMIN_EMAIL, ADMIN_PASSWORD, Role.ADMIN);
        log.info("TalentHub Admin Owner ({}) ready: {}", OWNER_NAME, admin.getEmail());

        Company trisul = ensureTrisulCompany();
        User managerUser = ensureUser(MANAGER_EMAIL, MANAGER_PASSWORD, Role.MANAGER);
        User hrUser = ensureUser(HR_EMAIL, HR_PASSWORD, Role.HR);

        ensureCompanyRequestForManager(managerUser, admin, trisul);

        Recruiter sahidaManager = ensureApprovedRecruiter(managerUser, trisul);
        Recruiter pavanHr = ensureApprovedRecruiter(hrUser, trisul);

        Map<String, Skill> skills = ensureSkills(List.of(
                "Java", "Hibernate", "MySQL", "Docker", "REST API",
                "React", "Node.js", "MongoDB", "Express.js", "TypeScript",
                "Python", "SQL", "Power BI"
        ));

        Job javaJob = ensureJob(
                trisul,
                pavanHr,
                "Java Developer",
                "Trisul Pvt. Ltd. is seeking a Java Developer to build scalable backend microservices and REST APIs. "
                        + "Required skills: Java 21, Spring Framework, Hibernate JPA, MySQL, JWT security, Docker, JUnit, and Git.",
                "Bengaluru, India (Hybrid)",
                "Full-time",
                "1-3 years",
                LocalDate.now().plusDays(45)
        );

        Job mernJob = ensureJob(
                trisul,
                pavanHr,
                "MERN Stack Developer",
                "Join Trisul Pvt. Ltd. as a MERN Stack Developer building modern React web apps and Node.js APIs. "
                        + "Required skills: MongoDB, Express.js, React, Node.js, TypeScript, REST APIs, and responsive UI design.",
                "Hyderabad, India (Remote)",
                "Full-time",
                "1-4 years",
                LocalDate.now().plusDays(45)
        );

        Job dataJob = ensureJob(
                trisul,
                pavanHr,
                "Data Analyst",
                "Trisul Pvt. Ltd. is hiring a Data Analyst to transform business datasets into actionable executive dashboards. "
                        + "Required skills: Python, SQL, Power BI, Excel, data modeling, ETL pipelines, and statistical analysis.",
                "Bengaluru, India",
                "Full-time",
                "0-3 years",
                LocalDate.now().plusDays(45)
        );

        // Seed 3 dummy candidates + PDF resumes + applications + interviews
        Candidate aarav = ensureCandidate(
                "aarav.sharma@gmail.com", "Aarav@9398",
                "Aarav", "Sharma", "9876543210",
                "Java & Backend Microservices Developer",
                "Backend engineer experienced in Java 21, Hibernate, MySQL, REST APIs, Docker, and cloud deployments.",
                Set.of(skills.get("Java"), skills.get("Hibernate"), skills.get("MySQL"), skills.get("Docker"), skills.get("REST API")),
                "Aarav Sharma Java Resume",
                "aarav-sharma-java.pdf",
                "Aarav Sharma - Java Backend Developer. Skills: Java, Hibernate, MySQL, REST API, Docker, JUnit, Git. 2 years backend experience building payment APIs.",
                "FinEdge Systems", "Software Engineer", "Full-time", "Bengaluru",
                LocalDate.of(2024, 2, 1), null, true,
                "JNTU Hyderabad", "B.Tech", "Computer Science",
                "Oracle Certified Java Programmer", "Oracle",
                "CloudPay Microservices", "Distributed payment gateway built with Java, Hibernate, MySQL and Docker."
        );

        Candidate priya = ensureCandidate(
                "priya.nair@gmail.com", "Priya@9398",
                "Priya", "Nair", "9876543211",
                "MERN Stack Full-Stack Engineer",
                "Full-stack JavaScript/TypeScript developer skilled in MongoDB, Express.js, React, and Node.js.",
                Set.of(skills.get("React"), skills.get("Node.js"), skills.get("MongoDB"), skills.get("Express.js"), skills.get("TypeScript")),
                "Priya Nair MERN Resume",
                "priya-nair-mern.pdf",
                "Priya Nair - MERN Stack Developer. Skills: React, Node.js, Express.js, MongoDB, TypeScript, REST APIs. Built scalable e-commerce portals.",
                "PixelCraft Studio", "Full Stack Developer", "Full-time", "Hyderabad",
                LocalDate.of(2023, 7, 1), null, true,
                "Anna University", "B.E.", "Information Technology",
                "Meta Front-End Developer", "Coursera",
                "ShopPulse Storefront", "High-traffic e-commerce app powered by MongoDB, Express.js, React and Node.js."
        );

        Candidate rahul = ensureCandidate(
                "rahul.verma@gmail.com", "Rahul@9398",
                "Rahul", "Verma", "9876543212",
                "Data Analyst | Python, SQL & Power BI",
                "Analytical problem-solver skilled in SQL querying, Python Pandas, ETL workflows, and Power BI dashboards.",
                Set.of(skills.get("Python"), skills.get("SQL"), skills.get("Power BI")),
                "Rahul Verma Data Analyst Resume",
                "rahul-verma-data.pdf",
                "Rahul Verma - Data Analyst. Skills: Python, SQL, Power BI, Excel, Statistics, ETL, Data Visualization.",
                "InsightMetrics", "Data Analytics Intern", "Internship", "Remote",
                LocalDate.of(2025, 1, 10), LocalDate.of(2025, 6, 30), false,
                "Delhi University", "B.Sc.", "Data Science",
                "Microsoft Power BI Data Analyst", "Microsoft",
                "Sales Forecast Dashboard", "Interactive executive sales KPI tracker built with Python, SQL and Power BI."
        );

        // Applications & Interviews involving both Pavan Kalyan (HR) and Sahida (Manager)
        Application aaravApp = ensureApplication(
                aarav, javaJob, ApplicationStatus.INTERVIEW,
                "Excited to join Trisul Pvt. Ltd. as a Java Developer. Built high-throughput REST APIs and MySQL services.",
                pavanHr, "Shortlisted by HR Pavan Kalyan and moved to Technical Interview"
        );
        ensureInterview(
                aaravApp, pavanHr, InterviewType.TECHNICAL,
                LocalDateTime.now().plusDays(2).withHour(11).withMinute(0),
                "https://meet.google.com/trisul-java-tech",
                "Technical deep-dive on Java, Hibernate L2 caching, and SQL optimization."
        );

        Application priyaApp = ensureApplication(
                priya, mernJob, ApplicationStatus.RECRUITER_REVIEW,
                "Experienced MERN engineer excited about building React and Node.js products at Trisul Pvt. Ltd.",
                sahidaManager, "Reviewed by Manager Sahida for MERN architecture alignment"
        );
        ensureInterview(
                priyaApp, sahidaManager, InterviewType.MANAGERIAL,
                LocalDateTime.now().plusDays(3).withHour(15).withMinute(30),
                "https://meet.google.com/trisul-mern-mgr",
                "Managerial & system design discussion with Sahida."
        );

        ensureApplication(
                rahul, dataJob, ApplicationStatus.APPLIED,
                "Passionate about transforming raw data into clear Power BI & SQL insights.",
                null, "Application submitted by candidate"
        );

        // Seed initial notifications for Manager Sahida and HR Pavan Kalyan if empty
        ensureNotification(
                managerUser,
                "Trisul Pvt. Ltd. Active",
                "Trisul Pvt. Ltd. is live. You are managing HR Pavan Kalyan and 3 active job postings.",
                NotificationType.SYSTEM
        );
        ensureNotification(
                hrUser,
                "New Applicants Received",
                "Candidates Aarav Sharma, Priya Nair, and Rahul Verma applied to your Trisul Pvt. Ltd. openings.",
                NotificationType.APPLICATION_RECEIVED
        );
    }

    private User ensureUser(String email, String rawPassword, Role role) {
        return userRepository.findByEmail(email).orElseGet(() -> userRepository.save(
                User.builder()
                        .email(email)
                        .password(passwordEncoder.encode(rawPassword))
                        .role(role)
                        .enabled(true)
                        .build()
        ));
    }

    private Company ensureTrisulCompany() {
        return companyRepository.findByNameIgnoreCase(COMPANY_NAME).orElseGet(() -> {
            Company company = new Company();
            company.setName(COMPANY_NAME);
            company.setDescription("Trisul Pvt. Ltd. is a fast-growing technology company specializing in enterprise Java backends, MERN full-stack platforms, and business intelligence analytics.");
            company.setWebsiteUrl("https://trisulpvt.com");
            company.setIndustry("Information Technology & Software Services");
            company.setCompanySize("201-500 employees");
            company.setLogoUrl("https://trisulpvt.com/logo.png");
            company.setStatus(CompanyStatus.ACTIVE);
            return companyRepository.save(company);
        });
    }

    private void ensureCompanyRequestForManager(User managerUser, User admin, Company company) {
        if (companyRequestRepository.findByOwnerIdOrderByCreatedAtDesc(managerUser.getId()).isEmpty()) {
            CompanyRequest req = new CompanyRequest();
            req.setOwner(managerUser);
            req.setCompanyName(company.getName());
            req.setDescription(company.getDescription());
            req.setWebsiteUrl(company.getWebsiteUrl());
            req.setIndustry(company.getIndustry());
            req.setCompanySize(company.getCompanySize());
            req.setLogoUrl(company.getLogoUrl());
            req.setStatus(CompanyRequestStatus.APPROVED);
            req.setReviewedBy(admin);
            req.setReviewedAt(LocalDateTime.now().minusDays(5));
            companyRequestRepository.save(req);
        }
    }

    private Recruiter ensureApprovedRecruiter(User user, Company company) {
        return recruiterRepository.findByUserId(user.getId()).orElseGet(() -> {
            Recruiter recruiter = new Recruiter();
            recruiter.setUser(user);
            recruiter.setCompany(company);
            recruiter.setApproved(true);
            recruiter.setApprovedAt(LocalDateTime.now().minusDays(4));
            return recruiterRepository.save(recruiter);
        });
    }

    private Map<String, Skill> ensureSkills(List<String> names) {
        Map<String, Skill> result = new HashMap<>();
        for (String name : names) {
            Skill skill = skillRepository.findByName(name)
                    .orElseGet(() -> skillRepository.save(Skill.builder().name(name).build()));
            result.put(name, skill);
        }
        return result;
    }

    private Job ensureJob(
            Company company,
            Recruiter postedBy,
            String title,
            String description,
            String location,
            String employmentType,
            String experienceRequired,
            LocalDate deadline
    ) {
        return jobRepository.findByCompanyIdOrderByCreatedAtDesc(company.getId()).stream()
                .filter(j -> j.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElseGet(() -> {
                    Job job = new Job();
                    job.setCompany(company);
                    job.setRecruiter(postedBy);
                    job.setTitle(title);
                    job.setDescription(description);
                    job.setLocation(location);
                    job.setEmploymentType(employmentType);
                    job.setExperienceRequired(experienceRequired);
                    job.setApplicationDeadline(deadline);
                    job.setActive(true);
                    return jobRepository.save(job);
                });
    }

    private Candidate ensureCandidate(
            String email,
            String password,
            String firstName,
            String lastName,
            String phone,
            String headline,
            String summary,
            Set<Skill> skills,
            String resumeTitle,
            String resumeFileName,
            String resumePdfContent,
            String expCompany,
            String expTitle,
            String expType,
            String expLocation,
            LocalDate expStart,
            LocalDate expEnd,
            boolean expCurrent,
            String schoolName,
            String degree,
            String fieldOfStudy,
            String certName,
            String certOrg,
            String projectTitle,
            String projectDesc
    ) {
        User user = ensureUser(email, password, Role.CANDIDATE);
        return candidateRepository.findByUser(user).orElseGet(() -> {
            Profile profile = Profile.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .phoneNumber(phone)
                    .headline(headline)
                    .summary(summary)
                    .build();

            Address currentAddress = Address.builder()
                    .profile(profile)
                    .type(AddressType.CURRENT)
                    .addressLine1("HSR Layout Sector 2")
                    .city("Bengaluru")
                    .state("Karnataka")
                    .country("India")
                    .postalCode("560102")
                    .build();
            profile.getAddresses().add(currentAddress);

            Candidate candidate = candidateRepository.save(Candidate.builder()
                    .user(user)
                    .profile(profile)
                    .skills(skills)
                    .build());

            experienceRepository.save(Experience.builder()
                    .candidate(candidate)
                    .companyName(expCompany)
                    .jobTitle(expTitle)
                    .employmentType(expType)
                    .location(expLocation)
                    .startDate(expStart)
                    .endDate(expEnd)
                    .isCurrent(expCurrent)
                    .description("Delivered production features and collaborated across agile engineering squads.")
                    .build());

            educationRepository.save(Education.builder()
                    .candidate(candidate)
                    .schoolName(schoolName)
                    .degree(degree)
                    .fieldOfStudy(fieldOfStudy)
                    .location("India")
                    .startDate(LocalDate.of(2019, 8, 1))
                    .endDate(LocalDate.of(2023, 5, 30))
                    .current(false)
                    .build());

            certificationRepository.save(Certification.builder()
                    .candidate(candidate)
                    .name(certName)
                    .issuingOrganization(certOrg)
                    .issueDate(LocalDate.of(2024, 4, 15))
                    .doesNotExpire(true)
                    .build());

            projectRepository.save(Project.builder()
                    .candidate(candidate)
                    .title(projectTitle)
                    .description(projectDesc)
                    .startDate(LocalDate.of(2025, 1, 1))
                    .ongoing(true)
                    .skills(skills)
                    .build());

            byte[] pdfBytes = generatePdfBytes(resumePdfContent);
            String fileKey = "resumes/" + candidate.getId() + "/seed-" + resumeFileName;
            fileStorageService.uploadBytes(pdfBytes, fileKey);

            Resume resume = new Resume();
            resume.setCandidate(candidate);
            resume.setTitle(resumeTitle);
            resume.setFileKey(fileKey);
            resume.setOriginalFileName(resumeFileName);
            resume.setContentType("application/pdf");
            resume.setFileSize((long) pdfBytes.length);
            resume.setPrimaryResume(true);
            resumeRepository.save(resume);

            return candidate;
        });
    }

    private Application ensureApplication(
            Candidate candidate,
            Job job,
            ApplicationStatus targetStatus,
            String coverLetter,
            Recruiter reviewer,
            String comment
    ) {
        return applicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidate.getId()).stream()
                .filter(a -> a.getJob().getId().equals(job.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Resume resume = resumeRepository.findByCandidateIdAndPrimaryResumeTrue(candidate.getId())
                            .orElseThrow();

                    Application app = new Application();
                    app.setCandidate(candidate);
                    app.setJob(job);
                    app.setResume(resume);
                    app.setCoverLetter(coverLetter);
                    app.setStatus(targetStatus);
                    Application saved = applicationRepository.save(app);

                    ApplicationStageHistory initial = new ApplicationStageHistory();
                    initial.setApplication(saved);
                    initial.setStage(ApplicationStatus.APPLIED);
                    initial.setComment("Application submitted by candidate");
                    if (targetStatus != ApplicationStatus.APPLIED) {
                        initial.setCompletedAt(LocalDateTime.now().minusDays(1));
                    }
                    stageHistoryRepository.save(initial);

                    if (targetStatus != ApplicationStatus.APPLIED) {
                        ApplicationStageHistory next = new ApplicationStageHistory();
                        next.setApplication(saved);
                        next.setStage(targetStatus);
                        next.setRecruiter(reviewer);
                        next.setComment(comment);
                        stageHistoryRepository.save(next);
                    }
                    return saved;
                });
    }

    private void ensureInterview(
            Application application,
            Recruiter recruiter,
            InterviewType type,
            LocalDateTime scheduledAt,
            String meetingLink,
            String feedback
    ) {
        if (interviewRepository.findByApplicationIdOrderByScheduledAtAsc(application.getId()).isEmpty()) {
            Interview interview = new Interview();
            interview.setApplication(application);
            interview.setRecruiter(recruiter);
            interview.setType(type);
            interview.setStatus(InterviewStatus.SCHEDULED);
            interview.setScheduledAt(scheduledAt);
            interview.setMeetingLink(meetingLink);
            interview.setFeedback(feedback);
            interviewRepository.save(interview);
        }
    }

    private void ensureNotification(User user, String title, String message, NotificationType type) {
        if (notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).isEmpty()) {
            Notification n = new Notification();
            n.setUser(user);
            n.setTitle(title);
            n.setMessage(message);
            n.setType(type);
            n.setRead(false);
            notificationRepository.save(n);
        }
    }

    private byte[] generatePdfBytes(String text) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 720);
                content.showText(text);
                content.endText();
            }
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate seed PDF resume", e);
        }
    }
}
