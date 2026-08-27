package com.projetofullstack.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjetoUpdateRequest(

        @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        LocalDate dataInicio,

        LocalDate dataConclusao,

        @Schema(example = "ATIVO", allowableValues = {"ATIVO", "CONCLUIDO", "CANCELADO"})
        String status,

        Long responsavelId
) {
}
