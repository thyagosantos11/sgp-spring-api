package com.projetofullstack.api.security;

import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.model.enums.StatusUsuario;
import com.projetofullstack.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Carrega os dados de um Usuario para o Spring Security, usando o e-mail
 * como "username". Usuários com status diferente de ATIVO ficam desabilitados
 * (o que impede o login via AuthenticationManager).
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));

        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getSenha())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .disabled(usuario.getStatus() != StatusUsuario.ATIVO)
                .build();
    }
}
