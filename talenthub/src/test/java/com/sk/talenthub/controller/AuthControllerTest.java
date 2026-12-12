package com.sk.talenthub.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sk.talenthub.auth.controller.AuthController;
import com.sk.talenthub.auth.dto.LoginRequest;
import com.sk.talenthub.auth.dto.LoginResponse;
import com.sk.talenthub.auth.dto.RegisterRequest;
import com.sk.talenthub.auth.security.SecurityConfig;
import com.sk.talenthub.auth.service.AuthService;
import com.sk.talenthub.user.enums.Role;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private AuthService authService;
    @MockitoBean private UserDetailsService userDetailsService;

    @Test
    void registerShouldReturn201WhenValidAnd409WhenDuplicate() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("sravan@talenthub.com");
        req.setPassword("Strong@123");

        when(authService.register(any(RegisterRequest.class))).thenReturn("User registered successfully");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalStateException("Email already taken"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email already taken"));
    }

    @Test
    void registerShouldReturn400WhenPasswordInvalid() throws Exception {
        RegisterRequest invalid = new RegisterRequest();
        invalid.setEmail("bad-email");
        invalid.setPassword("weak");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginShouldReturnJwtResponse() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("sravan@talenthub.com");
        req.setPassword("Strong@123");

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse("jwt-token", "Bearer", Role.CANDIDATE));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.role").value("CANDIDATE"));
    }
}
