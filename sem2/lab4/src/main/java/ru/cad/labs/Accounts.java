package ru.cad.labs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

@Configuration
public class Accounts {
    private final JdbcTemplate db;
    public Accounts(JdbcTemplate db) { this.db = db; }

    @Bean
    CommandLineRunner seed(BCryptPasswordEncoder encoder) {
        return args -> {
            create("user", "USER", "user-demo", encoder);
            create("moderator", "MODERATOR", "mod-demo", encoder);
            create("planner", "PLANNER", "plan-demo", encoder);
        };
    }

    private void create(String name, String role, String password, BCryptPasswordEncoder encoder) {
        db.update("INSERT INTO app_user(username,email,password_hash,role) VALUES (?,?,?,?) ON CONFLICT(username) DO NOTHING",
            name, name + "@example.test", encoder.encode(password), role);
    }

    @Bean
    UserDetailsService dbUsers() {
        return name -> db.query("SELECT username,password_hash,role FROM app_user WHERE username=?",
            (rs, row) -> User.withUsername(rs.getString(1)).password(rs.getString(2)).roles(rs.getString(3)).build(),
            name).stream().findFirst().orElseThrow(() -> new UsernameNotFoundException(name));
    }

    @EventListener
    public void recordLogin(AuthenticationSuccessEvent event) {
        var auth = event.getAuthentication();
        String ip = auth.getDetails() instanceof WebAuthenticationDetails details ? details.getRemoteAddress() : null;
        db.update("INSERT INTO login_history(user_id,ip_address) SELECT id,? FROM app_user WHERE username=?", ip, auth.getName());
    }
}
