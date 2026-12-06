
package com.community.reporting;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Component
public class AdminInitializer implements CommandLineRunner
{
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public AdminInitializer(
        AdminRepository adminRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.admin.password:}") String adminPassword)
    {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args)
    {
        if (adminRepository.existsByUsername("admin"))
        {
            System.out.println("Administrator account already exists.");
            return;
        }

        if (adminPassword.isBlank())
        {
            throw new IllegalStateException(
                "ADMIN_PASSWORD is required for first-time setup."
            );
        }

        String passwordHash =
            passwordEncoder.encode(adminPassword);

        adminRepository.saveAdmin("admin", passwordHash);

        System.out.println("Administrator account created successfully.");
    }
}