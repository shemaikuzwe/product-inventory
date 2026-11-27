package com.example.user_service.auth;

import com.example.user_service.entities.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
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
}
