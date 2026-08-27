package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TarefaCreateRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(min = 2, max = 150, message = "O título deve ter entre 2 e 150 caracteres")
        String titulo,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @Schema(example = "2026-03-01")
        LocalDate dataConclusao,

        @Schema(example = "MEDIA", allowableValues = {"BAIXA", "MEDIA", "ALTA"})
        String prioridade,

        @Schema(example = "PENDENTE", allowableValues = {"PENDENTE", "FAZENDO", "CONCLUIDA"})
        String status,

        @NotNull(message = "O projeto (projetoId) é obrigatório")
        Long projetoId
) {
}
