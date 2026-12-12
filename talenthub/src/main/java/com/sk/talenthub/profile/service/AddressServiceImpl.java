package com.sk.talenthub.profile.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.candidate.entity.Candidate;
import com.sk.talenthub.candidate.repository.CandidateRepository;
import com.sk.talenthub.common.exception.BusinessException;
import com.sk.talenthub.common.exception.ResourceNotFoundException;
import com.sk.talenthub.profile.dto.AddressRequest;
import com.sk.talenthub.profile.entity.Address;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.profile.enums.AddressType;
import com.sk.talenthub.profile.repository.AddressRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final CandidateRepository candidateRepository;
    private final AddressRepository addressRepository;

    @Override
    @Transactional(readOnly = true)
    public Address getMyAddress(User user, AddressType type) {

        Profile profile = getProfile(user);

        return addressRepository
                .findByProfileAndType(profile, type)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                type + " address not found"
                        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Address> getMyAddresses(User user) {

        Profile profile = getProfile(user);

        return addressRepository.findByProfile(profile);
    }

    @Override
    @Transactional
    public Address saveMyAddress(User user, AddressRequest request) {

        Profile profile = getProfile(user);

        Address address = addressRepository
                .findByProfileAndType(profile, request.getType())
                .orElseGet(() ->
                        Address.builder()
                                .profile(profile)
                                .type(request.getType())
                                .build()
                );

        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPostalCode(request.getPostalCode());

        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public void deleteMyAddress(User user, AddressType type) {
        Profile profile = getProfile(user);
        Address address = addressRepository
                .findByProfileAndType(profile, type)
                .orElseThrow(() -> new ResourceNotFoundException(type + " address not found"));
        addressRepository.delete(address);
    }

    private Profile getProfile(User user) {

        Candidate candidate = candidateRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found for user: " + user.getEmail()
                        ));

        Profile profile = candidate.getProfile();

        if (profile == null) {
            throw new BusinessException(
                    "Profile must be created before managing addresses"
            );
        }

        return profile;
    }

	
}