package com.sk.talenthub.company.service;

import java.util.List;

import com.sk.talenthub.company.dto.CompanyRequestResponse;
import com.sk.talenthub.company.dto.CreateCompanyRequest;
import com.sk.talenthub.user.entity.User;

public interface CompanyRequestService {

    CompanyRequestResponse createRequest(
            User user,
            CreateCompanyRequest request
    );

    List<CompanyRequestResponse> getMyRequests(User user);

    List<CompanyRequestResponse> getPendingRequests();

    CompanyRequestResponse approveRequest(
            User admin,
            Long requestId
    );

    CompanyRequestResponse rejectRequest(
            User admin,
            Long requestId,
            String reason
    );
}