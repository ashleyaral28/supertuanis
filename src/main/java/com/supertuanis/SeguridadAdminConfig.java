package com.supertuanis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadAdminConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(
                                "/carrito/**",
                                "/compra/**",
                                "/mis-pedidos/**"
                        ).authenticated()
                        .anyRequest().permitAll()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )

                // Mantener habilitada la protección CSRF
                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                new org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository()
                        )
                )

                .build();
    }
}
