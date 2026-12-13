package com.articlecatalog.config;

import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.ActiveUserFilter;
import com.articlecatalog.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;
    private final UserRepository userRepository;
    private final String rememberMeKey;

    public SecurityConfig(UserService userService,
                          UserRepository userRepository,
                          @Value("${app.remember-me-key}") String rememberMeKey) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.rememberMeKey = rememberMeKey;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/css/**", "/js/**",
                                "/images/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("login")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/articles", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .rememberMe(rm -> rm
                        .key(rememberMeKey)
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(14 * 24 * 60 * 60)
                        .userDetailsService(userService)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("ARTICLE_SESSION", "remember-me")
                )
                // проверка активности аккаунта — до проверки прав доступа
                .addFilterBefore(new ActiveUserFilter(userRepository), AuthorizationFilter.class);

        return http.build();
    }
}