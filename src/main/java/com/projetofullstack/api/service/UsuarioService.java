package com.projetofullstack.api.service;

import com.projetofullstack.api.dto.UsuarioDTO;
import com.projetofullstack.api.dto.request.UsuarioCreateRequest;
import com.projetofullstack.api.dto.request.UsuarioUpdateRequest;
import com.projetofullstack.api.exception.ConflictException;
import com.projetofullstack.api.exception.ResourceNotFoundException;
import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.model.enums.StatusUsuario;
import com.projetofullstack.api.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<UsuarioDTO> listar(String status, Pageable pageable) {
        Specification<Usuario> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), StatusUsuario.valueOf(status)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return usuarioRepository.findAll(spec, pageable).map(Usuario::toDTO);
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Long id) {
        return buscarEntidadePorId(id).toDTO();
    }

    @Transactional(readOnly = true)
    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }

    @Transactional
    public UsuarioDTO criar(UsuarioCreateRequest request) {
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
                .status(request.status() != null ? StatusUsuario.valueOf(request.status()) : StatusUsuario.ATIVO)
                .build();

        return usuarioRepository.save(usuario).toDTO();
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscarEntidadePorId(id);

        if (request.email() != null && !request.email().equals(usuario.getEmail())) {
            if (usuarioRepository.existsByEmail(request.email())) {
                throw new ConflictException("E-mail já cadastrado");
            }
            usuario.setEmail(request.email());
        }
        if (request.cpf() != null && !request.cpf().equals(usuario.getCpf())) {
            if (usuarioRepository.existsByCpf(request.cpf())) {
                throw new ConflictException("CPF já cadastrado");
            }
            usuario.setCpf(request.cpf());
        }
        if (request.nome() != null) {
            usuario.setNome(request.nome());
        }
        if (request.dataNascimento() != null) {
            usuario.setDataNascimento(request.dataNascimento());
        }
        if (request.status() != null) {
            usuario.setStatus(StatusUsuario.valueOf(request.status()));
        }
        if (request.senha() != null) {
            usuario.setSenha(passwordEncoder.encode(request.senha()));
        }

        return usuarioRepository.save(usuario).toDTO();
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = buscarEntidadePorId(id);
        usuarioRepository.delete(usuario);
    }
}
