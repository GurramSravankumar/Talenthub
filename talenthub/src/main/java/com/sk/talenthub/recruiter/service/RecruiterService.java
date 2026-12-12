package com.sk.talenthub.recruiter.service;

import java.util.List;

import com.sk.talenthub.recruiter.dto.RecruiterResponse;
import com.sk.talenthub.user.entity.User;

public interface RecruiterService {

    RecruiterResponse requestJoinCompany(User user, Long companyId);

    RecruiterResponse approveRecruiter(User approver, Long recruiterId);

    RecruiterResponse getMyRecruiterProfile(User user);

    List<RecruiterResponse> getCompanyRecruiters(Long companyId);
}
