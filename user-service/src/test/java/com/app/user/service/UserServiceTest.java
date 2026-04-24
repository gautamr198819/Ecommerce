package com.app.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.app.common.exception.ResourceNotFoundException;
import com.app.user.dto.AuthResponse;
import com.app.user.dto.UserRequest;
import com.app.user.dto.UserResponse;
import com.app.user.entity.UserAccount;
import com.app.user.repository.UserRepository;
import com.app.user.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    private UserRequest request;

    @BeforeEach
    void setUp() {
        request = new UserRequest();
        request.setUsername("nawaz");
        request.setPassword("secret123");
        request.setEmail("nawaz@example.com");
    }

    @Test
    void createUserShouldEncodePasswordAndReturnResponse() {
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });

        UserResponse response = userService.createUser(request);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("encoded-password");
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getUsername()).isEqualTo("nawaz");
        assertThat(response.getEmail()).isEqualTo("nawaz@example.com");
    }

    @Test
    void getByIdShouldReturnMappedResponse() {
        UserAccount user = new UserAccount();
        user.setId(5L);
        user.setUsername("demo");
        user.setEmail("demo@example.com");
        user.setRole("USER");

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(5L);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getUsername()).isEqualTo("demo");
        assertThat(response.getRole()).isEqualTo("USER");
    }

    @Test
    void getByIdShouldThrowWhenUserMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void generateTokenShouldDelegateToJwtService() {
        when(jwtService.generateToken("demo")).thenReturn("jwt-token");

        AuthResponse response = userService.generateToken("demo");

        assertThat(response.getToken()).isEqualTo("jwt-token");
    }
}

