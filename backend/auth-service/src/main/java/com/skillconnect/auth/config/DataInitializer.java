package com.skillconnect.auth.config;

import com.skillconnect.auth.entity.Role;
import com.skillconnect.auth.entity.User;
import com.skillconnect.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds one ADMIN and one demo STUDENT account on first start so the application can be
 * demonstrated immediately. Disable with skillconnect.seed.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "skillconnect.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String studentEmail;
    private final String studentPassword;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${skillconnect.seed.admin-email}") String adminEmail,
                           @Value("${skillconnect.seed.admin-password}") String adminPassword,
                           @Value("${skillconnect.seed.student-email}") String studentEmail,
                           @Value("${skillconnect.seed.student-password}") String studentPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.studentEmail = studentEmail;
        this.studentPassword = studentPassword;
    }

    @Override
    public void run(String... args) {
        createIfMissing("System Administrator", adminEmail, adminPassword, Role.ADMIN);
        createIfMissing("Demo Student", studentEmail, studentPassword, Role.STUDENT);
    }

    private void createIfMissing(String name, String email, String rawPassword, Role role) {
        if (!userRepository.existsByEmailIgnoreCase(email)) {
            userRepository.save(new User(name, email, passwordEncoder.encode(rawPassword), role));
            log.info("Seeded {} account: {}", role, email);
        }
    }
}
