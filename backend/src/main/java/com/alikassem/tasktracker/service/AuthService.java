
package com.alikassem.tasktracker.service;

import com.alikassem.tasktracker.dto.LoginRequest;
import com.alikassem.tasktracker.dto.LoginResponse;
import com.alikassem.tasktracker.dto.RegisterRequest;
import com.alikassem.tasktracker.dto.RegisterResponse;
import com.alikassem.tasktracker.entity.User;
import com.alikassem.tasktracker.exception.EmailAlreadyRegisteredException;
import com.alikassem.tasktracker.repository.UserRepository;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private static final String EMAIL_UNIQUE_CONSTRAINT = "users_email_key";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;

        // Generate one valid BCrypt hash for unknown-email comparisons.
        this.dummyHash = passwordEncoder.encode(
                "dummy-password-never-used"
        );
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        User user = new User(
                email,
                passwordEncoder.encode(request.password())
        );

        try {
            // Flush immediately so PostgreSQL checks the UNIQUE constraint.
            User savedUser = userRepository.saveAndFlush(user);

            return new RegisterResponse(
                    savedUser.getId(),
                    savedUser.getEmail()
            );

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateEmail(exception)) {
                throw new EmailAlreadyRegisteredException();
            }

            // Do not hide unrelated database errors.
            throw exception;
        }
    }

    public LoginResponse login(LoginRequest request) {

        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email).orElse(null);

        // Always perform BCrypt comparison, even for unknown emails.
        String hashToCheck = user != null
                ? user.getPasswordHash()
                : dummyHash;

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                hashToCheck
        );

        if (user == null || !passwordMatches) {
            throw new BadCredentialsException(
                    "Invalid email or password."
            );
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail()
        );

        return new LoginResponse(
                token,
                "Bearer",
                900
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isDuplicateEmail(
            DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {
                return EMAIL_UNIQUE_CONSTRAINT.equals(
                        violation.getConstraintName()
                );
            }

            cause = cause.getCause();
        }

        return false;
    }
}
