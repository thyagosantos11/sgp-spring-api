package com.projetofullstack.api.dto;

import java.time.LocalDate;

/**
 * DTO de saída de Tarefa.
 */
public record TarefaDTO(
        Long id,
        String titulo,
        String descricao,
        LocalDate dataCriacao,
        LocalDate dataConclusao,
        String prioridade,
        String status,
        Long projetoId
) {
}
