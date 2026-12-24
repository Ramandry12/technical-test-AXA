package com.catalog.auth.controller;

import com.catalog.auth.command.LoginUserCommand;
import com.catalog.auth.command.RegisterUserCommand;
import com.catalog.auth.dto.AuthResponse;
import com.catalog.auth.dto.LoginRequest;
import com.catalog.auth.dto.RegisterRequest;
import com.catalog.common.cqrs.CommandBus;
import com.catalog.common.exception.DuplicateResourceException;
import com.catalog.security.JwtService;
import com.catalog.security.SecurityConfig;
import com.catalog.support.AsyncMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoBean
    private CommandBus commands;

    @MockitoBean
    private JwtService jwt;

    @MockitoBean
    private UserDetailsService users;

    private AuthResponse sampleAuth() {
        return new AuthResponse("sample-jwt", "Bearer", 3600000L,
                new AuthResponse.UserSummary(1, "budi", "budi@example.com", "ROLE_USER"));
    }

    @Test
    void registerReturnsCreated() throws Exception {
        doReturn(CompletableFuture.completedFuture(sampleAuth()))
                .when(commands).dispatch(any(RegisterUserCommand.class));

        RegisterRequest body = new RegisterRequest("budi", "budi@example.com", "Pass@1234");
        AsyncMvc.perform(mvc, post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("sample-jwt"))
                .andExpect(jsonPath("$.user.username").value("budi"));
    }

    @Test
    void registerValidationRejectsInvalidInput() throws Exception {
        RegisterRequest body = new RegisterRequest("a", "bad-email", "12");
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());

        verifyNoInteractions(commands);
    }

    @Test
    void registerWeakPasswordReturnsBadRequest() throws Exception {
        RegisterRequest body = new RegisterRequest("budi", "budi@example.com", "password123");
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").exists());

        verifyNoInteractions(commands);
    }

    @Test
    void registerDuplicateReturnsConflict() throws Exception {
        doReturn(CompletableFuture.failedFuture(new DuplicateResourceException("Username already exists")))
                .when(commands).dispatch(any(RegisterUserCommand.class));

        RegisterRequest body = new RegisterRequest("budi", "budi@example.com", "Pass@1234");
        AsyncMvc.perform(mvc, post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isConflict());
    }

    @Test
    void loginReturnsOk() throws Exception {
        doReturn(CompletableFuture.completedFuture(sampleAuth()))
                .when(commands).dispatch(any(LoginUserCommand.class));

        LoginRequest body = new LoginRequest("budi", "Pass@1234");
        AsyncMvc.perform(mvc, post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void loginWrongPasswordReturnsUnauthorized() throws Exception {
        doReturn(CompletableFuture.failedFuture(new BadCredentialsException("Bad")))
                .when(commands).dispatch(any(LoginUserCommand.class));

        LoginRequest body = new LoginRequest("budi", "wrong");
        AsyncMvc.perform(mvc, post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }
}
