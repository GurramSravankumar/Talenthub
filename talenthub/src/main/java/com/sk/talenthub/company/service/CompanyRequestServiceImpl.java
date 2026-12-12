package com.sk.talenthub.company.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.dto.CompanyRequestResponse;
import com.sk.talenthub.company.dto.CreateCompanyRequest;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.entity.CompanyRequest;
import com.sk.talenthub.company.enums.CompanyRequestStatus;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.company.repository.CompanyRequestRepository;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompanyRequestServiceImpl implements CompanyRequestService {

    private final CompanyRequestRepository companyRequestRepository;
    private final CompanyRepository companyRepository;
    private final RecruiterRepository recruiterRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CompanyRequestResponse createRequest(
            User user,
            CreateCompanyRequest request
    ) {

        if (companyRepository.existsByNameIgnoreCase(request.getCompanyName())) {
            throw new BusinessException(
                    "Company already exists with name: " + request.getCompanyName()
            );
        }

        CompanyRequest companyRequest = new CompanyRequest();

        companyRequest.setOwner(user);
        companyRequest.setCompanyName(request.getCompanyName());
        companyRequest.setDescription(request.getDescription());
        companyRequest.setWebsiteUrl(request.getWebsiteUrl());
        companyRequest.setIndustry(request.getIndustry());
        companyRequest.setCompanySize(request.getCompanySize());
        companyRequest.setLogoUrl(request.getLogoUrl());
        companyRequest.setStatus(CompanyRequestStatus.PENDING);

        CompanyRequest saved = companyRequestRepository.save(companyRequest);

        auditLogService.log(
                user,
                AuditAction.COMPANY_REQUESTED,
                "CompanyRequest",
                saved.getId(),
                "Company request submitted for: " + saved.getCompanyName()
        );

        notifyAdmins(saved);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyRequestResponse> getMyRequests(User user) {

        return companyRequestRepository
                .findByOwnerIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyRequestResponse> getPendingRequests() {

        return companyRequestRepository
                .findByStatusOrderByCreatedAtAsc(CompanyRequestStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CompanyRequestResponse approveRequest(
            User admin,
            Long requestId
    ) {

        validateAdmin(admin);

        CompanyRequest request = companyRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company request not found with id: " + requestId
                        ));

        if (request.getStatus() != CompanyRequestStatus.PENDING) {
            throw new BusinessException(
                    "Only pending company requests can be approved"
            );
        }

        if (companyRepository.existsByNameIgnoreCase(request.getCompanyName())) {
            throw new BusinessException(
                    "Company already exists with name: " + request.getCompanyName()
            );
        }

        Company company = new Company();

        company.setName(request.getCompanyName());
        company.setDescription(request.getDescription());
        company.setWebsiteUrl(request.getWebsiteUrl());
        company.setIndustry(request.getIndustry());
        company.setCompanySize(request.getCompanySize());
        company.setLogoUrl(request.getLogoUrl());
        company.setStatus(CompanyStatus.ACTIVE);

        Company savedCompany = companyRepository.save(company);

        // Promote request owner to HR/CEO recruiter for the newly approved company if not already a recruiter
        User owner = request.getOwner();
        if (owner.getRole() == Role.CANDIDATE) {
            owner.setRole(Role.HR);
            userRepository.save(owner);
        }
        if (recruiterRepository.findByUserId(owner.getId()).isEmpty()) {
            Recruiter recruiter = new Recruiter();
            recruiter.setUser(owner);
            recruiter.setCompany(savedCompany);
            recruiter.setApproved(true);
            recruiter.setApprovedAt(LocalDateTime.now());
            recruiterRepository.save(recruiter);
        }

        request.setStatus(CompanyRequestStatus.APPROVED);
        request.setReviewedBy(admin);
        request.setReviewedAt(LocalDateTime.now());

        CompanyRequest savedRequest =
                companyRequestRepository.save(request);

        auditLogService.log(
                admin,
                AuditAction.COMPANY_APPROVED,
                "Company",
                savedCompany.getId(),
                "Company request approved: " + savedCompany.getName()
        );

        notificationService.create(
                owner,
                "Company Request Approved",
                "Your company '" + savedCompany.getName() + "' has been approved.",
                NotificationType.SYSTEM
        );

        return toResponse(savedRequest);
    }

    @Override
    @Transactional
    public CompanyRequestResponse rejectRequest(
            User admin,
            Long requestId,
            String reason
    ) {

        validateAdmin(admin);

        CompanyRequest request = companyRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company request not found with id: " + requestId
                        ));

        if (request.getStatus() != CompanyRequestStatus.PENDING) {
            throw new BusinessException(
                    "Only pending company requests can be rejected"
            );
        }

        request.setStatus(CompanyRequestStatus.REJECTED);
        request.setReviewedBy(admin);
        request.setReviewedAt(LocalDateTime.now());
        request.setRejectionReason(reason);

        CompanyRequest savedRequest =
                companyRequestRepository.save(request);

        auditLogService.log(
                admin,
                AuditAction.COMPANY_REJECTED,
                "CompanyRequest",
                savedRequest.getId(),
                "Company request rejected: " + reason
        );

        notificationService.create(
                request.getOwner(),
                "Company Request Rejected",
                "Your company request '" + request.getCompanyName() + "' was rejected: " + reason,
                NotificationType.SYSTEM
        );

        return toResponse(savedRequest);
    }

    private void validateAdmin(User user) {

        if (user.getRole() != Role.ADMIN) {
            throw new BusinessException(
                    "Only admin can review company requests"
            );
        }
    }

    private void notifyAdmins(CompanyRequest request) {
        userRepository.findByRole(Role.ADMIN).forEach(admin ->
                notificationService.create(
                        admin,
                        "New Company Request",
                        "Company request submitted for: " + request.getCompanyName(),
                        NotificationType.SYSTEM
                )
        );
    }

    private CompanyRequestResponse toResponse(
            CompanyRequest request
    ) {

        return new CompanyRequestResponse(
                request.getId(),
                request.getOwner() != null ? request.getOwner().getId() : null,
                request.getCompanyName(),
                request.getDescription(),
                request.getWebsiteUrl(),
                request.getIndustry(),
                request.getCompanySize(),
                request.getLogoUrl(),
                request.getStatus(),
                request.getRejectionReason(),
                request.getCreatedAt(),
                request.getReviewedAt(),
                request.getReviewedBy() != null
                        ? request.getReviewedBy().getId()
                        : null
        );
    }
}