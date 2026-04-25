package com.example.workouttracker.service;

import com.example.workouttracker.dto.AuthRequest;
import com.example.workouttracker.dto.AuthResponse;
import com.example.workouttracker.dto.SignupRequest;
import com.example.workouttracker.dto.UserResponse;
import com.example.workouttracker.exception.BadRequestException;
import com.example.workouttracker.model.UserAccount;
import com.example.workouttracker.repository.UserAccountRepository;
import com.example.workouttracker.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse signup(SignupRequest request) {
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered");
        }

        UserAccount user = new UserAccount();
        user.setFullName(request.fullName());
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        UserAccount saved = userAccountRepository.save(user);

        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername(saved.getEmail())
                .password(saved.getPasswordHash())
                .authorities("ROLE_USER")
                .build();

        return new AuthResponse(jwtService.generateToken(userDetails), toUserResponse(saved));
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );

        UserAccount user = userAccountRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("ROLE_USER")
                .build();

        return new AuthResponse(jwtService.generateToken(userDetails), toUserResponse(user));
    }

    public UserAccount getAuthenticatedUser(String email) {
        return userAccountRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new BadRequestException("Authenticated user not found"));
    }

    private UserResponse toUserResponse(UserAccount user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail());
    }
}
