package com.francisco.userapi.controller;

import java.util.HashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.francisco.userapi.config.JwtService;
import com.francisco.userapi.dto.AuthRequestDTO;
import com.francisco.userapi.dto.AuthResponseDTO;
import com.francisco.userapi.dto.RegisterRequestDTO;
import com.francisco.userapi.exception.InvalidCredentialsException;
import com.francisco.userapi.exception.UserAlreadyExistsException;
import com.francisco.userapi.model.User;
import com.francisco.userapi.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
    @Validated
    @Tag(name = "Auth", description = "Authentication and registration")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // LOGIN endpoint
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate with email and password to obtain a JWT token")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO loginRequest) {

        var user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid password");
        }

        var token = jwtService.generateToken(new HashMap<>(), user.getEmail());

        return ResponseEntity.ok(new AuthResponseDTO(token, user.getRole()));
    }


    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new user and receive a JWT token")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Email already registered: " + request.getEmail());
        }

        User newUser = new User();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRole("USER");
        userRepository.save(newUser);

        var token = jwtService.generateToken(new HashMap<>(), newUser.getEmail());
        return ResponseEntity.ok(new AuthResponseDTO(token, newUser.getRole()));
    }
}
