package com.sk.talenthub.company.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.company.dto.CompanyRequest;
import com.sk.talenthub.company.dto.CompanyResponse;
import com.sk.talenthub.company.enums.CompanyStatus;
import com.sk.talenthub.company.service.CompanyService;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<CompanyResponse>> getActiveCompanies() {
        return ResponseEntity.ok(companyService.getActiveCompanies());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Long companyId) {
        return ResponseEntity.ok(companyService.getCompanyById(companyId));
    }

    @PutMapping("/{companyId}")
    public ResponseEntity<CompanyResponse> updateCompany(
            Authentication authentication,
            @PathVariable Long companyId,
            @Valid @RequestBody CompanyRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(companyService.updateCompany(user, companyId, request));
    }

    @PatchMapping("/{companyId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompanyResponse> updateCompanyStatus(
            Authentication authentication,
            @PathVariable Long companyId,
            @RequestParam CompanyStatus status) {
        User admin = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(companyService.updateCompanyStatus(admin, companyId, status));
    }
}
