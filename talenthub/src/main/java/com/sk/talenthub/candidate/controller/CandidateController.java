package com.sk.talenthub.candidate.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sk.talenthub.candidate.dto.CandidateResponse;
import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.service.CandidateService;
import com.sk.talenthub.education.dto.CertificationResponse;
import com.sk.talenthub.education.dto.EducationResponse;
import com.sk.talenthub.experience.dto.ExperienceResponse;
import com.sk.talenthub.experience.dto.ResumeResponse;
import com.sk.talenthub.profile.dto.AddressRequest;
import com.sk.talenthub.profile.dto.AddressResponse;
import com.sk.talenthub.profile.dto.ProfileRequest;
import com.sk.talenthub.profile.dto.ProfileResponse;
import com.sk.talenthub.profile.entity.Address;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.profile.enums.AddressType;
import com.sk.talenthub.profile.service.AddressService;
import com.sk.talenthub.skill.dto.ProjectResponse;
import com.sk.talenthub.skill.dto.SkillResponse;
import com.sk.talenthub.user.entity.User;
import com.sk.talenthub.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService candidateService;
    private final AddressService addressService;
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<CandidateResponse> getMyCandidate(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toCandidateResponse(candidateService.getMyCandidate(user)));
    }

    @GetMapping("/{candidateId}")
    public ResponseEntity<CandidateResponse> getCandidateById(@PathVariable Long candidateId) {
        return ResponseEntity.ok(toCandidateResponse(candidateService.getCandidateById(candidateId)));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<ProfileResponse> saveMyProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        Candidate candidate = candidateService.saveMyCandidate(user, request);
        return ResponseEntity.ok(toProfileResponse(candidate.getProfile()));
    }

    @GetMapping("/me/addresses")
    public ResponseEntity<List<AddressResponse>> getMyAddresses(Authentication authentication) {
        User user = userService.getCurrentUser(authentication.getName());
        List<AddressResponse> responses = addressService.getMyAddresses(user)
                .stream()
                .map(this::toAddressResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/me/addresses/{type}")
    public ResponseEntity<AddressResponse> getMyAddressByType(
            Authentication authentication,
            @PathVariable AddressType type) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toAddressResponse(addressService.getMyAddress(user, type)));
    }

    @PutMapping("/me/addresses")
    public ResponseEntity<AddressResponse> saveMyAddress(
            Authentication authentication,
            @Valid @RequestBody AddressRequest request) {
        User user = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(toAddressResponse(addressService.saveMyAddress(user, request)));
    }

    @DeleteMapping("/me/addresses/{type}")
    public ResponseEntity<Void> deleteMyAddress(
            Authentication authentication,
            @PathVariable AddressType type) {
        User user = userService.getCurrentUser(authentication.getName());
        addressService.deleteMyAddress(user, type);
        return ResponseEntity.noContent().build();
    }

    private CandidateResponse toCandidateResponse(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(),
                candidate.getUser().getEmail(),
                toProfileResponse(candidate.getProfile()),
                candidate.getSkills().stream()
                        .map(s -> new SkillResponse(s.getId(), s.getName()))
                        .toList(),
                candidate.getExperiences().stream()
                        .map(e -> new ExperienceResponse(
                                e.getId(), e.getCompanyName(), e.getJobTitle(), e.getEmploymentType(),
                                e.getLocation(),
                                e.getStartDate() != null ? e.getStartDate().toString() : null,
                                e.getEndDate() != null ? e.getEndDate().toString() : null,
                                e.isCurrent(), e.getDescription()))
                        .toList(),
                candidate.getEducations().stream()
                        .map(ed -> new EducationResponse(
                                ed.getId(), ed.getSchoolName(), ed.getDegree(), ed.getFieldOfStudy(),
                                ed.getLocation(), ed.getStartDate(), ed.getEndDate(), ed.isCurrent(), ed.getDescription()))
                        .toList(),
                candidate.getCertifications().stream()
                        .map(c -> new CertificationResponse(
                                c.getId(), c.getName(), c.getIssuingOrganization(), c.getIssueDate(),
                                c.getExpirationDate(), c.isDoesNotExpire(), c.getCredentialId(),
                                c.getCredentialUrl(), c.getCertificateImageUrl(), c.getDescription()))
                        .toList(),
                candidate.getProjects().stream()
                        .map(p -> new ProjectResponse(
                                p.getId(), p.getTitle(), p.getDescription(), p.getProjectUrl(),
                                p.getRepositoryUrl(), p.getStartDate(), p.getEndDate(), p.isOngoing(),
                                p.getSkills().stream().map(s -> new SkillResponse(s.getId(), s.getName())).toList()))
                        .toList(),
                candidate.getResumes().stream()
                        .map(r -> new ResumeResponse(
                                r.getId(), r.getTitle(), r.getOriginalFileName(), r.getContentType(),
                                r.getFileSize(), r.isPrimaryResume(), "/api/v1/resumes/" + r.getId() + "/file",
                                r.getCreatedAt(), r.getUpdatedAt()))
                        .toList()
        );
    }

    private ProfileResponse toProfileResponse(Profile profile) {
        List<AddressResponse> addresses = profile.getAddresses() == null ? List.of() :
                profile.getAddresses().stream().map(this::toAddressResponse).toList();
        return new ProfileResponse(
                profile.getId(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getPhoneNumber(),
                profile.getHeadline(),
                profile.getSummary(),
                addresses,
                profile.getProfilePictureUrl()
        );
    }

    private AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getType(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getPostalCode()
        );
    }
}
