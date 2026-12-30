package com.payroll.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payroll.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    AuthenticationManager authenticationManager;

    @Test
    void authenticatesAndIssuesToken() {
        when(authenticationManager.authenticate(any())).thenReturn(
                UsernamePasswordAuthenticationToken.authenticated("admin", null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        JwtService jwtService = new JwtService(new ObjectMapper(),
                "test-secret-that-is-at-least-32-characters", 3600);

        String token = new AuthController(authenticationManager, jwtService)
                .login(new AuthController.LoginRequest("admin", "password")).token();

        assertThat(jwtService.verify(token).username()).isEqualTo("admin");
        assertThat(jwtService.verify(token).role()).isEqualTo("ADMIN");
    }

    @Test
    void returnsUnauthorizedForInvalidCredentials() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad credentials"));

        AuthController controller = new AuthController(authenticationManager,
                new JwtService(new ObjectMapper(), "test-secret-that-is-at-least-32-characters", 3600));
        assertThatThrownBy(() -> controller.login(new AuthController.LoginRequest("admin", "wrong")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }
}
