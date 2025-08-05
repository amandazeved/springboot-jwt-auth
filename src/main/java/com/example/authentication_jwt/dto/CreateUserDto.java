package com.example.authentication_jwt.dto;

import com.example.authentication_jwt.enums.ERole;

public record CreateUserDto(
    String email,
    String password,
    ERole role
) {
}
