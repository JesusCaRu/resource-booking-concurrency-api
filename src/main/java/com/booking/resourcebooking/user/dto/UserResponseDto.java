package com.booking.resourcebooking.user.dto;

import com.booking.resourcebooking.user.domain.Role;
import com.booking.resourcebooking.user.domain.User;

/**
 * Data Transfer Object representing user information without sensitive credentials.
 */
public class UserResponseDto {

    private Long id;
    private String email;
    private String fullName;
    private Role role;

    public UserResponseDto() {
    }

    public UserResponseDto(Long id, String email, String fullName, Role role) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public static UserResponseDto fromEntity(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
