package com.example.user_service.auth;

record AuthDto(
        String email,
        String name,
        String password
) {
}
