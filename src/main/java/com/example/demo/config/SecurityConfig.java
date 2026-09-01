package com.example.demo.config;
import org.springframework.http.HttpMethod;
import com.example.demo.security.JwtAuthenticationFilter;
import com.example.demo.service.CustomUserDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService,
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/auth/**").permitAll()
                    .requestMatchers("/swagger-ui/**").permitAll()
                    .requestMatchers("/v3/api-docs/**").permitAll()
            
                    // Resources
                    .requestMatchers(HttpMethod.GET, "/resources/**")
                    .hasAnyRole("USER", "ADMIN")
            
                    .requestMatchers(HttpMethod.POST, "/resources/**")
                    .hasRole("ADMIN")
            
                    .requestMatchers(HttpMethod.PUT, "/resources/**")
                    .hasRole("ADMIN")
            
                    .requestMatchers(HttpMethod.DELETE, "/resources/**")
                    .hasRole("ADMIN")
                    // Reservations
.requestMatchers(HttpMethod.POST, "/reservations")
.hasAnyRole("USER", "ADMIN")

.requestMatchers(HttpMethod.GET, "/reservations")
.hasAnyRole("USER", "ADMIN")

.requestMatchers(HttpMethod.GET, "/reservations/**")
.hasAnyRole("USER", "ADMIN")
.requestMatchers(HttpMethod.PUT, "/reservations/**")
.hasAnyRole("USER", "ADMIN")
.requestMatchers(HttpMethod.DELETE, "/reservations/**")
.hasAnyRole("USER", "ADMIN")
.requestMatchers(HttpMethod.PATCH, "/reservations/*/status")
.hasRole("ADMIN")
            
                    .anyRequest().authenticated()
            )

                .authenticationProvider(authenticationProvider())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}