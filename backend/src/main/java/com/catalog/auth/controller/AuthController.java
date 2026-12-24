package com.catalog.auth.controller;

import com.catalog.auth.command.LoginUserCommand;
import com.catalog.auth.command.RegisterUserCommand;
import com.catalog.auth.dto.AuthResponse;
import com.catalog.auth.dto.LoginRequest;
import com.catalog.auth.dto.RegisterRequest;
import com.catalog.common.cqrs.CommandBus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/**
 * Authentication endpoints for user registration and login.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User registration and login endpoints returning JWT tokens")
public class AuthController {

    private final CommandBus commandBus;

    public AuthController(CommandBus commandBus) {
        this.commandBus = commandBus;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a user account and returns a JWT access token")
    public CompletableFuture<ResponseEntity<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterUserCommand command = new RegisterUserCommand(
                request.username(),
                request.email(),
                request.password()
        );
        return commandBus.dispatch(command)
                .thenApply(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates by username or email and returns a JWT access token")
    public CompletableFuture<ResponseEntity<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginUserCommand command = new LoginUserCommand(
                request.usernameOrEmail(),
                request.password()
        );
        return commandBus.dispatch(command)
                .thenApply(ResponseEntity::ok);
    }
}

