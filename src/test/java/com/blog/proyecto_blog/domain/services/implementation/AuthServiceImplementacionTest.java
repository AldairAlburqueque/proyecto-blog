package com.blog.proyecto_blog.domain.services.implementation;

import com.blog.proyecto_blog.application.usescases.dto.request.LoginRequest;
import com.blog.proyecto_blog.application.usescases.mappers.UserMapper;
import com.blog.proyecto_blog.domain.exceptions.InvalidCredentialsException;
import com.blog.proyecto_blog.infrastructure.JWTAuthenticationConfig;
import com.blog.proyecto_blog.infrastructure.database.repositories.RolRepository;
import com.blog.proyecto_blog.infrastructure.database.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplementacionTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JWTAuthenticationConfig jwtConfig;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImplementacion authService;

    @Test
    void shouldRejectLoginWhenCredentialsAreInvalid() {
        // Arrange
        LoginRequest request = new LoginRequest(
                "user@blog.com",
                "password-incorrecta"
        );

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        // Act + Assert
        assertThatThrownBy(() -> authService.loginService(request))
                .isInstanceOf(InvalidCredentialsException.class);

        // No se busca usuario ni se genera token tras fallar la authenticacion.
        verifyNoInteractions(userRepository, jwtConfig);
    }
}
