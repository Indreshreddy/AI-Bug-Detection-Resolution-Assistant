
package com.placement.bugassistant.service;

import com.placement.bugassistant.model.AppUser;
import com.placement.bugassistant.model.Role;
import com.placement.bugassistant.repository.UserRepository;
import com.placement.bugassistant.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(
            UserRepository users,
            PasswordEncoder encoder,
            JwtService jwt) {

        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public Object register(
            String name,
            String email,
            String password,
            Role role) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Name, email and password are required"
            );
        }

        if (password.length() < 8 || password.length() > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Password must contain between 8 and 72 characters"
            );
        }

        if (role == null || role == Role.ADMIN) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only Tester and Developer registration is allowed"
            );
        }

        String normalizedEmail =
            email.trim().toLowerCase(Locale.ROOT);

        if (users.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered"
            );
        }

        AppUser user = new AppUser();

        user.setFullName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);

        users.save(user);

        return Map.of(
            "token", jwt.generate(user.getEmail()),
            "id", user.getId(),
            "name", user.getFullName(),
            "email", user.getEmail(),
            "role", user.getRole()
        );
    }

    public Object login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        String normalizedEmail =
            email.trim().toLowerCase(Locale.ROOT);

        AppUser user = users.findByEmailIgnoreCase(normalizedEmail)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        if (!encoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        return Map.of(
            "token", jwt.generate(user.getEmail()),
            "id", user.getId(),
            "name", user.getFullName(),
            "email", user.getEmail(),
            "role", user.getRole()
        );
    }
}
