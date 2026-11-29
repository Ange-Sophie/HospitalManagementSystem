package com.hospital.service;

import com.hospital.dto.*;
import com.hospital.model.*;
import com.hospital.repository.UserRepository;
import com.hospital.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;
    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwt) {
        this.users = users; this.encoder = encoder;
        this.authenticationManager = authenticationManager; this.jwt = jwt;
    }
    public AuthResponse registerPatient(RegisterRequest request) {
        if (users.existsByEmail(request.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        AppUser user = new AppUser();
        user.setFullName(request.fullName());
        user.setEmail(request.email().toLowerCase());
        user.setPassword(encoder.encode(request.password()));
        user.setRoles(Set.of(Role.PATIENT));
        users.save(user);
        return tokenFor(user);
    }
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        AppUser user = users.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return tokenFor(user);
    }
    private AuthResponse tokenFor(AppUser user) {
        var principal = User.withUsername(user.getEmail()).password(user.getPassword())
                .authorities(user.getRoles().stream().map(r -> "ROLE_" + r.name()).toArray(String[]::new)).build();
        return new AuthResponse(jwt.generateToken(principal), "Bearer", user.getEmail(),
                user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
    }
}
