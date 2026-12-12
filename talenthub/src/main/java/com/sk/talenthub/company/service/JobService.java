package com.sk.talenthub.company.service;

import java.util.List;

import com.sk.talenthub.company.dto.JobRequest;
import com.sk.talenthub.company.dto.JobResponse;
import com.sk.talenthub.user.entity.User;

public interface JobService {

    JobResponse createJob(User recruiterUser, JobRequest request);

    JobResponse updateJob(User recruiterUser, Long jobId, JobRequest request);

    JobResponse getJobById(Long jobId);

    List<JobResponse> getAllActiveJobs();

    List<JobResponse> searchJobs(String keyword);

    List<JobResponse> getJobsByCompany(Long companyId);

    List<JobResponse> getMyPostedJobs(User recruiterUser);

    JobResponse toggleJobStatus(User recruiterUser, Long jobId, boolean active);

    void deleteJob(User recruiterUser, Long jobId);
}
