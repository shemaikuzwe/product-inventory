package com.example.user_service.auth;

import com.example.user_service.entities.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    User signup(@RequestBody AuthDto authDto, HttpServletRequest request) {
        return this.authService.signup(authDto, request);
    }

    @PostMapping("/login")
    Map<String, String> login(@RequestBody LoginDto loginDto, HttpServletRequest request) {
        return this.authService.login(loginDto, request);
    }

    @GetMapping("/session")
    User session(Authentication authentication) {
        return this.authService.session(authentication);
    }

    @GetMapping("/logout")
    ResponseEntity<Void> logout(HttpServletRequest request) {
        this.authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
