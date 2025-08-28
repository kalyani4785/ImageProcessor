package com.springboot.ImageProcessor.auth;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public static class RegisterRequest{
        @NotBlank public String username;
        @NotBlank public String password;
    }

    public static class LoginRequest {
        @NotBlank public String username;
        @NotBlank public String password;
    }

    public static class AuthResponse {
        public Long id;
        public  String username;
        public String token;
        public AuthResponse(Long id, String username, String token) {
            this.id = id;
            this.username = username;
            this.token = token;
        }
    }
}
