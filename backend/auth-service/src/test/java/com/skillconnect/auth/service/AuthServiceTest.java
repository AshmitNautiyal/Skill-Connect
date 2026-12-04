package com.skillconnect.auth.service;

import com.skillconnect.auth.dto.AuthResponse;
import com.skillconnect.auth.dto.LoginRequest;
import com.skillconnect.auth.dto.RegisterRequest;
import com.skillconnect.auth.entity.Role;
import com.skillconnect.auth.entity.User;
import com.skillconnect.auth.repository.UserRepository;
import com.skillconnect.common.exception.DuplicateResourceException;
import com.skillconnect.common.exception.InvalidCredentialsException;
import com.skillconnect.common.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for AuthService with a mocked repository (Mockito). */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService("test-secret-key-for-unit-tests-only-0123456789", 60_000);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerHashesPasswordAndAssignsStudentRole() {
        when(userRepository.existsByEmailIgnoreCase("ravi@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        AuthResponse response = authService.register(new RegisterRequest(" Ravi ", "Ravi@Example.com", "secret123"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("ravi@example.com");
        assertThat(saved.getValue().getName()).isEqualTo("Ravi");
        assertThat(saved.getValue().getRole()).isEqualTo(Role.STUDENT);
        assertThat(saved.getValue().getPassword()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", saved.getValue().getPassword())).isTrue();
        assertThat(jwtService.parseToken(response.token()).id()).isEqualTo(10L);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("ravi@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Ravi", "ravi@example.com", "secret123")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginFailsWithWrongPassword() {
        User user = new User("Ravi", "ravi@example.com", passwordEncoder.encode("secret123"), Role.STUDENT);
        user.setId(1L);
        when(userRepository.findByEmailIgnoreCase("ravi@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ravi@example.com", "wrong1")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(AuthService.INVALID_CREDENTIALS);
    }

    @Test
    void loginFailsForUnknownEmail() {
        when(userRepository.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost@example.com", "secret123")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        User user = new User("Admin", "admin@example.com", passwordEncoder.encode("Admin@123"), Role.ADMIN);
        user.setId(2L);
        when(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("admin@example.com", "Admin@123"));

        assertThat(response.user().role()).isEqualTo("ADMIN");
        assertThat(jwtService.parseToken(response.token()).isAdmin()).isTrue();
    }
}
