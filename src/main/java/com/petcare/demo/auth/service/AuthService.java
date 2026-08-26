package com.petcare.demo.auth.service;

import com.petcare.demo.auth.dto.AuthResponse;
import com.petcare.demo.auth.dto.LoginRequest;
import com.petcare.demo.auth.dto.RegisterRequest;
import com.petcare.demo.auth.security.JwtService;
import com.petcare.demo.exception.EmailAlreadyExistsException;
import com.petcare.demo.exception.InvalidCredentialsException;
import com.petcare.demo.user.entity.Role;
import com.petcare.demo.user.entity.User;
import com.petcare.demo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {

        // Check whether email is already registered
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(
                    "Email is already registered"
            );
        }

        // Create the user
        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email().toLowerCase().trim())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(Role.PET_OWNER)
                .enabled(true)
                .build();

        // Save user to Supabase PostgreSQL
        User savedUser = userRepository.save(user);

        // Generate JWT


        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(
                token,
                "Bearer",
                AuthResponse.UserResponse.from(savedUser)

        );
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(
                request.email().toLowerCase().trim()
        ).orElseThrow(() ->
                new InvalidCredentialsException(
                        "Invalid email or password"
                )
        );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                AuthResponse.UserResponse.from(user)
        );
    }
}