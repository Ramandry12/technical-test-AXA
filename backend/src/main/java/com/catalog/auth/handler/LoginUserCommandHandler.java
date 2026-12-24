package com.catalog.auth.handler;

import com.catalog.auth.command.LoginUserCommand;
import com.catalog.auth.dto.AuthResponse;
import com.catalog.auth.repository.UserRepository;
import com.catalog.common.cqrs.CommandHandler;
import com.catalog.domain.User;
import com.catalog.security.JwtService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
public class LoginUserCommandHandler implements CommandHandler<LoginUserCommand, AuthResponse> {

    private static final Logger log = LogManager.getLogger(LoginUserCommandHandler.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public LoginUserCommandHandler(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    @Async("applicationTaskExecutor")
    @Transactional(readOnly = true)
    public CompletableFuture<AuthResponse> handle(LoginUserCommand command) {
        String identifier = command.usernameOrEmail().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, command.password())
        );

        User user = userRepository.findByUsernameOrEmail(identifier)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        log.info("User logged in username={}", user.getUsername());

        return CompletableFuture.completedFuture(new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                new AuthResponse.UserSummary(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                )
        ));
    }
}

