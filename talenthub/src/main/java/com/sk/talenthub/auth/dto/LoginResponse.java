package com.sk.talenthub.auth.dto;

import com.sk.talenthub.user.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private Role role;
}