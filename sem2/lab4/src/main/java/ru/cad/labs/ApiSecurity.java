package ru.cad.labs;

import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class ApiSecurity {
    @Bean @Order(1)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api", "/api/**")
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.ignoringRequestMatchers(request ->
                "desktop".equals(request.getHeader("X-Task-Client"))))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("MODERATOR")
                .requestMatchers(HttpMethod.POST, "/api").hasAnyRole("USER","MODERATOR")
                .anyRequest().authenticated())
            .httpBasic(withDefaults()).build();
    }
}
