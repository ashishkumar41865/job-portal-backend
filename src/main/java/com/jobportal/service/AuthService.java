package com.jobportal.service;

import com.jobportal.dto.*;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new BadRequestException("Email already registered");
        User u = users.save(new User(r.name(), email, encoder.encode(r.password()), r.role()));
        return new AuthResponse(jwt.generateToken(u.getEmail(), u.getRole().name()), u.getName(), u.getEmail(), u.getRole());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        if (!encoder.matches(r.password(), u.getPassword())) throw new BadCredentialsException("bad credentials");
        return new AuthResponse(jwt.generateToken(u.getEmail(), u.getRole().name()), u.getName(), u.getEmail(), u.getRole());
    }
}
