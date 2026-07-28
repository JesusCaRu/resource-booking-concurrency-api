package com.booking.resourcebooking.user.service;

import com.booking.resourcebooking.exception.EmailAlreadyExistsException;
import com.booking.resourcebooking.security.JwtTokenProvider;
import com.booking.resourcebooking.user.domain.Role;
import com.booking.resourcebooking.user.domain.User;
import com.booking.resourcebooking.user.domain.UserRepository;
import com.booking.resourcebooking.user.dto.AuthResponse;
import com.booking.resourcebooking.user.dto.LoginRequest;
import com.booking.resourcebooking.user.dto.RegisterRequest;
import com.booking.resourcebooking.user.dto.UserResponseDto;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service orchestrating user registration, credential validation, and JWT token issuance.
 *
 * @author Jesus
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Registers a new user with ROLE_USER authority.
     *
     * @param request registration request payload
     * @return UserResponseDto representing the created user
     */
    @Transactional
    public UserResponseDto register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("An account is already registered with email: " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(Role.ROLE_USER);

        User savedUser = userRepository.save(user);
        return UserResponseDto.fromEntity(savedUser);
    }

    /**
     * Authenticates user credentials and issues a JWT token.
     *
     * @param request login credentials payload
     * @return AuthResponse containing token and user profile details
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase().trim(),
                        request.getPassword()
                )
        );

        String token = tokenProvider.generateToken(authentication);
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow();

        return new AuthResponse(token, UserResponseDto.fromEntity(user));
    }
}
