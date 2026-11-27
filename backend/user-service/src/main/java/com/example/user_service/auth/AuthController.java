package com.example.user_service.auth;

import com.example.user_service.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    User signup(@RequestBody AuthDto authDto) {
        return this.authService.signup(authDto);
    }
}
