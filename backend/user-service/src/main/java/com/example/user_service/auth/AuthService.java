package com.example.user_service.auth;

import com.example.user_service.entities.Account;
import com.example.user_service.entities.User;
import com.example.user_service.interfaces.AccountRepository;
import com.example.user_service.interfaces.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    User signup(AuthDto authDto) {
        this.userRepository.findByEmail(authDto.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "email already exists"));
        User user = this.userRepository.save(new User(authDto.name(), authDto.email()));
        String hashedPassword = this.passwordEncoder.encode(authDto.password());
        this.accountRepository.save(new Account("credential", hashedPassword, user.getId()));
        return user;
    }

}
