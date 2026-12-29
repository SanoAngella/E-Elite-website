package com.elitemedical.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Lets a separately-hosted frontend (e.g. a React app on its own origin)
     * call the public API from the browser. Only applied to /api/** below.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${elitemedical.cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Accept"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AdminLogin login, CorsConfigurationSource corsConfigurationSource)
            throws Exception {
        http
                .authenticationManager(login)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                // The public API is stateless JSON consumed by a separate frontend,
                // so it is exempt from session-based CSRF protection.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/orders", "/api/quote-requests"))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(policy -> policy.policy(ReferrerPolicy.NO_REFERRER))
                        .contentSecurityPolicy(policy -> policy.policyDirectives(
                                "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; "
                                + "form-action 'self'; img-src 'self' https: data:; style-src 'self' 'unsafe-inline'")))

                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/api/categories", "/api/products", "/api/products/{id:[0-9]+}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/orders", "/api/quote-requests").permitAll()
                        .requestMatchers("/api/**").denyAll()
                        .requestMatchers(HttpMethod.GET, "/admin/login", "/css/**", "/js/**", "/images/**",
                                "/uploads/products/images/*", "/uploads/products/spec-sheets/*").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll()
                )
                .formLogin(form -> form
                        .authenticationDetailsSource(request -> new AdminLogin.LoginDetails(
                                request.getRemoteAddr(), request.getParameter("code")))
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .defaultSuccessUrl("/admin/dashboard", true)
                        .failureUrl("/admin/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .addLogoutHandler((request, response, auth) -> {
                            if (auth != null) org.slf4j.LoggerFactory.getLogger("admin.audit")
                                    .info("event=logout actor={}", AdminLogin.actor(auth.getName()));
                        })
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout")
                        .permitAll()
                )
                // The public API has no session, but Spring Security still needs a
                // session for the admin panel's form login - default policy covers both.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

        return http.build();
    }
}
