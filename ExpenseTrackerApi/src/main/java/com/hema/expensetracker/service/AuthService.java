package com.hema.expensetracker.service;

import com.hema.expensetracker.dto.AuthResponse;
import com.hema.expensetracker.dto.LoginRequest;
import com.hema.expensetracker.dto.RegisterRequest;
import com.hema.expensetracker.exception.DuplicateUserException;
import com.hema.expensetracker.exception.InvalidCredentialsException;
import com.hema.expensetracker.model.User;
import com.hema.expensetracker.repository.UserFileHandler;
import com.hema.expensetracker.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Register and login. The FIRST user to register becomes ADMIN, everyone after is USER.
@Service
public class AuthService {

    private final UserFileHandler userFileHandler;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserFileHandler userFileHandler, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userFileHandler = userFileHandler;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public synchronized AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        if (userFileHandler.findByUsername(username) != null) {
            throw new DuplicateUserException(username);
        }
        String role = userFileHandler.getAllUsers().isEmpty() ? "ADMIN" : "USER";
        String hash = passwordEncoder.encode(request.password());   // hash, never store the real password
        userFileHandler.addUser(new User(username, hash, role));
        return tokenFor(username, role);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userFileHandler.findByUsername(request.username().trim());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();   // same message for both, so attackers learn nothing
        }
        return tokenFor(user.getUsername(), user.getRole());
    }

    private AuthResponse tokenFor(String username, String role) {
        return new AuthResponse(jwtService.generateToken(username, role), "Bearer",
                username, role, jwtService.getExpirationMinutes());
    }
}
