package com.hema.expensetracker.dto;

// Sent back after register or login. The client sends the token with every request.
public record AuthResponse(String token, String tokenType, String username, String role, long expiresInMinutes) {
}
