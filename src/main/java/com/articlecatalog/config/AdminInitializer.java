package com.articlecatalog.config;

import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Создаёт администратора при первом запуске, чтобы было чем показать роль ADMIN. */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminLogin;
    private final String adminPassword;

    public AdminInitializer(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.login}") String adminLogin,
                            @Value("${app.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminLogin = adminLogin;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        String login = User.normalizeLogin(adminLogin);
        if (userRepository.existsByLogin(login)) {
            return;
        }
        userRepository.save(User.create(login, passwordEncoder.encode(adminPassword), Role.ADMIN));
        log.info("Создан администратор: {}", login);
    }
}