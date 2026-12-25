package com.krikbuzz.config;

import com.krikbuzz.model.Match;
import com.krikbuzz.model.User;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Ensures the seeded admin account password matches the documented default
 * (without mutating Flyway V1 checksums) and that the live demo match exists.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@krikbuzz.com}")
    private String adminEmail;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository,
                           MatchRepository matchRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            User admin = userRepository.findByEmail(adminEmail).orElse(null);
            if (admin == null) {
                admin = new User(adminEmail, passwordEncoder.encode(adminPassword), "Admin User", "ROLE_ADMIN");
                userRepository.save(admin);
            } else {
                boolean updated = false;
                if (!passwordEncoder.matches(adminPassword, admin.getPasswordHash())) {
                    admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                    updated = true;
                }
                if (!"ROLE_ADMIN".equals(admin.getRole())) {
                    admin.setRole("ROLE_ADMIN");
                    updated = true;
                }
                if (updated) {
                    admin.setUpdatedAt(Instant.now());
                    userRepository.save(admin);
                }
            }

            if (matchRepository.findById("demo").isEmpty()) {
                Match demo = new Match("demo", "Demo Match: Team A vs Team B", "Team A", "Team B");
                demo.setStatus("LIVE");
                demo.setCurrentInnings(1);
                demo.setNextSeq(1);
                demo.setOversLimit(20);
                matchRepository.save(demo);
            }
        } catch (Exception e) {
            System.err.println("DataInitializer skipped: " + e.getMessage());
        }
    }
}
