package com.catalog.auth.command;

import com.catalog.auth.dto.AuthResponse;
import com.catalog.common.cqrs.Command;

public record LoginUserCommand(String usernameOrEmail, String password) implements Command<AuthResponse> {
}

