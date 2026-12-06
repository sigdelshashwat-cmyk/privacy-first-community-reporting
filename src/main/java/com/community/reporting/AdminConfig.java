package com.community.reporting;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminConfig
{
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
        AdminRepository adminRepository)
    {
        return username ->
        {
            String passwordHash =
                adminRepository.findPasswordHash(username);

            if (passwordHash == null)
            {
                throw new UsernameNotFoundException(
                    "Administrator not found"
                );
            }

            return User.builder()
                .username(username)
                .password(passwordHash)
                .roles("ADMIN")
                .build();
        };
    }
}
