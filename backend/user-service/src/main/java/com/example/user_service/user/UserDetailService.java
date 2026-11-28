package com.example.user_service.user;

import com.example.user_service.entities.Account;
import com.example.user_service.entities.User;
import com.example.user_service.interfaces.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
class UserDetailService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = this.userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
        Account account = user.getAccounts().stream()
                .filter(acc -> "credential".equals(acc.getProvider()))
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("credential account not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(account.getPassword())
                .build();
    }
}
