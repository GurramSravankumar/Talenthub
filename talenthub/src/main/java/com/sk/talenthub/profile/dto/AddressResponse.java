package com.sk.talenthub.profile.dto;

import com.sk.talenthub.profile.enums.AddressType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddressResponse {

    private Long addressId;

    private AddressType type;

    private String addressLine1;

    private String addressLine2;

    private String city;

    private String state;

    private String country;

    private String postalCode;
}
