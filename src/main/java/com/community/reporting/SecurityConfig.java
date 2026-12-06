package com.community.reporting;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig
{
    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception
    {
        http.authorizeHttpRequests(auth -> auth

            .requestMatchers(HttpMethod.GET,
                "/", "/css/**", "/js/**").permitAll()

            .requestMatchers(HttpMethod.POST,
                "/complaints", "/report").permitAll()

            .requestMatchers(
                "/track", "/track/**").permitAll()

            .anyRequest().hasRole("ADMIN")
        )

        .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .defaultSuccessUrl("/admin", true)
            .failureUrl("/login?error")
            .permitAll()
        )

        .logout(logout -> logout
            .logoutSuccessUrl("/")
            .permitAll()
        );

        return http.build();
    }
}