package com.regulatrack.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security configuration:
 * Configures JWT filter chain, RBAC endpoint rules, CORS, password hashing, and error handlers.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final JwtAuthenticationEntryPoint authEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          JwtAuthenticationEntryPoint authEntryPoint,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authEntryPoint = authEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.disable())) // allow H2 console frames
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Admin specific
                        .requestMatchers("/api/users/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/rules/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/watchlist/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/audit-logs/**").hasAuthority("ROLE_ADMIN")

                        // Customer management: Branch Officer creates/updates; Admin can read
                        .requestMatchers(HttpMethod.GET, "/api/customers/**").hasAnyAuthority("ROLE_BRANCH_OFFICER", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/customers/**").hasAuthority("ROLE_BRANCH_OFFICER")
                        .requestMatchers(HttpMethod.PUT, "/api/customers/**").hasAuthority("ROLE_BRANCH_OFFICER")

                        // Transaction management
                        .requestMatchers(HttpMethod.POST, "/api/transactions/**").hasAuthority("ROLE_BRANCH_OFFICER")
                        .requestMatchers(HttpMethod.GET, "/api/transactions/**").hasAnyAuthority("ROLE_BRANCH_OFFICER", "ROLE_COMPLIANCE_OFFICER", "ROLE_ADMIN")

                        // Alert, Daily Summary and Regulatory Report management
                        .requestMatchers("/api/alerts/**").hasAnyAuthority("ROLE_COMPLIANCE_OFFICER", "ROLE_ADMIN")
                        .requestMatchers("/api/daily-summaries/**").hasAnyAuthority("ROLE_COMPLIANCE_OFFICER", "ROLE_ADMIN")
                        .requestMatchers("/api/reports/**").hasAuthority("ROLE_COMPLIANCE_OFFICER")

                        // Dashboard & general authenticated access
                        .requestMatchers("/api/dashboard/**").authenticated()
                        .anyRequest().authenticated()
                );

        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:3000", "http://127.0.0.1:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
