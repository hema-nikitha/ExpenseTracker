package com.hema.expensetracker;

import com.hema.expensetracker.dto.AuthResponse;
import com.hema.expensetracker.dto.LoginRequest;
import com.hema.expensetracker.dto.RegisterRequest;
import com.hema.expensetracker.exception.DuplicateUserException;
import com.hema.expensetracker.exception.InvalidCredentialsException;
import com.hema.expensetracker.repository.UserFileHandler;
import com.hema.expensetracker.security.JwtService;
import com.hema.expensetracker.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Auth rules, plain JUnit (no Spring)
class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("test-secret-key-that-is-at-least-32-characters", 60);
        authService = new AuthService(new UserFileHandler(tempDir.toString()), new BCryptPasswordEncoder(), jwtService);
    }

    @Test
    void firstUserIsAdminSecondIsUser() {
        assertThat(authService.register(new RegisterRequest("hema", "secret123")).role()).isEqualTo("ADMIN");
        assertThat(authService.register(new RegisterRequest("ravi", "secret456")).role()).isEqualTo("USER");
    }

    @Test
    void tokenHoldsUsernameAndRole() {
        AuthResponse response = authService.register(new RegisterRequest("hema", "secret123"));
        var claims = jwtService.parseToken(response.token());
        assertThat(claims.getSubject()).isEqualTo("hema");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    void passwordIsStoredHashed() throws Exception {
        authService.register(new RegisterRequest("hema", "secret123"));
        String file = Files.readString(tempDir.resolve("users.txt"));
        assertThat(file).doesNotContain("secret123").contains("$2");   // BCrypt hashes start with $2
    }

    @Test
    void duplicateAndWrongPasswordAreRejected() {
        authService.register(new RegisterRequest("hema", "secret123"));
        assertThatThrownBy(() -> authService.register(new RegisterRequest("hema", "other123")))
                .isInstanceOf(DuplicateUserException.class);
        assertThatThrownBy(() -> authService.login(new LoginRequest("hema", "wrong123")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = authService.register(new RegisterRequest("hema", "secret123")).token();
        assertThat(jwtService.parseToken(token + "x")).isNull();
    }
}
