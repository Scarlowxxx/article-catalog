package com.articlecatalog.service;

import com.articlecatalog.exception.LoginAlreadyExistsException;
import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.AppUserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String rawLogin, String rawPassword) {
        String login = User.normalizeLogin(rawLogin);
        if (userRepository.existsByLogin(login)) {
            throw new LoginAlreadyExistsException(login);
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
        User user = User.create(login, passwordEncoder.encode(rawPassword), Role.USER);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String login = User.normalizeLogin(username);
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + login));
        return new AppUserPrincipal(user);
    }
}