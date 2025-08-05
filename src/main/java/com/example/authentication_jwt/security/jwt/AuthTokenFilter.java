package com.example.authentication_jwt.security.jwt;

import java.io.IOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import com.example.authentication_jwt.security.config.SecurityConfiguration;
import com.example.authentication_jwt.security.userdetails.UserDetailsImpl;
import com.example.authentication_jwt.security.userdetails.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthTokenFilter extends OncePerRequestFilter{

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // verifica se o endpoint requer autenticação
        if(checkIfEndpointIsNotPublic(request)){
            try {
                String jwt = parseJwt(request); // tenta extrair o token do cabeçalho
                if (jwt != null && jwtUtils.validateToken(jwt)) {
                    String username = jwtUtils.getUserNameFromJwtToken(jwt); // pega o username
    
                    // carrega o user e cria a representaçao do usuario autenticado
                    UserDetailsImpl userDetails = userDetailsService.loadUserByUsername(username);
                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            userDetails.getUsername(),
                            null,
                            userDetails.getAuthorities());
                    // add detalhes da requisição
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    
                    // define o user como autenticado
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else{
                    throw new RuntimeException("O token está ausente.");
                }
            } catch (Exception e) {
                logger.error("Cannot set user authentication: {}", e.getMessage(), e);
            }
        }

        filterChain.doFilter(request, response); // continua a cadeia de filtros 
    }

    // Metodo auxiliar para extrair o token 
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (headerAuth != null) {
            return headerAuth.replace("Bearer ", ""); // Remove o "Bearer "
        }

        return null;
    }

    // Verifica se o endpoint requer autenticação antes de processar a requisição
    private boolean checkIfEndpointIsNotPublic(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        if (requestURI.startsWith("/h2-console")){
            return false;
        }
        return !Arrays.asList(SecurityConfiguration.ENDPOINTS_WITH_AUTHENTICATION_NOT_REQUIRED).contains(requestURI);
    }

}
