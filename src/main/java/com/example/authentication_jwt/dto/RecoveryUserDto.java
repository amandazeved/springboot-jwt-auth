package com.example.authentication_jwt.dto;

import java.util.List;
import com.example.authentication_jwt.model.Role;

public record RecoveryUserDto(
    Long id,
    String email,
    List<Role> roles
) {

}
