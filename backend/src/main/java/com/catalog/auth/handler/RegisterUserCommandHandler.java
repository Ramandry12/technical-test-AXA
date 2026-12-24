package com.catalog.auth.handler;

import com.catalog.auth.command.RegisterUserCommand;
import com.catalog.auth.dto.AuthResponse;
import com.catalog.auth.repository.UserRepository;
import com.catalog.common.cqrs.CommandHandler;
import com.catalog.common.exception.DuplicateResourceException;
import com.catalog.domain.User;
import com.catalog.security.JwtService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
public class RegisterUserCommandHandler implements CommandHandler<RegisterUserCommand, AuthResponse> {

    private static final Logger log = LogManager.getLogger(RegisterUserCommandHandler.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public RegisterUserCommandHandler(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Async("applicationTaskExecutor")
    @Transactional
    public CompletableFuture<AuthResponse> handle(RegisterUserCommand command) {
        String normalizedUsername = command.username().trim();
        String normalizedEmail = command.email().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateResourceException("Username already exists: " + normalizedUsername);
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }

        User user = new User(
                normalizedUsername,
                normalizedEmail,
                passwordEncoder.encode(command.password()),
                "ROLE_USER"
        );
        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser.getUsername(), savedUser.getRole());

        log.info("Registered new user id={} username={}", savedUser.getId(), savedUser.getUsername());
        return CompletableFuture.completedFuture(new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                new AuthResponse.UserSummary(
                        savedUser.getId(),
                        savedUser.getUsername(),
                        savedUser.getEmail(),
                        savedUser.getRole()
                )
        ));
    }
}

