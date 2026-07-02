package com.aipo.bookstoremanager.config;

import com.aipo.bookstoremanager.model.Role;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@ConditionalOnProperty(
        name = "bookstore.bootstrap.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class BootstrapAdminConfig implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(BootstrapAdminConfig.class);

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminName;

    public BootstrapAdminConfig(UserAccountRepository userRepository,
                                PasswordEncoder passwordEncoder,
                                @Value("${bookstore.bootstrap.admin-email}") String adminEmail,
                                @Value("${bookstore.bootstrap.admin-password}") String adminPassword,
                                @Value("${bookstore.bootstrap.admin-name}") String adminName) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminName = adminName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            return;
        }

        UserAccount admin = new UserAccount();
        admin.setEmail(normalizedEmail);
        admin.setFullName(adminName.trim());
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
        LOGGER.warn("Created bootstrap admin account: {}. Change ADMIN_PASSWORD before production use.",
                normalizedEmail);
    }
}
