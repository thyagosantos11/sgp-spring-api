package com.projetofullstack.api.controller;

import com.projetofullstack.api.dto.UsuarioDTO;
import com.projetofullstack.api.dto.request.LoginRequest;
import com.projetofullstack.api.dto.request.RegistroUsuarioRequest;
import com.projetofullstack.api.dto.response.RefreshResponse;
import com.projetofullstack.api.dto.response.TokenResponse;
import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "auth", description = "Autenticação e emissão de tokens JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    @Operation(summary = "Cria (registra) um novo usuário no sistema")
    public ResponseEntity<UsuarioDTO> registrar(@Valid @RequestBody RegistroUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica um usuário e retorna um par de tokens JWT (access e refresh)")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Gera um novo access token a partir de um refresh token válido, "
            + "enviado no cabeçalho Authorization: Bearer <refreshToken>")
    public ResponseEntity<RefreshResponse> refresh(HttpServletRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Retorna os dados do usuário autenticado a partir do token JWT")
    public ResponseEntity<UsuarioDTO> me(@AuthenticationPrincipal Usuario usuarioAutenticado) {
        return ResponseEntity.ok(authService.me(usuarioAutenticado));
    }
}
