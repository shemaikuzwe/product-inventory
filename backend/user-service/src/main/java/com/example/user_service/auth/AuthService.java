package com.example.user_service.auth;

import com.example.user_service.entities.Account;
import com.example.user_service.entities.User;
import com.example.user_service.interfaces.AccountRepository;
import com.example.user_service.interfaces.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;


@Service
@RequiredArgsConstructor
class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final RabbitTemplate rabbitTemplate;


    @Transactional
    User signup(AuthDto authDto, HttpServletRequest request) {
        if (this.userRepository.findByEmail(authDto.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email already exists");
        User user = this.userRepository.save(new User(authDto.name(), authDto.email()));
        String hashedPassword = this.passwordEncoder.encode(authDto.password());
        Account account = this.accountRepository.save(new Account("credential", hashedPassword, user.getId(), null));
        user.getAccounts().add(account);

        var auth = this.authenticate(authDto.email(), authDto.password());
        this.createSession(auth, request);
        this.rabbitTemplate.convertAndSend("notifications", "sendWelcomeNotification", new NotificationDto(user.getEmail(), user.getName()));
        return user;

    }

    Map<String, String> login(LoginDto loginDto, HttpServletRequest request) {
        var auth = this.authenticate(loginDto.email(), loginDto.password());
        this.createSession(auth, request);
        return Map.of("message", "user logged in");
    }

    private void createSession(Authentication authentication, HttpServletRequest request) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );
    }

    private Authentication authenticate(String email, String password) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
    }

    User session(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "not authenticated");
        }

        return this.userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user not found"));
    }

    void logout(HttpServletRequest request) {
        HttpSession session = request.getSession();
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
    }
}
