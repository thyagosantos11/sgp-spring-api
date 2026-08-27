package com.projetofullstack.api.service;

import com.projetofullstack.api.dto.TarefaDTO;
import com.projetofullstack.api.dto.request.TarefaCreateRequest;
import com.projetofullstack.api.dto.request.TarefaUpdateRequest;
import com.projetofullstack.api.exception.ResourceNotFoundException;
import com.projetofullstack.api.model.Projeto;
import com.projetofullstack.api.model.Tarefa;
import com.projetofullstack.api.model.enums.Prioridade;
import com.projetofullstack.api.model.enums.StatusTarefa;
import com.projetofullstack.api.repository.ProjetoRepository;
import com.projetofullstack.api.repository.TarefaRepository;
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
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final ProjetoRepository projetoRepository;

    @Transactional(readOnly = true)
    public Page<TarefaDTO> listar(String status, String prioridade, Long projetoId, Pageable pageable) {
        Specification<Tarefa> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), StatusTarefa.valueOf(status)));
            }
            if (prioridade != null && !prioridade.isBlank()) {
                predicates.add(cb.equal(root.get("prioridade"), Prioridade.valueOf(prioridade)));
            }
            if (projetoId != null) {
                predicates.add(cb.equal(root.get("projeto").get("id"), projetoId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return tarefaRepository.findAll(spec, pageable).map(Tarefa::toDTO);
    }

    @Transactional(readOnly = true)
    public TarefaDTO buscarPorId(Long id) {
        return buscarEntidadePorId(id).toDTO();
    }

    @Transactional(readOnly = true)
    public Tarefa buscarEntidadePorId(Long id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada"));
    }

    @Transactional
    public TarefaDTO criar(TarefaCreateRequest request) {
        Projeto projeto = projetoRepository.findById(request.projetoId())
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado"));

        Tarefa tarefa = Tarefa.builder()
                .titulo(request.titulo())
                .descricao(request.descricao())
                .dataConclusao(request.dataConclusao())
                .prioridade(request.prioridade() != null ? Prioridade.valueOf(request.prioridade()) : Prioridade.MEDIA)
                .status(request.status() != null ? StatusTarefa.valueOf(request.status()) : StatusTarefa.PENDENTE)
                .projeto(projeto)
                .build();

        return tarefaRepository.save(tarefa).toDTO();
    }

    @Transactional
    public TarefaDTO atualizar(Long id, TarefaUpdateRequest request) {
        Tarefa tarefa = buscarEntidadePorId(id);

        if (request.projetoId() != null) {
            Projeto projeto = projetoRepository.findById(request.projetoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado"));
            tarefa.setProjeto(projeto);
        }
        if (request.titulo() != null) {
            tarefa.setTitulo(request.titulo());
        }
        if (request.descricao() != null) {
            tarefa.setDescricao(request.descricao());
        }
        if (request.dataConclusao() != null) {
            tarefa.setDataConclusao(request.dataConclusao());
        }
        if (request.prioridade() != null) {
            tarefa.setPrioridade(Prioridade.valueOf(request.prioridade()));
        }
        if (request.status() != null) {
            tarefa.setStatus(StatusTarefa.valueOf(request.status()));
        }

        return tarefaRepository.save(tarefa).toDTO();
    }

    @Transactional
    public void remover(Long id) {
        Tarefa tarefa = buscarEntidadePorId(id);
        tarefaRepository.delete(tarefa);
    }
}
