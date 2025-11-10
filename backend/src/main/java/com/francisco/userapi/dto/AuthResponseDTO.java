package com.francisco.userapi.dto;

public class AuthResponseDTO {

    private final String token;
    private final  String role;

    public AuthResponseDTO(String token, String role) {
        this.token = token;
        this.role = role;
    }

    // Getters
    public String getToken() { return token; }
    public String getRole() { return role; }
}
