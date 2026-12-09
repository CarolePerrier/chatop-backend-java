package com.chatop.service;

import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.chatop.dto.AuthResponse;
import com.chatop.dto.LoginRequest;
import com.chatop.dto.RegisterRequest;
import com.chatop.dto.UserResponse;
import com.chatop.entity.User;
import com.chatop.exception.InvalidCredentialsException;
import com.chatop.repository.UserRepository;
import com.chatop.security.JwtService;

@Service
@Transactional
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            LOGGER.warn("Inscription refusée : email déjà utilisé");
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            LOGGER.warn("Inscription refusée : longueur du mot de passe invalide");
            throw new IllegalArgumentException("Le mot de passe est trop long");
        }

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser);

        LOGGER.info("Inscription utilisateur traitée : userId={}", savedUser.getId());

        return new AuthResponse(token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> {
                    LOGGER.warn("Authentification refusée : identifiants incorrects");
                    return new InvalidCredentialsException();
                });

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(request.password(), user.getPassword())) {

            LOGGER.warn("Authentification refusée : identifiants incorrects");
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

        LOGGER.info("Authentification réussie : userId={}", user.getId());

        return new AuthResponse(token);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Integer userId) {

        LOGGER.debug("Consultation du profil : userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"));

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

}
