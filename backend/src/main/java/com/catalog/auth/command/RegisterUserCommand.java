package com.catalog.auth.command;

import com.catalog.auth.dto.AuthResponse;
import com.catalog.common.cqrs.Command;

public record RegisterUserCommand(String username, String email, String password) implements Command<AuthResponse> {
}

