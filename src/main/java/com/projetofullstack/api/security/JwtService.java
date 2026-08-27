package com.projetofullstack.api.security;

import com.projetofullstack.api.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Responsável por gerar, assinar e validar os tokens JWT de acesso e refresh.
 */
@Service
public class JwtService {

    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final SecretKey chave;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-minutes}") long accessTokenExpirationMinutes,
            @Value("${app.jwt.refresh-token-expiration-days}") long refreshTokenExpirationDays
    ) {
        this.chave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationMs = accessTokenExpirationMinutes * 60 * 1000;
        this.refreshTokenExpirationMs = refreshTokenExpirationDays * 24 * 60 * 60 * 1000;
    }

    public String gerarAccessToken(Usuario usuario) {
        return construirToken(usuario, TYPE_ACCESS, accessTokenExpirationMs);
    }

    public String gerarRefreshToken(Usuario usuario) {
        return construirToken(usuario, TYPE_REFRESH, refreshTokenExpirationMs);
    }

    private String construirToken(Usuario usuario, String tipo, long expiracaoMs) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expiracaoMs);

        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim(CLAIM_TYPE, tipo)
                .claim("email", usuario.getEmail())
                .claim("nome", usuario.getNome())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave)
                .compact();
    }

    /**
     * Extrai o id do usuário (subject) contido no token, sem validar o tipo.
     */
    public Long extrairUsuarioId(String token) {
        Claims claims = extrairClaims(token);
        return Long.valueOf(claims.getSubject());
    }

    private String extrairTipo(String token) {
        return extrairClaims(token).get(CLAIM_TYPE, String.class);
    }

    private Claims extrairClaims(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isAccessTokenValido(String token) {
        return isTokenValido(token, TYPE_ACCESS);
    }

    public boolean isRefreshTokenValido(String token) {
        return isTokenValido(token, TYPE_REFRESH);
    }

    private boolean isTokenValido(String token, String tipoEsperado) {
        try {
            Claims claims = extrairClaims(token);
            String tipo = claims.get(CLAIM_TYPE, String.class);
            return tipoEsperado.equals(tipo) && claims.getExpiration().after(new Date());
        } catch (ExpiredJwtException | JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Extrai o token Bearer do cabeçalho Authorization da requisição, se presente.
     */
    public String extrairTokenDoHeader(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
