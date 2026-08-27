package com.projetofullstack.api.security;

import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.model.enums.StatusUsuario;
import com.projetofullstack.api.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Filtro que intercepta cada requisição, valida um eventual access token JWT
 * presente no cabeçalho Authorization e, se válido, autentica o usuário no
 * contexto de segurança do Spring. Requisições sem token, ou com token
 * inválido, simplesmente seguem sem autenticação — cabe à configuração de
 * segurança decidir se a rota exige ou não autenticação.
 *
 * Observação: esta classe NÃO é anotada com @Component propositalmente.
 * Ela é registrada manualmente como bean dentro de {@link com.projetofullstack.api.config.SecurityConfig}
 * e inserida na cadeia de filtros do Spring Security — isso evita que o
 * Spring Boot também a registre automaticamente como um filtro de servlet
 * global (o que causaria dupla execução por requisição).
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String token = jwtService.extrairTokenDoHeader(request);

        if (token != null && jwtService.isAccessTokenValido(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            Long usuarioId = jwtService.extrairUsuarioId(token);
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);

            if (usuarioOpt.isPresent() && usuarioOpt.get().getStatus() == StatusUsuario.ATIVO) {
                Usuario usuario = usuarioOpt.get();
                List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(usuario, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
