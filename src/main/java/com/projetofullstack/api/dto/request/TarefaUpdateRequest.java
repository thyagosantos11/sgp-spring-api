package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TarefaUpdateRequest(

        @Size(min = 2, max = 150, message = "O título deve ter entre 2 e 150 caracteres")
        String titulo,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        LocalDate dataConclusao,

        @Schema(example = "MEDIA", allowableValues = {"BAIXA", "MEDIA", "ALTA"})
        String prioridade,

        @Schema(example = "PENDENTE", allowableValues = {"PENDENTE", "FAZENDO", "CONCLUIDA"})
        String status,

        Long projetoId
) {
}
