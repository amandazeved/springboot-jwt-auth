package com.example.authentication_jwt.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.authentication_jwt.dto.CreateUserDto;
import com.example.authentication_jwt.dto.LoginUserDto;
import com.example.authentication_jwt.dto.RecoveryJwtTokenDto;
import com.example.authentication_jwt.model.Role;
import com.example.authentication_jwt.model.User;
import com.example.authentication_jwt.repositories.UserRepository;
import com.example.authentication_jwt.security.config.SecurityConfiguration;
import com.example.authentication_jwt.security.jwt.JwtUtils;

@Service
public class UserService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityConfiguration securityConfiguration;

    // Método para autenticar user
    public RecoveryJwtTokenDto authenticateUser(LoginUserDto loginUserDto){
        // criar um obj de autenticaçao com email e senha
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
            new UsernamePasswordAuthenticationToken(loginUserDto.email(), loginUserDto.password());
        // Autentica o user com as credenciais
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        // gera o token para o user
        return new RecoveryJwtTokenDto(jwtUtils.generateToken(authentication));

    }

    // Método para criar o user
    public void createUser(CreateUserDto createUserDto){
        User newUser = User.builder()
                .email(createUserDto.email())
                .password(securityConfiguration.passwordEncoder().encode(createUserDto.password()))
                .roles(List.of(Role.builder().name(createUserDto.role()).build()))
                .build();
        
        userRepository.save(newUser);
    }

}
