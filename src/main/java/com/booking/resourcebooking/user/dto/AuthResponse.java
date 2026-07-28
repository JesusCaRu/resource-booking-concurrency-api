package com.booking.resourcebooking.user.dto;

/**
 * Data Transfer Object for authentication response containing JWT token details.
 */
public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private UserResponseDto user;

    public AuthResponse() {
    }

    public AuthResponse(String token, UserResponseDto user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public UserResponseDto getUser() {
        return user;
    }

    public void setUser(UserResponseDto user) {
        this.user = user;
    }
}
