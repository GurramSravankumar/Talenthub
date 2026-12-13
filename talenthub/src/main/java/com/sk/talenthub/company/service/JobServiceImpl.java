package com.sk.talenthub.company.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.application.repository.ApplicationRepository;
import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.company.dto.JobResponse;
import com.sk.talenthub.company.entity.Job;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.JobRepositroy;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepositroy jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    @CacheEvict(value = "activeJobs", allEntries = true)
    public JobResponse createJob(User recruiterUser, JobRequest request) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);

        if (recruiter.getCompany().getStatus() != CompanyStatus.ACTIVE) {
            throw new BusinessException("Cannot post job for an inactive or blocked company");
        }

        Job job = new Job();
        job.setCompany(recruiter.getCompany());
        job.setRecruiter(recruiter);
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setActive(request.getActive() == null || request.getActive());

        Job saved = jobRepository.save(job);

        auditLogService.log(
                recruiterUser,
                AuditAction.JOB_CREATED,
                "Job",
                saved.getId(),
                "Job created: " + saved.getTitle()
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(value = "jobs", key = "#jobId"),
            evict = @CacheEvict(value = "activeJobs", allEntries = true)
    )
    public JobResponse updateJob(User recruiterUser, Long jobId, JobRequest request) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Job job = findOwnedJob(jobId, recruiter);

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setApplicationDeadline(request.getApplicationDeadline());
        if (request.getActive() != null) {
            job.setActive(request.getActive());
        }

        Job updated = jobRepository.save(job);

        auditLogService.log(
                recruiterUser,
                AuditAction.JOB_UPDATED,
                "Job",
                updated.getId(),
                "Job updated: " + updated.getTitle()
        );

        return toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "jobs", key = "#jobId")
    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        return toResponse(job);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "activeJobs", key = "'all'")
    public List<JobResponse> getAllActiveJobs() {
        return jobRepository.findByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .filter(j -> j.getCompany() == null || j.getCompany().getStatus() != CompanyStatus.BLOCKED)
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> searchJobs(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllActiveJobs();
        }
        return jobRepository.searchActiveJobs(keyword.trim())
                .stream()
                .filter(j -> j.getCompany() == null || j.getCompany().getStatus() != CompanyStatus.BLOCKED)
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getJobsByCompany(Long companyId) {
        return jobRepository.findByCompanyIdAndActiveTrueOrderByCreatedAtDesc(companyId)
                .stream()
                .filter(j -> j.getCompany() == null || j.getCompany().getStatus() != CompanyStatus.BLOCKED)
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getMyPostedJobs(User recruiterUser) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        if (recruiterUser.getRole() == Role.MANAGER
                || recruiterUser.getRole() == Role.CEO
                || recruiterUser.getRole() == Role.ADMIN) {
            return jobRepository.findByCompanyIdOrderByCreatedAtDesc(recruiter.getCompany().getId())
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }
        return jobRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(value = "jobs", key = "#jobId"),
            evict = @CacheEvict(value = "activeJobs", allEntries = true)
    )
    public JobResponse toggleJobStatus(User recruiterUser, Long jobId, boolean active) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Job job = findOwnedJob(jobId, recruiter);
        job.setActive(active);
        Job updated = jobRepository.save(job);

        auditLogService.log(
                recruiterUser,
                AuditAction.JOB_UPDATED,
                "Job",
                updated.getId(),
                "Job active status set to " + active
        );

        return toResponse(updated);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "jobs", key = "#jobId"),
            @CacheEvict(value = "activeJobs", allEntries = true)
    })
    public void deleteJob(User recruiterUser, Long jobId) {
        Recruiter recruiter = getApprovedRecruiter(recruiterUser);
        Job job = findOwnedJob(jobId, recruiter);

        if (applicationRepository.existsByJobId(jobId)) {
            throw new BusinessException("Cannot delete a job that already has applications; deactivate it instead");
        }

        jobRepository.delete(job);

        auditLogService.log(
                recruiterUser,
                AuditAction.JOB_DELETED,
                "Job",
                jobId,
                "Job deleted: " + job.getTitle()
        );
    }

    private Recruiter getApprovedRecruiter(User user) {
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user: " + user.getEmail()));
        if (!recruiter.isApproved()) {
            throw new BusinessException("Recruiter account is pending approval");
        }
        return recruiter;
    }

    private Job findOwnedJob(Long jobId, Recruiter recruiter) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        if (!job.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new BusinessException("You are not authorized to manage this job");
        }
        return job;
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getCompany().getId(),
                job.getCompany().getName(),
                job.getRecruiter() != null ? job.getRecruiter().getId() : null,
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getExperienceRequired(),
                job.getApplicationDeadline(),
                job.isActive(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
