package com.articlecatalog.service;

import com.articlecatalog.exception.LoginAlreadyExistsException;
import com.articlecatalog.exception.UserNotFoundException;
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

import java.util.List;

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

    // ---------- Административные операции (п. 11.1, пункт 8) ----------

    @Transactional(readOnly = true)
    public List<User> listAll() {
        return userRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long countAdmins() {
        return userRepository.countByRole(Role.ADMIN);
    }

    @Transactional
    public void changeRole(Long userId, Role role, AppUserPrincipal actingAdmin) {
        User user = requireUser(userId);
        requireNotSelf(user, actingAdmin, "Нельзя изменять собственную роль");
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional
    public void setEnabled(Long userId, boolean enabled, AppUserPrincipal actingAdmin) {
        User user = requireUser(userId);
        if (!enabled) {
            requireNotSelf(user, actingAdmin, "Нельзя заблокировать собственный аккаунт");
        }
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    private User requireUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void requireNotSelf(User target, AppUserPrincipal actingAdmin, String message) {
        if (target.getId().equals(actingAdmin.getId())) {
            throw new IllegalArgumentException(message);
        }
    }
}