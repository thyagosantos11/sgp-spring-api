package com.projetofullstack.api.service;

import com.projetofullstack.api.dto.UsuarioDTO;
import com.projetofullstack.api.dto.request.LoginRequest;
import com.projetofullstack.api.dto.request.RegistroUsuarioRequest;
import com.projetofullstack.api.dto.response.RefreshResponse;
import com.projetofullstack.api.dto.response.TokenResponse;
import com.projetofullstack.api.exception.ConflictException;
import com.projetofullstack.api.exception.ResourceNotFoundException;
import com.projetofullstack.api.exception.UsuarioNaoAtivoException;
import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.model.enums.StatusUsuario;
import com.projetofullstack.api.repository.UsuarioRepository;
import com.projetofullstack.api.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UsuarioDTO registrar(RegistroUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictException("E-mail já cadastrado");
        }
        if (usuarioRepository.existsByCpf(request.cpf())) {
            throw new ConflictException("CPF já cadastrado");
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .cpf(request.cpf())
                .email(request.email())
                .senha(passwordEncoder.encode(request.senha()))
                .dataNascimento(request.dataNascimento())
                .status(StatusUsuario.ATIVO)
                .build();

        return usuarioRepository.save(usuario).toDTO();
    }

    /**
     * Autentica o usuário delegando ao AuthenticationManager do Spring Security
     * (que usa {@link com.projetofullstack.api.security.CustomUserDetailsService}
     * e o {@link PasswordEncoder} configurados). Usuários com status diferente
     * de ATIVO são tratados como "disabled" pelo UserDetailsService, resultando
     * em DisabledException, convertida aqui em UsuarioNaoAtivoException (403).
     * Credenciais inválidas resultam em BadCredentialsException (401),
     * tratada de forma centralizada pelo GlobalExceptionHandler.
     */
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.senha())
            );
        } catch (DisabledException ex) {
            throw new UsuarioNaoAtivoException(
                    "Usuário com status " + usuario.getStatus() + ", acesso negado");
        }

        String accessToken = jwtService.gerarAccessToken(usuario);
        String refreshToken = jwtService.gerarRefreshToken(usuario);

        return new TokenResponse(accessToken, refreshToken, usuario.toDTO());
    }

    @Transactional(readOnly = true)
    public RefreshResponse refresh(HttpServletRequest request) {
        String token = jwtService.extrairTokenDoHeader(request);
        if (token == null || !jwtService.isRefreshTokenValido(token)) {
            throw new BadCredentialsException("Refresh token ausente ou inválido");
        }

        Long usuarioId = jwtService.extrairUsuarioId(token);
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        return new RefreshResponse(jwtService.gerarAccessToken(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioDTO me(Usuario usuarioAutenticado) {
        Usuario usuario = usuarioRepository.findById(usuarioAutenticado.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        return usuario.toDTO();
    }
}
