package com.sk.talenthub.candidate.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.profile.dto.ProfileRequest;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "candidates", key = "#candidateId")
    public Candidate getCandidateById(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found with id: " + candidateId
                        ));
        // Initialize lazy associations before caching to prevent LazyInitializationException on cache hits
        candidate.getUser().getEmail();
        if (candidate.getProfile() != null && candidate.getProfile().getAddresses() != null) {
            candidate.getProfile().getAddresses().size();
        }
        candidate.getSkills().size();
        candidate.getExperiences().size();
        candidate.getEducations().size();
        candidate.getCertifications().size();
        candidate.getProjects().forEach(p -> p.getSkills().size());
        candidate.getResumes().size();
        return candidate;
    }

    @Override
    @Transactional(readOnly = true)
    public Candidate getMyCandidate(User user) {
        return candidateRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found for user: " + user.getEmail()
                        ));
    }

    @Override
    @Transactional
    @CacheEvict(value = "candidates", key = "#result.id")
    public Candidate saveMyCandidate(User user, ProfileRequest request) {

        return candidateRepository.findByUser(user)
                .map(candidate -> {

                    Profile profile = candidate.getProfile();

                    profile.setFirstName(request.getFirstName());
                    profile.setLastName(request.getLastName());
                    profile.setPhoneNumber(request.getPhoneNumber());
                    profile.setHeadline(request.getHeadline());
                    profile.setSummary(request.getSummary());

                    return candidateRepository.save(candidate);
                })
                .orElseGet(() -> {

                    Profile profile = Profile.builder()
                            .firstName(request.getFirstName())
                            .lastName(request.getLastName())
                            .phoneNumber(request.getPhoneNumber())
                            .headline(request.getHeadline())
                            .summary(request.getSummary())
                            .build();

                    Candidate candidate = Candidate.builder()
                            .user(user)
                            .profile(profile)
                            .build();

                    return candidateRepository.save(candidate);
                });
    }
}