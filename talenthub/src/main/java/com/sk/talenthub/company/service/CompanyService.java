package com.sk.talenthub.company.service;

import java.util.List;

import com.sk.talenthub.company.dto.CompanyRequest;
import com.sk.talenthub.company.dto.CompanyResponse;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.user.entity.User;

public interface CompanyService {

    CompanyResponse getCompanyById(Long companyId);

    List<CompanyResponse> getActiveCompanies();

    List<CompanyResponse> getAllCompanies();

    CompanyResponse updateCompany(User user, Long companyId, CompanyRequest request);

    CompanyResponse updateCompanyStatus(User admin, Long companyId, CompanyStatus status);
}
