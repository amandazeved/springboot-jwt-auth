package com.example.authentication_jwt.security.jwt;

import java.security.Key;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.authentication_jwt.security.userdetails.UserDetailsImpl;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${api.app.jwtSecret}")
    private String jwtSecret;

    @Value("${api.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    public String generateToken(Authentication authentication) {
        // extrai os dados do usuario autenticado
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()
            .setSubject(userPrincipal.getUsername())
            .setIssuedAt(new Date()) // data de emissao
            .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs)) // quando vai expirar o token
            .signWith(key(), SignatureAlgorithm.HS256) // assina com a chave secreta
            .compact();
    }

    // Gera uma chave criptografica segura a partir da chave secreta
    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(key()) // define a chave secreta para verificar a assinatura
            .build()
            .parseClaimsJws(token) // faz parsing e valida a assinatura do token
            .getBody() // pega o corpo (claims) do token
            .getSubject(); // retorna o subject (que antes foi colocado o username nele)
    }
    
    public boolean validateToken(String authToken){
        try {
            Jwts.parserBuilder()
                .setSigningKey(key()) // define a chave para validar a assinatura
                .build()
                .parse(authToken); // valida a estrutura, assinatura e expiraçao do token
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }

        return false;
    }

}
