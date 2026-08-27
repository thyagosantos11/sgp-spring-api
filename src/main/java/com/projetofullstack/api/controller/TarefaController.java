package com.projetofullstack.api.controller;

import com.projetofullstack.api.dto.TarefaDTO;
import com.projetofullstack.api.dto.request.TarefaCreateRequest;
import com.projetofullstack.api.dto.request.TarefaUpdateRequest;
import com.projetofullstack.api.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tarefas")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
@Tag(name = "tarefas", description = "Operações relacionadas a Tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    @GetMapping
    @Operation(summary = "Lista todas as tarefas, com filtros opcionais por status, "
            + "prioridade e projeto, e paginação")
    public ResponseEntity<Page<TarefaDTO>> listar(
            @Parameter(description = "Filtra tarefas pelo status (PENDENTE, FAZENDO, CONCLUIDA)")
            @RequestParam(required = false) String status,
            @Parameter(description = "Filtra tarefas pela prioridade (BAIXA, MEDIA, ALTA)")
            @RequestParam(required = false) String prioridade,
            @Parameter(description = "Filtra tarefas pelo id do projeto")
            @RequestParam(required = false) Long projetoId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(tarefaService.listar(status, prioridade, projetoId, pageable));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova tarefa vinculada a um projeto")
    public ResponseEntity<TarefaDTO> criar(@Valid @RequestBody TarefaCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.criar(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma tarefa pelo id")
    public ResponseEntity<TarefaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza (parcial ou totalmente) os dados de uma tarefa")
    public ResponseEntity<TarefaDTO> atualizar(
            @PathVariable Long id, @Valid @RequestBody TarefaUpdateRequest request) {
        return ResponseEntity.ok(tarefaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma tarefa")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        tarefaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
