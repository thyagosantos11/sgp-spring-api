package com.projetofullstack.api.controller;

import com.projetofullstack.api.dto.UsuarioDTO;
import com.projetofullstack.api.dto.request.UsuarioCreateRequest;
import com.projetofullstack.api.dto.request.UsuarioUpdateRequest;
import com.projetofullstack.api.service.UsuarioService;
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
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer")
@Tag(name = "usuarios", description = "Operações relacionadas a Usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Lista todos os usuários, com filtro opcional por status e paginação")
    public ResponseEntity<Page<UsuarioDTO>> listar(
            @Parameter(description = "Filtra usuários pelo status (ATIVO, INATIVO, BLOQUEADO)")
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(usuarioService.listar(status, pageable));
    }

    @PostMapping
    @Operation(summary = "Cria um novo usuário (uso administrativo — para autoatendimento, "
            + "veja /api/auth/registrar)")
    public ResponseEntity<UsuarioDTO> criar(@Valid @RequestBody UsuarioCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário pelo id")
    public ResponseEntity<UsuarioDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza (parcial ou totalmente) os dados de um usuário")
    public ResponseEntity<UsuarioDTO> atualizar(
            @PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return ResponseEntity.ok(usuarioService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um usuário")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        usuarioService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
