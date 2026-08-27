package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjetoCreateRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "A data de início é obrigatória")
        @Schema(example = "2026-01-15")
        LocalDate dataInicio,

        @Schema(example = "2026-06-30")
        LocalDate dataConclusao,

        @Schema(example = "ATIVO", allowableValues = {"ATIVO", "CONCLUIDO", "CANCELADO"})
        String status,

        @NotNull(message = "O responsável (responsavelId) é obrigatório")
        Long responsavelId
) {
}
