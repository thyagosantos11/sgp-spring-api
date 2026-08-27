package com.projetofullstack.api.controller;

import com.projetofullstack.api.dto.ProjetoDTO;
import com.projetofullstack.api.dto.TarefaDTO;
import com.projetofullstack.api.dto.request.ProjetoCreateRequest;
import com.projetofullstack.api.dto.request.ProjetoUpdateRequest;
import com.projetofullstack.api.service.ProjetoService;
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

import java.util.List;

@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
@Tag(name = "projetos", description = "Operações relacionadas a Projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    @GetMapping
    @Operation(summary = "Lista todos os projetos, com filtros opcionais por status e "
            + "responsável, e paginação")
    public ResponseEntity<Page<ProjetoDTO>> listar(
            @Parameter(description = "Filtra projetos pelo status (ATIVO, CONCLUIDO, CANCELADO)")
            @RequestParam(required = false) String status,
            @Parameter(description = "Filtra projetos pelo id do responsável")
            @RequestParam(required = false) Long responsavelId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(projetoService.listar(status, responsavelId, pageable));
    }

    @PostMapping
    @Operation(summary = "Cria um novo projeto vinculado a um usuário responsável")
    public ResponseEntity<ProjetoDTO> criar(@Valid @RequestBody ProjetoCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.criar(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um projeto pelo id")
    public ResponseEntity<ProjetoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza (parcial ou totalmente) os dados de um projeto")
    public ResponseEntity<ProjetoDTO> atualizar(
            @PathVariable Long id, @Valid @RequestBody ProjetoUpdateRequest request) {
        return ResponseEntity.ok(projetoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um projeto e, em cascata, suas tarefas")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        projetoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tarefas")
    @Operation(summary = "Lista todas as tarefas pertencentes a um projeto específico")
    public ResponseEntity<List<TarefaDTO>> listarTarefas(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.listarTarefasDoProjeto(id));
    }
}
