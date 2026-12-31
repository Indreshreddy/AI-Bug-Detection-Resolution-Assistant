
package com.placement.bugassistant.controller;

import com.placement.bugassistant.service.AuthService;
import com.placement.bugassistant.service.CurrentUser;
import com.placement.bugassistant.model.AppUser;
import com.placement.bugassistant.model.Role;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final CurrentUser current;

    public AuthController(AuthService auth, CurrentUser current) {
        this.auth = auth;
        this.current = current;
    }

    record Register(
        @NotBlank
        @Size(max = 100)
        String fullName,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotNull
        Role role
    ) {}

    record Login(
        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        String password
    ) {}

    @PostMapping("/register")
    public Object register(@Valid @RequestBody Register r) {
        return auth.register(
            r.fullName(),
            r.email(),
            r.password(),
            r.role()
        );
    }

    @PostMapping("/login")
    public Object login(@Valid @RequestBody Login r) {
        return auth.login(r.email(), r.password());
    }

    @GetMapping("/me")
    public Object me() {
        AppUser u = current.get();

        return Map.of(
            "id", u.getId(),
            "name", u.getFullName(),
            "email", u.getEmail(),
            "role", u.getRole()
        );
    }
}
