package com.sk.talenthub.profile.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProfileResponse {

    private Long profileId;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String headline;

    private String summary;

    private List<AddressResponse> addresses;

    private String profilePictureUrl;
}