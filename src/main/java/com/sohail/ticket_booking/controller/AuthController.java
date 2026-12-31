package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.config.JwtService;
import com.sohail.ticket_booking.dto.LoginRequest;
import com.sohail.ticket_booking.dto.RegisterRequest;
import com.sohail.ticket_booking.entity.User;
import com.sohail.ticket_booking.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

        @PostMapping("/register")
    public User register(@Valid @RequestBody RegisterRequest request) {
    String email = request.email().trim().toLowerCase();

    if (userRepository.existsByEmailIgnoreCase(email)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email is already registered");
    }

    User user = new User();
    user.setName(request.name());
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(request.password()));
    return userRepository.save(user);
}

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (user.getPassword() == null
                || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return Map.of("token", jwtService.generateToken(user.getEmail()));
    }
}