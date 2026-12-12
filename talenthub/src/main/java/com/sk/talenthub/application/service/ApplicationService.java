package com.sk.talenthub.application.service;

import java.util.List;

import com.sk.talenthub.application.dto.ApplicationResponse;
import com.sk.talenthub.application.dto.ApplicationStageHistoryResponse;
import com.sk.talenthub.application.dto.ApplyJobRequest;
import com.sk.talenthub.application.dto.UpdateApplicationStageRequest;
import com.sk.talenthub.user.entity.User;

public interface ApplicationService {

    ApplicationResponse applyToJob(User candidateUser, ApplyJobRequest request);

    List<ApplicationResponse> getMyApplications(User candidateUser);

    ApplicationResponse getApplicationById(User user, Long applicationId);

    List<ApplicationResponse> getApplicationsForJob(User recruiterUser, Long jobId);

    ApplicationResponse updateApplicationStage(User recruiterUser, Long applicationId, UpdateApplicationStageRequest request);

    List<ApplicationStageHistoryResponse> getStageHistory(User user, Long applicationId);

    ApplicationResponse withdrawApplication(User candidateUser, Long applicationId);
}
