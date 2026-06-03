package com.aiusage.tracking.config;

import com.aiusage.tracking.domain.entity.AdminUserEntity;
import com.aiusage.tracking.repository.AdminUserRepository;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public AdminBootstrapRunner(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        String email = appProperties.admin().bootstrapEmail();
        if (adminUserRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        Instant now = Instant.now();
        AdminUserEntity admin = new AdminUserEntity(
                UUID.randomUUID(),
                email,
                passwordEncoder.encode(appProperties.admin().bootstrapPassword()),
                now,
                now);
        adminUserRepository.save(admin);
        log.info("Bootstrapped admin user {}", email);
    }
}
