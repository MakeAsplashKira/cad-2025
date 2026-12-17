package ru.cad.labs;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    @Bean
    BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain web(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/updateTask/**", "/deleteTask/**").hasRole("MODERATOR")
            .requestMatchers("/deadline/**").hasAnyRole("PLANNER", "MODERATOR")
            .requestMatchers("/addTask").hasAnyRole("USER", "MODERATOR")
            .anyRequest().authenticated()).formLogin(withDefaults()).build();
    }
}
