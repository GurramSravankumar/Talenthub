package com.sk.talenthub.company.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.company.dto.CompanyRequest;
import com.sk.talenthub.company.dto.CompanyResponse;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final RecruiterRepository recruiterRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "companies", key = "#companyId")
    public CompanyResponse getCompanyById(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        return toResponse(company);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "companies", key = "'active'")
    public List<CompanyResponse> getActiveCompanies() {
        return companyRepository.findByStatus(CompanyStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(value = "companies", key = "#companyId"),
            evict = @CacheEvict(value = "companies", key = "'active'")
    )
    public CompanyResponse updateCompany(User user, Long companyId, CompanyRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));

        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isAdmin) {
            Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BusinessException("Only company recruiters or admin can update company"));
            if (!recruiter.isApproved() || !recruiter.getCompany().getId().equals(companyId)) {
                throw new BusinessException("You are not authorized to update this company");
            }
        }

        company.setName(request.getName());
        company.setDescription(request.getDescription());
        company.setWebsiteUrl(request.getWebsiteUrl());
        company.setIndustry(request.getIndustry());
        company.setCompanySize(request.getCompanySize());
        company.setLogoUrl(request.getLogoUrl());

        return toResponse(companyRepository.save(company));
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(value = "companies", key = "#companyId"),
            evict = {
                    @CacheEvict(value = "companies", key = "'active'"),
                    @CacheEvict(value = "activeJobs", allEntries = true),
                    @CacheEvict(value = "jobs", allEntries = true)
            }
    )
    public CompanyResponse updateCompanyStatus(User admin, Long companyId, CompanyStatus status) {
        if (admin.getRole() != Role.ADMIN) {
            throw new BusinessException("Only admin can change company status");
        }
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        company.setStatus(status);
        return toResponse(companyRepository.save(company));
    }

    private CompanyResponse toResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getDescription(),
                company.getWebsiteUrl(),
                company.getIndustry(),
                company.getCompanySize(),
                company.getLogoUrl(),
                company.getStatus(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }
}
