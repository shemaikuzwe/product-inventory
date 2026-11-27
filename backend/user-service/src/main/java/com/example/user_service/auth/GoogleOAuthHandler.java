package com.example.user_service.auth;

import com.example.user_service.entities.Account;
import com.example.user_service.entities.User;
import com.example.user_service.interfaces.AccountRepository;
import com.example.user_service.interfaces.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GoogleOAuthHandler  implements AuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    User findOrCreate(String googleSubject, String email, String name) {
        Optional<Account> existingAccount = this.accountRepository.findAccountByAccountId(googleSubject);
        if (existingAccount.isPresent()) {
            Account account = existingAccount.get();
            return userRepository.findById(account.getUserId())
                    .orElseThrow(() -> new IllegalStateException("Linked user not found"));
        }
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(new User(name, email)));

        accountRepository.save(
                new Account("google", null, user.getId(), googleSubject)
        );

        return user;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken auth2AuthenticationToken=(OAuth2AuthenticationToken) authentication;
        OAuth2User googleUser=auth2AuthenticationToken.getPrincipal();

        String sub=googleUser.getAttribute("sub");
        String email=googleUser.getAttribute("email");
        String name=googleUser.getAttribute("name");
        boolean emailVerified = Boolean.TRUE.equals(googleUser.getAttribute("email_verified"));

        if (sub == null || email == null || !emailVerified) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Google account needs a verified email");
            return;
        }
        this.findOrCreate(sub, email, name);

        String FRONTEND_URL = "http://localhost:3000";
        response.sendRedirect(FRONTEND_URL);
    }
}
