package com.projetofullstack.api.dto;

import java.time.LocalDate;

/**
 * DTO de saída de Projeto.
 */
public record ProjetoDTO(
        Long id,
        String nome,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataConclusao,
        String status,
        ResponsavelResumoDTO responsavel
) {
}
