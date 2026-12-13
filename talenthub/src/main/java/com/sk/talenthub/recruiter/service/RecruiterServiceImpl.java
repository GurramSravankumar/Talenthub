package com.sk.talenthub.recruiter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.common.service.AuditLogService;
import com.sk.talenthub.company.entity.Company;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.repository.CompanyRepository;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.notification.services.NotificationService;
import com.sk.talenthub.recruiter.dto.RecruiterResponse;
import com.sk.talenthub.recruiter.entity.Recruiter;
import com.sk.talenthub.recruiter.repository.RecruiterRepository;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.enums.Role;
import com.sk.talenthub.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecruiterServiceImpl implements RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public RecruiterResponse requestJoinCompany(User user, Long companyId) {
        if (recruiterRepository.findByUserId(user.getId()).isPresent()) {
            throw new BusinessException("User is already associated with a company as a recruiter");
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));

        if (company.getStatus() != CompanyStatus.ACTIVE) {
            throw new BusinessException("Cannot join an inactive or blocked company");
        }

        Recruiter recruiter = new Recruiter();
        recruiter.setUser(user);
        recruiter.setCompany(company);
        recruiter.setApproved(false);

        Recruiter saved = recruiterRepository.save(recruiter);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public RecruiterResponse approveRecruiter(User approver, Long recruiterId) {
        Recruiter recruiter = recruiterRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found with id: " + recruiterId));

        boolean isAdmin = approver.getRole() == Role.ADMIN;
        if (!isAdmin) {
            if (approver.getRole() != Role.MANAGER && approver.getRole() != Role.CEO) {
                throw new BusinessException("Only a company manager, CEO, or admin can approve recruiters");
            }
            Recruiter approverRecruiter = recruiterRepository.findByUserId(approver.getId())
                    .orElseThrow(() -> new BusinessException("Not authorized to approve recruiters"));
            if (!approverRecruiter.isApproved()
                    || !approverRecruiter.getCompany().getId().equals(recruiter.getCompany().getId())) {
                throw new BusinessException("You can only approve recruiters for your own company");
            }
        }

        if (recruiter.isApproved()) {
            throw new BusinessException("Recruiter is already approved");
        }

        User targetUser = recruiter.getUser();
        if (targetUser.getRole() == Role.CANDIDATE) {
            targetUser.setRole(Role.HR);
            userRepository.save(targetUser);
        }

        recruiter.setApproved(true);
        recruiter.setApprovedAt(LocalDateTime.now());
        Recruiter saved = recruiterRepository.save(recruiter);

        auditLogService.log(
                approver,
                AuditAction.HR_ASSIGNED_TO_COMPANY,
                "Recruiter",
                saved.getId(),
                "Recruiter approved for company: " + saved.getCompany().getName()
        );

        notificationService.create(
                targetUser,
                "Recruiter Approved",
                "You have been approved as a recruiter for " + saved.getCompany().getName(),
                NotificationType.SYSTEM
        );

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public RecruiterResponse getMyRecruiterProfile(User user) {
        Recruiter recruiter = recruiterRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user: " + user.getEmail()));
        return toResponse(recruiter);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecruiterResponse> getCompanyRecruiters(Long companyId) {
        return recruiterRepository.findByCompanyId(companyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RecruiterResponse toResponse(Recruiter recruiter) {
        return new RecruiterResponse(
                recruiter.getId(),
                recruiter.getUser().getId(),
                recruiter.getUser().getEmail(),
                recruiter.getCompany().getId(),
                recruiter.getCompany().getName(),
                recruiter.isApproved(),
                recruiter.getApprovedAt(),
                recruiter.getCreatedAt()
        );
    }
}
