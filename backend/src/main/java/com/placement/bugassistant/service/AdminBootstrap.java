
package com.placement.bugassistant.service;

import com.placement.bugassistant.model.AppUser;
import com.placement.bugassistant.model.Role;
import com.placement.bugassistant.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${ADMIN_BOOTSTRAP_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_BOOTSTRAP_PASSWORD:}")
    private String adminPassword;

    @Value("${ADMIN_BOOTSTRAP_NAME:}")
    private String adminName;

    public AdminBootstrap(
            UserRepository users,
            PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        if (adminEmail.isBlank()
                || adminPassword.isBlank()
                || adminName.isBlank()) {
            return;
        }

        if (adminPassword.length() < 12
                || adminPassword.length() > 72) {
            throw new IllegalStateException(
                "Bootstrap admin password must be 12-72 characters"
            );
        }

        var existing = users.findByEmailIgnoreCase(adminEmail.trim());

        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException(
                    "Bootstrap email already belongs to a non-admin user"
                );
            }
            return;
        }

        AppUser admin = new AppUser();
        admin.setFullName(adminName.trim());
        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setPasswordHash(encoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);

        users.save(admin);
    }
}
