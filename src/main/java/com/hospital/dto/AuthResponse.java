package com.hospital.dto;

import java.util.Set;

public record AuthResponse(String token, String tokenType, String email, Set<String> roles) {}
