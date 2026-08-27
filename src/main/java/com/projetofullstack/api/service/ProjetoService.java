package com.projetofullstack.api.service;

import com.projetofullstack.api.dto.ProjetoDTO;
import com.projetofullstack.api.dto.TarefaDTO;
import com.projetofullstack.api.dto.request.ProjetoCreateRequest;
import com.projetofullstack.api.dto.request.ProjetoUpdateRequest;
import com.projetofullstack.api.exception.ResourceNotFoundException;
import com.projetofullstack.api.model.Projeto;
import com.projetofullstack.api.model.Tarefa;
import com.projetofullstack.api.model.Usuario;
import com.projetofullstack.api.model.enums.StatusProjeto;
import com.projetofullstack.api.repository.ProjetoRepository;
import com.projetofullstack.api.repository.TarefaRepository;
import com.projetofullstack.api.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TarefaRepository tarefaRepository;

    @Transactional(readOnly = true)
    public Page<ProjetoDTO> listar(String status, Long responsavelId, Pageable pageable) {
        Specification<Projeto> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), StatusProjeto.valueOf(status)));
            }
            if (responsavelId != null) {
                predicates.add(cb.equal(root.get("responsavel").get("id"), responsavelId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return projetoRepository.findAll(spec, pageable).map(Projeto::toDTO);
    }

    @Transactional(readOnly = true)
    public ProjetoDTO buscarPorId(Long id) {
        return buscarEntidadePorId(id).toDTO();
    }

    @Transactional(readOnly = true)
    public Projeto buscarEntidadePorId(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<TarefaDTO> listarTarefasDoProjeto(Long projetoId) {
        buscarEntidadePorId(projetoId); // garante 404 se o projeto não existir
        return tarefaRepository.findByProjetoId(projetoId).stream()
                .map(Tarefa::toDTO)
                .toList();
    }

    @Transactional
    public ProjetoDTO criar(ProjetoCreateRequest request) {
        Usuario responsavel = usuarioRepository.findById(request.responsavelId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário responsável não encontrado"));

        Projeto projeto = Projeto.builder()
                .nome(request.nome())
                .descricao(request.descricao())
                .dataInicio(request.dataInicio())
                .dataConclusao(request.dataConclusao())
                .status(request.status() != null ? StatusProjeto.valueOf(request.status()) : StatusProjeto.ATIVO)
                .responsavel(responsavel)
                .build();

        return projetoRepository.save(projeto).toDTO();
    }

    @Transactional
    public ProjetoDTO atualizar(Long id, ProjetoUpdateRequest request) {
        Projeto projeto = buscarEntidadePorId(id);

        if (request.responsavelId() != null) {
            Usuario responsavel = usuarioRepository.findById(request.responsavelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuário responsável não encontrado"));
            projeto.setResponsavel(responsavel);
        }
        if (request.nome() != null) {
            projeto.setNome(request.nome());
        }
        if (request.descricao() != null) {
            projeto.setDescricao(request.descricao());
        }
        if (request.dataInicio() != null) {
            projeto.setDataInicio(request.dataInicio());
        }
        if (request.dataConclusao() != null) {
            projeto.setDataConclusao(request.dataConclusao());
        }
        if (request.status() != null) {
            projeto.setStatus(StatusProjeto.valueOf(request.status()));
        }

        return projetoRepository.save(projeto).toDTO();
    }

    @Transactional
    public void remover(Long id) {
        Projeto projeto = buscarEntidadePorId(id);
        projetoRepository.delete(projeto);
    }
}
